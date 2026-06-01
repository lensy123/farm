package com.farmstay.common.enums;

import lombok.Getter;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

@Getter
public enum OrderStatus {

    // ---- 提前预订状态 ----
    WAIT_DEPOSIT("WAIT_DEPOSIT", "待支付定金"),
    RESERVED("RESERVED", "已预订"),
    ARRIVED("ARRIVED", "已到店"),
    COMPLETED("COMPLETED", "已完成"),
    SETTLED("SETTLED", "已结账"),

    // ---- 到店点餐状态 ----
    PENDING("PENDING", "待接单"),
    ACCEPTED("ACCEPTED", "已接单"),
    READY("READY", "待上菜"),

    // ---- 通用 ----
    CANCELLED("CANCELLED", "已取消");

    private final String code;
    private final String displayName;

    OrderStatus(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    // ========================
    // 状态流转表
    // ========================

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(OrderStatus.class);

    static {
        // 提前预订
        ALLOWED_TRANSITIONS.put(WAIT_DEPOSIT, EnumSet.of(RESERVED, CANCELLED));
        ALLOWED_TRANSITIONS.put(RESERVED, EnumSet.of(ARRIVED, CANCELLED));
        ALLOWED_TRANSITIONS.put(ARRIVED, EnumSet.of(COMPLETED));
        ALLOWED_TRANSITIONS.put(COMPLETED, EnumSet.of(SETTLED));
        ALLOWED_TRANSITIONS.put(SETTLED, EnumSet.noneOf(OrderStatus.class));

        // 到店点餐
        ALLOWED_TRANSITIONS.put(PENDING, EnumSet.of(ACCEPTED, CANCELLED));
        ALLOWED_TRANSITIONS.put(ACCEPTED, EnumSet.of(READY));
        ALLOWED_TRANSITIONS.put(READY, EnumSet.of(COMPLETED));

        // 通用终态
        ALLOWED_TRANSITIONS.put(CANCELLED, EnumSet.noneOf(OrderStatus.class));
    }

    // ========================
    // 校验方法
    // ========================

    /**
     * 校验状态流转是否合法
     */
    public static boolean canTransition(OrderStatus from, OrderStatus to) {
        Set<OrderStatus> allowed = ALLOWED_TRANSITIONS.get(from);
        return allowed != null && allowed.contains(to);
    }

    /**
     * 校验并执行业务校验，不合法时抛异常
     */
    public static void requireTransition(OrderStatus from, OrderStatus to) {
        if (!canTransition(from, to)) {
            throw new com.farmstay.common.exception.BusinessException(
                    ErrorCode.ORDER_STATUS_ERROR,
                    String.format("不允许从 [%s] 变更为 [%s]", from.displayName, to.displayName)
            );
        }
    }

    /**
     * 用户是否可以取消此状态的订单
     */
    public static boolean isCancellableByUser(OrderStatus status) {
        return status == WAIT_DEPOSIT || status == RESERVED || status == PENDING;
    }

    /**
     * 是否为终态
     */
    public static boolean isTerminal(OrderStatus status) {
        return status == SETTLED || status == CANCELLED;
    }

    /**
     * 根据订单类型获取初始状态
     */
    public static OrderStatus getInitialStatus(OrderType orderType) {
        return orderType == OrderType.RESERVATION ? WAIT_DEPOSIT : PENDING;
    }

    /**
     * 根据 code 获取枚举
     */
    public static OrderStatus fromCode(String code) {
        for (OrderStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
