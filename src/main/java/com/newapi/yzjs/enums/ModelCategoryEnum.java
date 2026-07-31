package com.newapi.yzjs.enums;

import lombok.Getter;

@Getter
public enum ModelCategoryEnum {

    TEXT("text", "文本模型"),
    VOICE("voice", "语音模型"),
    VISION_IMAGE("vision", "视觉模型-图片生成"),
    VISION_VIDEO("vision", "视觉模型-视频生成"),
    EMBEDDING("embedding", "向量模型");

    private final String code;
    private final String desc;

    ModelCategoryEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static ModelCategoryEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (ModelCategoryEnum category : values()) {
            if (category.getCode().equals(code)) {
                return category;
            }
        }
        return null;
    }
}
