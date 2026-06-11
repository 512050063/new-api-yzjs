package com.newapi.yzjs.entity.enums;

public enum ModelStatusEnum {
    ENABLED(1, "已启用"),
    DISABLED(0, "已禁用");

    private final int code;
    private final String label;

    ModelStatusEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getCode() { return code; }
    public String getLabel() { return label; }
}
