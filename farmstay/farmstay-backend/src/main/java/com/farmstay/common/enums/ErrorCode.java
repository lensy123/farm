package com.farmstay.common.enums;

import lombok.Getter;

@Getter
public enum ErrorCode {

    SUCCESS(200, "success"),
    BAD_REQUEST(400, "参数错误"),
    UNAUTHORIZED(401, "未登录或 Token 已失效"),
    FORBIDDEN(403, "无权限"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    // 业务错误码
    WX_LOGIN_FAILED(1001, "微信登录失败"),
    DISH_OFFLINE(1002, "菜品已下架"),
    ORDER_STATUS_ERROR(1003, "订单状态异常，不允许此操作"),
    ORDER_NOT_FOUND(1004, "订单不存在"),
    CART_EMPTY(1005, "购物车为空"),
    CATEGORY_HAS_DISHES(1006, "该分类下存在菜品，无法删除"),
    DUPLICATE_REVIEW(1007, "该订单该菜品已评价"),
    RESERVATION_REQUIRED(1008, "预订订单必须填写预订信息"),
    PAYMENT_FAILED(1009, "支付处理失败"),
    WX_SIGNATURE_INVALID(1010, "微信回调签名验证失败"),
    DISH_NOT_FOUND(1011, "菜品不存在"),
    TABLE_NOT_FOUND(1012, "桌位不存在"),
    TOKEN_INVALID(1013, "Token 无效"),
    CATEGORY_NOT_FOUND(1014, "分类不存在"),
    TABLE_NO_EXISTS(1015, "桌号已存在"),
    TABLE_IN_USE(1016, "该桌位有进行中的订单，无法删除"),
    ORDER_NOT_COMPLETED(1018, "订单未完成，无法评价"),
    ORDER_ALREADY_REVIEWED(1019, "该订单已评价过，不能重复评价");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
