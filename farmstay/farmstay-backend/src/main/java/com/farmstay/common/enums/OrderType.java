package com.farmstay.common.enums;

import lombok.Getter;

@Getter
public enum OrderType {

    RESERVATION("reservation", "提前预订"),
    DINE_IN("dine_in", "到店点餐");

    private final String code;
    private final String displayName;

    OrderType(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public static OrderType fromCode(String code) {
        for (OrderType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}
