package com.newapi.yzjs.entity.enums;

public enum KeyStatusEnum {
    ENABLED(1, "已启用"),
    DISABLED(2, "已禁用"),
    EXPIRED(3, "已过期"),
    EXHAUSTED(4, "已耗尽");

    private final int code;
    private final String label;

    KeyStatusEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getCode() { return code; }
    public String getLabel() { return label; }
}
