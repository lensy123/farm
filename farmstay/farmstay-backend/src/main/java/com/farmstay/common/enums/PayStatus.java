package com.farmstay.common.enums;

import lombok.Getter;

@Getter
public enum PayStatus {

    PENDING("pending", "待支付"),
    SUCCESS("success", "已支付"),
    FAILED("failed", "支付失败"),
    REFUNDED("refunded", "已退款");

    private final String code;
    private final String displayName;

    PayStatus(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public static PayStatus fromCode(String code) {
        for (PayStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
