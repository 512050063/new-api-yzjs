package com.newapi.yzjs.enums;

import lombok.Getter;

@Getter
public enum PricingModeEnum {

    SINGLE("single", "单一单价"),
    TIERED("tiered", "阶梯定价"),
    PER_CALL("per_call", "按次收费");

    private final String code;
    private final String desc;

    PricingModeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static PricingModeEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (PricingModeEnum mode : values()) {
            if (mode.getCode().equals(code)) {
                return mode;
            }
        }
        return null;
    }
}
