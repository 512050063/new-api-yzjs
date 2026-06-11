package com.newapi.yzjs.entity.enums;

public enum RedemptionStatusEnum {
    UNUSED(1, "未使用"),
    USED(2, "已使用"),
    EXPIRED(0, "已过期");

    private final int code;
    private final String label;

    RedemptionStatusEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getCode() { return code; }
    public String getLabel() { return label; }
}
