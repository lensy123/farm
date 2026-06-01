package com.farmstay.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farmstay.common.enums.ErrorCode;
import com.farmstay.common.enums.OrderStatus;
import com.farmstay.common.exception.BusinessException;
import com.farmstay.dto.OrderStatusActionDTO;
import com.farmstay.entity.*;
import com.farmstay.mapper.*;
import com.farmstay.service.AdminOrderService;
import com.farmstay.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminOrderServiceImpl implements AdminOrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ReservationMapper reservationMapper;
    private final PaymentMapper paymentMapper;
    private final UserMapper userMapper;
    private final DishMapper dishMapper;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public List<OrderListVO> pageOrders(int page, int pageSize, String status, String orderType,
                                         String startDate, String endDate, String keyword) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(status)) {
            wrapper.eq(Order::getStatus, status);
        }
        if (StringUtils.hasText(orderType)) {
            wrapper.eq(Order::getOrderType, orderType);
        }
        if (StringUtils.hasText(startDate)) {
            wrapper.ge(Order::getCreatedAt, LocalDate.parse(startDate).atStartOfDay());
        }
        if (StringUtils.hasText(endDate)) {
            wrapper.le(Order::getCreatedAt, LocalDate.parse(endDate).plusDays(1).atStartOfDay());
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Order::getOrderNo, keyword).or().eq(Order::getUserId, parseUserId(keyword)));
        }

        wrapper.orderByDesc(Order::getCreatedAt);

        Page<Order> result = orderMapper.selectPage(new Page<>(page, pageSize), wrapper);

        return result.getRecords().stream()
                .map(this::toOrderListVO)
                .collect(Collectors.toList());
    }

    @Override
    public OrderVO getOrderDetail(String orderNo) {
        Order order = orderMapper.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo)
        );
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
        );

        Reservation reservation = null;
        if ("reservation".equals(order.getOrderType())) {
            reservation = reservationMapper.selectOne(
                    new LambdaQueryWrapper<Reservation>().eq(Reservation::getOrderId, order.getId())
            );
        }

        List<Payment> payments = paymentMapper.selectList(
                new LambdaQueryWrapper<Payment>().eq(Payment::getOrderId, order.getId())
        );

        return buildOrderVO(order, items, reservation, payments);
    }

    @Override
    @Transactional
    public void performAction(String orderNo, OrderStatusActionDTO dto) {
        Order order = orderMapper.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo)
        );
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        OrderStatus currentStatus = OrderStatus.fromCode(order.getStatus());
        if (currentStatus == null) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR, "未知订单状态: " + order.getStatus());
        }

        OrderStatus targetStatus = switch (dto.getAction()) {
            case "accept" -> OrderStatus.ACCEPTED;
            case "ready" -> OrderStatus.READY;
            case "complete" -> OrderStatus.COMPLETED;
            case "settle" -> OrderStatus.SETTLED;
            case "arrive" -> OrderStatus.ARRIVED;
            case "cancel" -> OrderStatus.CANCELLED;
            default -> throw new BusinessException(ErrorCode.BAD_REQUEST, "无效操作: " + dto.getAction());
        };

        OrderStatus.requireTransition(currentStatus, targetStatus);

        order.setStatus(targetStatus.getCode());
        if (targetStatus == OrderStatus.CANCELLED) {
            order.setCancelReason(dto.getReason());
        }
        if (targetStatus == OrderStatus.COMPLETED) {
            order.setCompletedAt(LocalDateTime.now());
        }
        orderMapper.updateById(order);

        log.info("订单状态变更: orderNo={}, {} → {}, action={}", orderNo,
                currentStatus.getCode(), targetStatus.getCode(), dto.getAction());
    }

    private Long parseUserId(String keyword) {
        try {
            return Long.parseLong(keyword);
        } catch (NumberFormatException e) {
            return -1L;
        }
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

        // 用户信息
        User user = userMapper.selectById(order.getUserId());
        if (user != null) {
            vo.setUserNickname(user.getNickname());
        }

        // 明细汇总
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

    private OrderVO buildOrderVO(Order order, List<OrderItem> items,
                                  Reservation reservation, List<Payment> payments) {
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

        // 用户信息
        User user = userMapper.selectById(order.getUserId());
        if (user != null) {
            vo.setUserNickname(user.getNickname());
            vo.setUserAvatar(user.getAvatar());
            vo.setUserPhone(user.getPhone());
        }

        // 明细
        if (items != null) {
            vo.setItems(items.stream().map(oi -> {
                OrderItemVO itemVO = new OrderItemVO();
                BeanUtil.copyProperties(oi, itemVO);
                return itemVO;
            }).collect(Collectors.toList()));
        }

        // 预订信息
        if (reservation != null) {
            ReservationVO resVO = new ReservationVO();
            BeanUtil.copyProperties(reservation, resVO);
            resVO.setReservationDate(reservation.getReservationDate() != null
                    ? reservation.getReservationDate().toString() : null);
            vo.setReservation(resVO);
        }

        // 支付记录
        if (payments != null) {
            vo.setPayments(payments.stream().map(p -> {
                PaymentVO pv = new PaymentVO();
                BeanUtil.copyProperties(p, pv);
                return pv;
            }).collect(Collectors.toList()));
        }

        return vo;
    }
}
