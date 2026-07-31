package com.newapi.yzjs.enums;

import lombok.Getter;

@Getter
public enum BillingModeEnum {

    PROGRESSIVE("progressive", "分段累进"),
    FLAT("flat", "全额阶梯");

    private final String code;
    private final String desc;

    BillingModeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static BillingModeEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (BillingModeEnum mode : values()) {
            if (mode.getCode().equals(code)) {
                return mode;
            }
        }
        return null;
    }
}
