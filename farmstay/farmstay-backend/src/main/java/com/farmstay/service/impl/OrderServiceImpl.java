package com.farmstay.service.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farmstay.common.enums.ErrorCode;
import com.farmstay.common.enums.OrderStatus;
import com.farmstay.common.enums.OrderType;
import com.farmstay.common.exception.BusinessException;
import com.farmstay.dto.CartAddDTO;
import com.farmstay.dto.PlaceOrderDTO;
import com.farmstay.dto.ReservationInfoDTO;
import com.farmstay.entity.*;
import com.farmstay.mapper.*;
import com.farmstay.service.CartService;
import com.farmstay.service.OrderService;
import com.farmstay.util.OrderNoGenerator;
import com.farmstay.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ReservationMapper reservationMapper;
    private final DishMapper dishMapper;
    private final SystemConfigMapper systemConfigMapper;
    private final CartService cartService;
    private final OrderNoGenerator orderNoGenerator;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ========================
    // 提交订单
    // ========================

    @Override
    @Transactional
    public OrderVO placeOrder(Long userId, PlaceOrderDTO dto) {
        // 1. 校验订单类型
        OrderType orderType = OrderType.fromCode(dto.getOrderType());
        if (orderType == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "orderType 必须为 reservation 或 dine_in");
        }

        // 2. 预订订单必须填写预订信息
        if (orderType == OrderType.RESERVATION && dto.getReservation() == null) {
            throw new BusinessException(ErrorCode.RESERVATION_REQUIRED);
        }

        // 3. 批量查询菜品，校验全部存在且上架
        List<Long> dishIds = dto.getCartItems().stream()
                .map(PlaceOrderDTO.CartItemRequest::getDishId)
                .distinct()
                .toList();

        List<Dish> dishes = dishMapper.selectBatchIds(dishIds);
        if (dishes.size() < dishIds.size()) {
            throw new BusinessException(ErrorCode.DISH_NOT_FOUND);
        }

        Map<Long, Dish> dishMap = dishes.stream()
                .collect(Collectors.toMap(Dish::getId, Function.identity()));

        for (Dish dish : dishes) {
            if (dish.getStatus() != 1) {
                throw new BusinessException(ErrorCode.DISH_OFFLINE,
                        "菜品 [" + dish.getName() + "] 已下架，请重新选择");
            }
            if (dish.getStock() == 0) {
                throw new BusinessException(ErrorCode.DISH_OFFLINE,
                        "菜品 [" + dish.getName() + "] 已售罄");
            }
        }

        // 4. 计算总金额
        long totalAmount = 0L;
        for (PlaceOrderDTO.CartItemRequest item : dto.getCartItems()) {
            Dish dish = dishMap.get(item.getDishId());
            totalAmount += dish.getPrice() * item.getQuantity();
        }

        // 5. 计算定金（仅预订）
        long depositAmount = 0L;
        if (orderType == OrderType.RESERVATION) {
            depositAmount = calculateDeposit(totalAmount);
        }

        // 6. 生成订单号
        String orderNo = orderNoGenerator.generate();

        // 7. 确定初始状态
        OrderStatus initialStatus = OrderStatus.getInitialStatus(orderType);

        // 8. 写入订单
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setOrderType(orderType.getCode());
        order.setStatus(initialStatus.getCode());
        order.setTotalAmount(totalAmount);
        order.setDepositAmount(depositAmount);
        order.setPeopleCount(dto.getPeopleCount());
        order.setRemark(dto.getRemark());
        orderMapper.insert(order);
        log.info("订单创建: orderNo={}, type={}, totalAmount={}, deposit={}",
                orderNo, orderType.getCode(), totalAmount, depositAmount);

        // 9. 批量写入订单明细（菜品快照）
        List<OrderItem> orderItems = new ArrayList<>();
        for (PlaceOrderDTO.CartItemRequest item : dto.getCartItems()) {
            Dish dish = dishMap.get(item.getDishId());
            OrderItem oi = new OrderItem();
            oi.setOrderId(order.getId());
            oi.setDishId(dish.getId());
            oi.setDishName(dish.getName());
            oi.setDishImage(dish.getImage());
            oi.setDishPrice(dish.getPrice());
            oi.setQuantity(item.getQuantity());
            oi.setSubtotal(dish.getPrice() * item.getQuantity());
            orderItemMapper.insert(oi);
            orderItems.add(oi);
        }

        // 10. 预订时写入预订信息
        Reservation reservation = null;
        if (orderType == OrderType.RESERVATION) {
            ReservationInfoDTO resDTO = dto.getReservation();
            reservation = new Reservation();
            reservation.setOrderId(order.getId());
            reservation.setReservationDate(LocalDate.parse(resDTO.getReservationDate()));
            reservation.setReservationTime(resDTO.getReservationTime());
            reservation.setContactName(resDTO.getContactName());
            reservation.setContactPhone(resDTO.getContactPhone());
            reservation.setRemark(resDTO.getRemark());
            reservationMapper.insert(reservation);
        }

        // 11. 清空购物车
        cartService.clear(userId, dto.getOrderType());

        // 12. 返回订单详情
        return buildOrderVO(order, orderItems, reservation);
    }

    // ========================
    // 我的订单列表
    // ========================

    @Override
    public List<OrderListVO> pageUserOrders(Long userId, int page, int pageSize, String status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .orderByDesc(Order::getCreatedAt);

        if (status != null && !status.isBlank()) {
            wrapper.eq(Order::getStatus, status);
        }

        Page<Order> pageResult = orderMapper.selectPage(new Page<>(page, pageSize), wrapper);

        return pageResult.getRecords().stream()
                .map(this::toOrderListVO)
                .collect(Collectors.toList());
    }

    // ========================
    // 订单详情
    // ========================

    @Override
    public OrderVO getOrderDetail(Long userId, String orderNo) {
        Order order = getOrderByNo(orderNo, userId);

        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
        );

        Reservation reservation = null;
        if (OrderType.RESERVATION.getCode().equals(order.getOrderType())) {
            reservation = reservationMapper.selectOne(
                    new LambdaQueryWrapper<Reservation>().eq(Reservation::getOrderId, order.getId())
            );
        }

        return buildOrderVO(order, items, reservation);
    }

    // ========================
    // 取消订单
    // ========================

    @Override
    @Transactional
    public void cancelOrder(Long userId, String orderNo, String reason) {
        Order order = getOrderByNo(orderNo, userId);

        OrderStatus currentStatus = OrderStatus.fromCode(order.getStatus());
        if (currentStatus == null) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR, "未知的订单状态: " + order.getStatus());
        }

        // 校验是否可取消
        if (!OrderStatus.isCancellableByUser(currentStatus)) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR,
                    "当前状态 [" + currentStatus.getDisplayName() + "] 不允许取消");
        }

        order.setStatus(OrderStatus.CANCELLED.getCode());
        order.setCancelReason(reason);
        orderMapper.updateById(order);

        // RESERVED 状态取消时需触发退款（仅记录日志，实际退款由 PaymentService 处理）
        if (currentStatus == OrderStatus.RESERVED) {
            log.warn("已付定金订单取消，需处理退款: orderNo={}, userId={}", orderNo, userId);
        }

        log.info("订单已取消: orderNo={}, reason={}", orderNo, reason);
    }

    // ========================
    // 再次下单
    // ========================

    @Override
    @Transactional
    public void reorder(Long userId, String orderNo) {
        Order order = getOrderByNo(orderNo, userId);

        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
        );

        int added = 0;
        int skipped = 0;
        for (OrderItem item : items) {
            try {
                CartAddDTO cartDTO = new CartAddDTO();
                cartDTO.setDishId(item.getDishId());
                cartDTO.setQuantity(item.getQuantity());
                cartDTO.setOrderType(order.getOrderType());
                cartService.add(userId, cartDTO);
                added++;
            } catch (BusinessException e) {
                // 菜品已下架或不存在时跳过
                log.debug("再次下单跳过菜品: dishId={}, reason={}", item.getDishId(), e.getMessage());
                skipped++;
            }
        }

        log.info("再次下单完成: orderNo={}, added={}, skipped={}", orderNo, added, skipped);
        if (added == 0) {
            throw new BusinessException(ErrorCode.DISH_OFFLINE, "原订单中所有菜品均已下架，无法再次下单");
        }
    }

    // ========================
    // 私有辅助方法
    // ========================

    private Order getOrderByNo(String orderNo, Long userId) {
        Order order = orderMapper.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo)
        );
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        return order;
    }

    /**
     * 计算定金：读取 t_system_config 中 key=deposit_rule 的 JSON 配置
     * <p>
     * 配置格式：
     * {"type":"fixed","value":10000}          固定金额（分）
     * {"type":"ratio","value":0.25}            按总金额比例
     * {"type":"min","fixed":10000,"ratio":0.25} 取较小值
     */
    private long calculateDeposit(long totalAmount) {
        SystemConfig config = systemConfigMapper.selectOne(
                new LambdaQueryWrapper<SystemConfig>().eq(SystemConfig::getConfigKey, "deposit_rule")
        );
        if (config == null) {
            log.warn("未找到 deposit_rule 配置，定金默认 0");
            return 0L;
        }

        JSONObject rule = JSONUtil.parseObj(config.getConfigValue());
        String type = rule.getStr("type");

        return switch (type) {
            case "fixed" -> rule.getLong("value", 0L);
            case "ratio" -> (long) (totalAmount * rule.getDouble("value", 0.0));
            case "min" -> {
                long fixed = rule.getLong("fixed", 0L);
                long ratioAmount = (long) (totalAmount * rule.getDouble("ratio", 0.0));
                yield Math.min(fixed, ratioAmount);
            }
            default -> {
                log.warn("未知的定金规则类型: {}", type);
                yield 0L;
            }
        };
    }

    private OrderVO buildOrderVO(Order order, List<OrderItem> items, Reservation reservation) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setOrderType(order.getOrderType());
        vo.setStatus(order.getStatus());

        OrderStatus statusEnum = OrderStatus.fromCode(order.getStatus());
        vo.setStatusText(statusEnum != null ? statusEnum.getDisplayName() : order.getStatus());

        vo.setTotalAmount(order.getTotalAmount());
        vo.setDepositAmount(order.getDepositAmount());
        vo.setPeopleCount(order.getPeopleCount());
        vo.setRemark(order.getRemark());
        vo.setCancelReason(order.getCancelReason());
        vo.setCreatedAt(order.getCreatedAt() != null ? order.getCreatedAt().format(DATE_FMT) : null);
        vo.setUpdatedAt(order.getUpdatedAt() != null ? order.getUpdatedAt().format(DATE_FMT) : null);

        // 明细
        if (items != null) {
            vo.setItems(items.stream().map(oi -> {
                OrderItemVO itemVO = new OrderItemVO();
                itemVO.setId(oi.getId());
                itemVO.setDishId(oi.getDishId());
                itemVO.setDishName(oi.getDishName());
                itemVO.setDishImage(oi.getDishImage());
                itemVO.setDishPrice(oi.getDishPrice());
                itemVO.setQuantity(oi.getQuantity());
                itemVO.setSubtotal(oi.getSubtotal());
                return itemVO;
            }).collect(Collectors.toList()));
        }

        // 预订信息
        if (reservation != null) {
            ReservationVO resVO = new ReservationVO();
            resVO.setOrderId(reservation.getOrderId());
            resVO.setReservationDate(reservation.getReservationDate() != null
                    ? reservation.getReservationDate().toString() : null);
            resVO.setReservationTime(reservation.getReservationTime());
            resVO.setContactName(reservation.getContactName());
            resVO.setContactPhone(reservation.getContactPhone());
            resVO.setTableId(reservation.getTableId());
            resVO.setRemark(reservation.getRemark());
            vo.setReservation(resVO);
        }

        return vo;
    }

    private OrderListVO toOrderListVO(Order order) {
        OrderListVO vo = new OrderListVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setOrderType(order.getOrderType());
        vo.setStatus(order.getStatus());

        OrderStatus statusEnum = OrderStatus.fromCode(order.getStatus());
        vo.setStatusText(statusEnum != null ? statusEnum.getDisplayName() : order.getStatus());

        vo.setTotalAmount(order.getTotalAmount());
        vo.setDepositAmount(order.getDepositAmount());
        vo.setPeopleCount(order.getPeopleCount());
        vo.setCreatedAt(order.getCreatedAt() != null ? order.getCreatedAt().format(DATE_FMT) : null);

        // 查询明细取第一条菜名 + 总数
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
        );
        if (!items.isEmpty()) {
            vo.setFirstItemName(items.get(0).getDishName());
            vo.setItemCount(items.stream().mapToInt(OrderItem::getQuantity).sum());
        } else {
            vo.setItemCount(0);
        }

        return vo;
    }
}
