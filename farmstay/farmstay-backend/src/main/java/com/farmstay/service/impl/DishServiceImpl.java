package com.farmstay.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farmstay.common.constants.RedisKeys;
import com.farmstay.common.enums.ErrorCode;
import com.farmstay.common.exception.BusinessException;
import com.farmstay.dto.DishSaveDTO;
import com.farmstay.entity.Category;
import com.farmstay.entity.Dish;
import com.farmstay.mapper.CategoryMapper;
import com.farmstay.mapper.DishMapper;
import com.farmstay.service.DishService;
import com.farmstay.vo.DishDetailVO;
import com.farmstay.vo.DishRatingVO;
import com.farmstay.vo.DishVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DishServiceImpl implements DishService {

    private final DishMapper dishMapper;
    private final CategoryMapper categoryMapper;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public List<DishVO> listByCategory(Long categoryId, int page, int pageSize) {
        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<Dish>()
                .orderByAsc(Dish::getSort)
                .orderByDesc(Dish::getCreatedAt);

        if (categoryId != null) {
            wrapper.eq(Dish::getCategoryId, categoryId);
        }

        Page<Dish> result = dishMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return result.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void save(DishSaveDTO dto) {
        // 校验分类存在
        categoryExists(dto.getCategoryId());

        Dish dish = new Dish();
        BeanUtil.copyProperties(dto, dish);
        if (dish.getStatus() == null) {
            dish.setStatus(1);
        }
        if (dish.getSort() == null) {
            dish.setSort(0);
        }
        if (dish.getStock() == null) {
            dish.setStock(-1);
        }
        dishMapper.insert(dish);
        evictMenuCache();
        log.info("新增菜品: id={}, name={}", dish.getId(), dish.getName());
    }

    @Override
    @Transactional
    public void update(Long id, DishSaveDTO dto) {
        Dish dish = dishMapper.selectById(id);
        if (dish == null) {
            throw new BusinessException(ErrorCode.DISH_NOT_FOUND);
        }
        if (!dto.getCategoryId().equals(dish.getCategoryId())) {
            categoryExists(dto.getCategoryId());
        }

        BeanUtil.copyProperties(dto, dish, "id", "sales", "createdAt", "updatedAt");
        dishMapper.updateById(dish);
        evictMenuCache();
        log.info("更新菜品: id={}, name={}", id, dish.getName());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Dish dish = dishMapper.selectById(id);
        if (dish == null) {
            throw new BusinessException(ErrorCode.DISH_NOT_FOUND);
        }
        dishMapper.deleteById(id);
        evictMenuCache();
        log.info("删除菜品: id={}, name={}", id, dish.getName());
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer status) {
        Dish dish = dishMapper.selectById(id);
        if (dish == null) {
            throw new BusinessException(ErrorCode.DISH_NOT_FOUND);
        }
        dish.setStatus(status);
        dishMapper.updateById(dish);
        evictMenuCache();
        log.info("切换菜品状态: id={}, status={}", id, status);
    }

    @Override
    public DishDetailVO getDetail(Long id) {
        Dish dish = dishMapper.selectById(id);
        if (dish == null || dish.getStatus() != 1) {
            throw new BusinessException(ErrorCode.DISH_NOT_FOUND);
        }

        DishDetailVO vo = new DishDetailVO();
        BeanUtil.copyProperties(dish, vo);

        // 查询评价摘要（优先读 Redis）
        String cacheKey = RedisKeys.REVIEW_RATING_PREFIX + id;
        String cached = stringRedisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            DishRatingVO rating = JSONUtil.toBean(cached, DishRatingVO.class);
            vo.setAvgRating(rating.getAvgRating());
            vo.setReviewCount(rating.getReviewCount());
        }

        return vo;
    }

    @Override
    @Transactional
    public void batchUpdateStatus(List<Long> ids, Integer status) {
        for (Long id : ids) {
            Dish dish = dishMapper.selectById(id);
            if (dish == null) {
                throw new BusinessException(ErrorCode.DISH_NOT_FOUND, "菜品不存在: id=" + id);
            }
            dish.setStatus(status);
            dishMapper.updateById(dish);
        }
        evictMenuCache();
        log.info("批量更新菜品状态: ids={}, status={}", ids, status);
    }

    @Override
    @Transactional
    public void toggleRecommended(Long id) {
        Dish dish = dishMapper.selectById(id);
        if (dish == null) {
            throw new BusinessException(ErrorCode.DISH_NOT_FOUND);
        }
        dish.setIsRecommended(dish.getIsRecommended() != null && dish.getIsRecommended() == 1 ? 0 : 1);
        dishMapper.updateById(dish);
        evictMenuCache();
        log.info("切换菜品推荐: id={}, recommended={}", id, dish.getIsRecommended());
    }

    private void categoryExists(Long categoryId) {
        if (categoryMapper.selectById(categoryId) == null) {
            throw new BusinessException(ErrorCode.CATEGORY_NOT_FOUND);
        }
    }

    private void evictMenuCache() {
        stringRedisTemplate.delete(RedisKeys.MENU_CATEGORIES);
        log.debug("已清除菜单分类缓存: {}", RedisKeys.MENU_CATEGORIES);
    }

    private DishVO toVO(Dish dish) {
        DishVO vo = new DishVO();
        BeanUtil.copyProperties(dish, vo);
        return vo;
    }
}
