package com.newapi.yzjs.entity.enums;

public enum UserStatusEnum {
    ENABLED(1, "已启用"),
    DISABLED(2, "已禁用"),
    PENDING(3, "待审核");

    private final int code;
    private final String label;

    UserStatusEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getCode() { return code; }
    public String getLabel() { return label; }
}
