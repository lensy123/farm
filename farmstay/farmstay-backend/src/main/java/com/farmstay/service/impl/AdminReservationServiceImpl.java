package com.farmstay.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farmstay.common.enums.ErrorCode;
import com.farmstay.common.enums.OrderStatus;
import com.farmstay.common.exception.BusinessException;
import com.farmstay.entity.Order;
import com.farmstay.entity.Reservation;
import com.farmstay.entity.User;
import com.farmstay.mapper.OrderMapper;
import com.farmstay.mapper.ReservationMapper;
import com.farmstay.mapper.UserMapper;
import com.farmstay.service.AdminReservationService;
import com.farmstay.vo.ReservationVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminReservationServiceImpl implements AdminReservationService {

    private final ReservationMapper reservationMapper;
    private final OrderMapper orderMapper;
    private final UserMapper userMapper;

    @Override
    public List<ReservationVO> pageReservations(int page, int pageSize, String date, String status) {
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(date)) {
            wrapper.eq(Reservation::getReservationDate, LocalDate.parse(date));
        }
        wrapper.orderByAsc(Reservation::getReservationDate);

        Page<Reservation> result = reservationMapper.selectPage(new Page<>(page, pageSize), wrapper);

        if (result.getRecords().isEmpty()) {
            return List.of();
        }

        // 批量查询关联订单
        List<Long> orderIds = result.getRecords().stream()
                .map(Reservation::getOrderId)
                .toList();
        List<Order> orders = orderMapper.selectBatchIds(orderIds);
        Map<Long, Order> orderMap = orders.stream()
                .collect(Collectors.toMap(Order::getId, Function.identity()));

        // 批量查询关联用户
        List<Long> userIds = orders.stream().map(Order::getUserId).distinct().toList();
        List<User> users = userMapper.selectBatchIds(userIds);
        Map<Long, User> userMap = users.stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        // 按 status 筛选
        return result.getRecords().stream()
                .map(r -> {
                    Order order = orderMap.get(r.getOrderId());
                    if (order == null) return null;

                    // 状态筛选
                    if (StringUtils.hasText(status) && !status.equals(order.getStatus())) {
                        return null;
                    }

                    return toVO(r, order, userMap.get(order.getUserId()));
                })
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void confirmArrive(String orderNo) {
        Order order = getOrder(orderNo);
        OrderStatus current = OrderStatus.fromCode(order.getStatus());
        if (current != OrderStatus.RESERVED) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR,
                    "只有 [已预订] 状态的订单才能确认到店，当前状态: " + order.getStatus());
        }
        order.setStatus(OrderStatus.ARRIVED.getCode());
        orderMapper.updateById(order);
        log.info("确认到店: orderNo={}", orderNo);
    }

    @Override
    @Transactional
    public void cancelReservation(String orderNo, String reason) {
        Order order = getOrder(orderNo);
        OrderStatus current = OrderStatus.fromCode(order.getStatus());
        if (current == null) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR);
        }
        OrderStatus.requireTransition(current, OrderStatus.CANCELLED);
        order.setStatus(OrderStatus.CANCELLED.getCode());
        order.setCancelReason(reason);
        orderMapper.updateById(order);
        log.info("取消预订: orderNo={}, reason={}", orderNo, reason);
    }

    @Override
    public Map<String, Integer> getCalendar(int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate firstDay = ym.atDay(1);
        LocalDate lastDay = ym.atEndOfMonth();

        List<Reservation> reservations = reservationMapper.selectList(
                new LambdaQueryWrapper<Reservation>()
                        .ge(Reservation::getReservationDate, firstDay)
                        .le(Reservation::getReservationDate, lastDay)
        );

        // 按日期统计
        Map<LocalDate, Integer> countByDate = reservations.stream()
                .collect(Collectors.groupingBy(
                        Reservation::getReservationDate,
                        Collectors.summingInt(r -> 1)
                ));

        // 补全整个月份的所有日期（无预订的填 0）
        Map<String, Integer> calendar = new LinkedHashMap<>();
        for (LocalDate d = firstDay; !d.isAfter(lastDay); d = d.plusDays(1)) {
            calendar.put(d.toString(), countByDate.getOrDefault(d, 0));
        }

        return calendar;
    }

    private Order getOrder(String orderNo) {
        Order order = orderMapper.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo)
        );
        if (order == null || !"reservation".equals(order.getOrderType())) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "预订订单不存在: " + orderNo);
        }
        return order;
    }

    private ReservationVO toVO(Reservation r, Order order, User user) {
        ReservationVO vo = new ReservationVO();
        BeanUtil.copyProperties(r, vo);
        vo.setReservationDate(r.getReservationDate() != null ? r.getReservationDate().toString() : null);
        vo.setOrderNo(order.getOrderNo());
        vo.setOrderStatus(order.getStatus());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setDepositAmount(order.getDepositAmount());
        vo.setPeopleCount(order.getPeopleCount());
        if (user != null) {
            vo.setUserNickname(user.getNickname());
            vo.setUserPhone(user.getPhone());
        }
        return vo;
    }
}
