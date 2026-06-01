package com.farmstay.common.enums;

import lombok.Getter;

@Getter
public enum PayType {

    DEPOSIT("deposit", "定金"),
    FULL("full", "全款"),
    BALANCE("balance", "尾款");

    private final String code;
    private final String displayName;

    PayType(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public static PayType fromCode(String code) {
        for (PayType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}
