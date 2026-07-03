package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pricing")
@Schema(description = "定价")
public class Pricing extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("model_name")
    @Schema(description = "模型名称")
    private String modelName;

    @TableField("description")
    @Schema(description = "描述")
    private String description;

    @TableField("icon")
    @Schema(description = "图标")
    private String icon;

    @TableField("tag_name")
    @Schema(description = "标签名称")
    private String tagName;

    @TableField("suppliers_name")
    @Schema(description = "厂商名称")
    private String suppliersName;


    @TableField("groups")
    @Schema(description = "启用的分组")
    private String groups;

    @TableField("quota_type")
    @Schema(description = "配额类型")
    private Integer quotaType;

    @TableField("model_ratio")
    @Schema(description = "模型倍率(输入价格/M)")
    private BigDecimal modelRatio;

    @TableField("model_price")
    @Schema(description = "模型单价")
    private BigDecimal modelPrice;

    @TableField("owner_by")
    @Schema(description = "所有者")
    private String ownerBy;

    @TableField("completion_ratio")
    @Schema(description = "完成倍率（输出价格/M）")
    private BigDecimal completionRatio;

    @TableField("cache_ratio")
    @Schema(description = "缓存倍率（输出价格/M）")
    private BigDecimal cacheRatio;

    @TableField("create_cache_ratio")
    @Schema(description = "创建缓存倍率(缓存构建价格/M)")
    private BigDecimal createCacheRatio;

    @TableField("image_ratio")
    @Schema(description = "图片倍率（输入价格/M）")
    private BigDecimal imageRatio;

    @TableField("audio_ratio")
    @Schema(description = "音频倍率（输入价格/M）")
    private BigDecimal audioRatio;

    @TableField("audio_completion_ratio")
    @Schema(description = "音频完成倍率（输出价格/M）")
    private BigDecimal audioCompletionRatio;

    @TableField("billing_mode")
    @Schema(description = "收费模式(按量计费/按次计费)")
    private String billingMode;

    @TableField("billing_expr")
    @Schema(description = "计费表达式")
    private String billingExpr;
}
