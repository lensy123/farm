package com.farmstay.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farmstay.common.constants.RedisKeys;
import com.farmstay.common.enums.ErrorCode;
import com.farmstay.common.exception.BusinessException;
import com.farmstay.dto.ReviewDTO;
import com.farmstay.entity.Order;
import com.farmstay.entity.OrderItem;
import com.farmstay.entity.Review;
import com.farmstay.mapper.OrderItemMapper;
import com.farmstay.mapper.OrderMapper;
import com.farmstay.mapper.ReviewMapper;
import com.farmstay.service.ReviewService;
import com.farmstay.vo.DishRatingVO;
import com.farmstay.vo.ReviewVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewMapper reviewMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final StringRedisTemplate stringRedisTemplate;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Set<String> REVIEWABLE_STATUSES = Set.of("COMPLETED", "SETTLED");
    private static final int MAX_IMAGES = 9;
    private static final long RATING_CACHE_TTL = 1;

    @Override
    @Transactional
    public void submit(Long userId, ReviewDTO dto) {
        // 1. 校验订单
        Order order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        if (!REVIEWABLE_STATUSES.contains(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_NOT_COMPLETED,
                    "订单状态为 " + order.getStatus() + "，不可评价。仅已完成或已结账的订单可评价。");
        }

        // 2. 校验未重复评价
        Long reviewCount = reviewMapper.selectCount(
                new LambdaQueryWrapper<Review>().eq(Review::getOrderId, dto.getOrderId())
        );
        if (reviewCount > 0) {
            throw new BusinessException(ErrorCode.ORDER_ALREADY_REVIEWED,
                    "订单 [" + order.getOrderNo() + "] 已评价过");
        }

        // 3. 查询订单明细中的菜品
        List<OrderItem> orderItems = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
        );
        Set<Long> orderDishIds = orderItems.stream()
                .map(OrderItem::getDishId)
                .collect(Collectors.toSet());

        // 4. 校验每个 dish_id 都在该订单中
        Set<Long> submittedDishIds = new HashSet<>();
        for (ReviewDTO.ReviewItem item : dto.getItems()) {
            if (!orderDishIds.contains(item.getDishId())) {
                throw new BusinessException(ErrorCode.BAD_REQUEST,
                        "菜品 ID [" + item.getDishId() + "] 不在该订单中，不可评价");
            }
            if (!submittedDishIds.add(item.getDishId())) {
                throw new BusinessException(ErrorCode.BAD_REQUEST,
                        "菜品 ID [" + item.getDishId() + "] 重复提交");
            }
        }

        // 5. 批量插入评价
        List<Review> reviews = new ArrayList<>();
        for (ReviewDTO.ReviewItem item : dto.getItems()) {
            Review review = new Review();
            review.setUserId(userId);
            review.setOrderId(order.getId());
            review.setDishId(item.getDishId());
            review.setRating(item.getRating());
            review.setContent(item.getContent());
            if (item.getImages() != null) {
                if (item.getImages().size() > MAX_IMAGES) {
                    throw new BusinessException(ErrorCode.BAD_REQUEST,
                            "评价图片最多 " + MAX_IMAGES + " 张");
                }
                review.setImages(JSONUtil.toJsonStr(item.getImages()));
            }
            review.setStatus(1);
            reviews.add(review);
        }

        for (Review review : reviews) {
            reviewMapper.insert(review);
        }

        log.info("用户提交评价: userId={}, orderId={}, dishCount={}", userId, order.getId(), reviews.size());

        // 6. 异步刷新菜品评分缓存
        Set<Long> dishIds = dto.getItems().stream()
                .map(ReviewDTO.ReviewItem::getDishId)
                .collect(Collectors.toSet());
        CompletableFuture.runAsync(() -> {
            for (Long dishId : dishIds) {
                try {
                    refreshDishRatingCache(dishId);
                } catch (Exception e) {
                    log.error("异步刷新菜品评分缓存失败: dishId={}", dishId, e);
                }
            }
        });
    }

    @Override
    public Page<ReviewVO> pageUserReviews(Long userId, int page, int pageSize) {
        Page<ReviewVO> pageObj = new Page<>(page, pageSize);
        Page<ReviewVO> result = reviewMapper.selectUserReviews(pageObj, userId);
        result.getRecords().forEach(this::postProcessVO);
        return result;
    }

    @Override
    public Page<ReviewVO> pageDishReviews(Long dishId, int page, int pageSize) {
        Page<ReviewVO> pageObj = new Page<>(page, pageSize);
        Page<ReviewVO> result = reviewMapper.selectDishReviews(pageObj, dishId);
        result.getRecords().forEach(this::postProcessVO);
        return result;
    }

    @Override
    public Page<ReviewVO> pageAdminReviews(int page, int pageSize, Long dishId, Integer status) {
        Page<ReviewVO> pageObj = new Page<>(page, pageSize);
        Page<ReviewVO> result = reviewMapper.selectAdminReviews(pageObj, dishId, status);
        result.getRecords().forEach(this::postProcessVO);
        return result;
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer status) {
        Review review = reviewMapper.selectById(id);
        if (review == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "评价不存在");
        }
        review.setStatus(status);
        reviewMapper.updateById(review);

        // 清除对应菜品的评分缓存
        evictDishRatingCache(review.getDishId());

        log.info("切换评价状态: id={}, status={}", id, status);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Review review = reviewMapper.selectById(id);
        if (review == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "评价不存在");
        }
        review.setStatus(0);
        reviewMapper.updateById(review);

        // 清除对应菜品的评分缓存
        evictDishRatingCache(review.getDishId());

        log.info("软删除评价: id={}, dishId={}", id, review.getDishId());
    }

    @Override
    public List<DishRatingVO> getDishRatings() {
        List<Map<String, Object>> rows = reviewMapper.selectDishRatings();
        return rows.stream().map(this::mapToDishRating).collect(Collectors.toList());
    }

    // ========================
    // 私有方法
    // ========================

    /** 后处理 XML 查询结果：将 imagesJson (JSON 字符串) 转为 images (List&lt;String&gt;) */
    private void postProcessVO(ReviewVO vo) {
        if (vo.getImagesJson() != null && !vo.getImagesJson().isBlank()) {
            vo.setImages(JSONUtil.toList(vo.getImagesJson(), String.class));
        }
    }

    private void refreshDishRatingCache(Long dishId) {
        String cacheKey = RedisKeys.REVIEW_RATING_PREFIX + dishId;
        // 重新查询该菜品的评分并缓存
        List<Map<String, Object>> rows = reviewMapper.selectDishRatings();
        for (Map<String, Object> row : rows) {
            Long rowDishId = toLong(row.get("dishId"));
            if (rowDishId.equals(dishId)) {
                DishRatingVO vo = mapToDishRating(row);
                stringRedisTemplate.opsForValue().set(
                        cacheKey, JSONUtil.toJsonStr(vo),
                        RATING_CACHE_TTL, TimeUnit.HOURS
                );
                log.debug("已刷新菜品评分缓存: dishId={}", dishId);
                return;
            }
        }
        // 该菜品已无评价，删除缓存
        stringRedisTemplate.delete(cacheKey);
        log.debug("菜品已无评价，清除缓存: dishId={}", dishId);
    }

    private void evictDishRatingCache(Long dishId) {
        stringRedisTemplate.delete(RedisKeys.REVIEW_RATING_PREFIX + dishId);
        log.debug("已清除菜品评分缓存: dishId={}", dishId);
    }

    @SuppressWarnings("unchecked")
    private DishRatingVO mapToDishRating(Map<String, Object> row) {
        DishRatingVO vo = new DishRatingVO();
        vo.setDishId(toLong(row.get("dishId")));
        vo.setDishName((String) row.get("dishName"));

        Object avgObj = row.get("avgRating");
        if (avgObj instanceof BigDecimal bd) {
            vo.setAvgRating(bd);
        } else if (avgObj instanceof Double d) {
            vo.setAvgRating(BigDecimal.valueOf(d).setScale(1, RoundingMode.HALF_UP));
        } else if (avgObj != null) {
            vo.setAvgRating(new BigDecimal(avgObj.toString()).setScale(1, RoundingMode.HALF_UP));
        }

        vo.setReviewCount(toInt(row.get("reviewCount")));

        Map<Integer, Integer> distribution = new LinkedHashMap<>();
        distribution.put(5, toInt(row.get("rating5")));
        distribution.put(4, toInt(row.get("rating4")));
        distribution.put(3, toInt(row.get("rating3")));
        distribution.put(2, toInt(row.get("rating2")));
        distribution.put(1, toInt(row.get("rating1")));
        vo.setRatingDistribution(distribution);

        return vo;
    }

    private Long toLong(Object val) {
        if (val == null) return null;
        if (val instanceof Number n) return n.longValue();
        try {
            return Long.parseLong(val.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer toInt(Object val) {
        if (val == null) return 0;
        if (val instanceof Number n) return n.intValue();
        try {
            return Integer.parseInt(val.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
