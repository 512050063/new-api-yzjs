package com.newapi.yzjs.entity.enums;

public enum ChannelStatusEnum {
    ENABLED(1, "已启用"),
    DISABLED(2, "已禁用"),
    AUTO_DISABLED(3, "自动禁用");

    private final int code;
    private final String label;

    ChannelStatusEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getCode() { return code; }
    public String getLabel() { return label; }
}
