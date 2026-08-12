package com.newapi.yzjs.enums;

import cn.hutool.core.convert.ConverterRegistry;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Getter
public enum ModelCategoryEnum {

    TEXT("text", "文本模型"),
    VOICE("voice", "语音模型"),
    /**
     * 历史 vision 统一拆分为 vision_image / vision_video；
     * 保留 getByCode("vision") 别名兜底（返回 VISION_IMAGE，兼容老的 tiered_pricing.model_category 数据），
     * 并在写入时建议使用 code=vision_image / vision_video，避免 "code 重复导致 getByCode 歧义"。
     */
    VISION_IMAGE("vision_image", "视觉模型-图片生成"),
    VISION_VIDEO("vision_video", "视觉模型-视频生成"),
    EMBEDDING("embedding", "向量模型");

    /** 兼容 tiered_pricing.model_category 旧数据（"vision" 统一表示视觉大类） */
    public static final String LEGACY_VISION_CODE = "vision";

    static {
        // 给 Hutool 的 EnumConverter 打补丁：无论是 Hutool JSONUtil.toBean 还是 cn.hutool.core.convert.Convert.convert
        // 只要遇到 String → ModelCategoryEnum 转换，都优先走我们自定义的 of(name/code/alias) 三层兼容逻辑，
        // 直接避免 "Can not convert VISION_VIDEO to class ModelCategoryEnum" 这类 ConvertException。
        try {
            ConverterRegistry.getInstance().putCustom(ModelCategoryEnum.class,
                    (value, defaultValue) -> value == null ? defaultValue : of(String.valueOf(value)));
        } catch (Throwable t) {
            // 某些 Hutool 版本 putCustom 签名有差异，兜底忽略，不影响 Jackson 主链路
            log.warn("注册 Hutool ModelCategoryEnum 自定义转换失败（忽略，非致命）: {}", t.getMessage());
        }
    }

    private final String code;
    private final String desc;

    ModelCategoryEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Jackson 序列化：默认输出枚举 name()，保证写入 DB log.other 的 JSON 中 modelCategory 是 TEXT/VISION_VIDEO 这种常量名。
     * 若后续想改成输出 code，这里换成 getCode() 即可（同步调整 JsonCreator）。
     */
    @JsonValue
    public String toJsonValue() {
        return name();
    }

    /**
     * Jackson 反序列化：同时兼容 name（优先）和 code，以及历史 "vision" 别名。
     * 无论 log.other 里存的是 "VISION_VIDEO" / "vision_video" / "vision"，都能正确转成枚举。
     * 所有未知值返回 null 而非抛 ConvertException，避免打断轮询/计费主链路。
     */
    @JsonCreator
    public static ModelCategoryEnum of(Object raw) {
        if (raw == null) {
            return null;
        }
        final String v = String.valueOf(raw).trim();
        if (v.isEmpty() || "null".equalsIgnoreCase(v)) {
            return null;
        }
        // 1. 按枚举常量名匹配（Jackson 默认行为）。大小写不敏感兜底，兼容前端误传小写常量名。
        for (ModelCategoryEnum e : values()) {
            if (e.name().equalsIgnoreCase(v)) {
                return e;
            }
        }
        // 2. 按 code 精确匹配（vision_image / vision_video / text / voice / embedding）
        for (ModelCategoryEnum e : values()) {
            if (e.getCode().equalsIgnoreCase(v)) {
                return e;
            }
        }
        // 3. 历史别名兼容：tiered_pricing.model_category 存 "vision" -> 统一返回 VISION_IMAGE；
        //    后续业务（TieredBillingServiceImpl.resolveModelCategory）会结合 context.modelCategory 重新区分是图片还是视频。
        if (LEGACY_VISION_CODE.equalsIgnoreCase(v)) {
            return VISION_IMAGE;
        }
        // 4. 常见变体别名（历史脏数据 / 前端 / 日志里可能出现的拼写），命中即静默修复
        if ("IMAGE".equalsIgnoreCase(v) || "VISION_IMAGE_OLD".equalsIgnoreCase(v)
                || "VISION-IMAGE".equalsIgnoreCase(v) || "VISION IMAGE".equalsIgnoreCase(v)) {
            return VISION_IMAGE;
        }
        if ("VIDEO".equalsIgnoreCase(v) || "VISION_VIDEO_OLD".equalsIgnoreCase(v)
                || "VISION-VIDEO".equalsIgnoreCase(v) || "VISION VIDEO".equalsIgnoreCase(v)
                || "VIDEO_VISION".equalsIgnoreCase(v) || "VIDEOVISION".equalsIgnoreCase(v)) {
            return VISION_VIDEO;
        }
        log.warn("[ModelCategoryEnum.of] 无法识别的模型品类 raw={}，按 null 处理交由调用方兜底", raw);
        return null;
    }

    /**
     * 按 code 获取枚举。保留旧调用语义：
     * - "vision" 命中历史兼容别名 → 返回 VISION_IMAGE
     * - "vision_image" / "vision_video" / "text" / "voice" / "embedding" → 精确命中
     */
    public static ModelCategoryEnum getByCode(String code) {
        return of(code);
    }
}
