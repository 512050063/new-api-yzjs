package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tiered_pricing")
@Schema(description = "阶梯定价主表")
public class TieredPricing extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("model_name")
    @Schema(description = "模型名称")
    private String modelName;

    @TableField("model_id")
    @Schema(description = "模型唯一ID")
    private String modelId;

    @TableField("model_category")
    @Schema(description = "模型品类: text/voice/vision/embedding")
    private String modelCategory;

    @TableField("model_version")
    @Schema(description = "模型版本")
    private String modelVersion;

    @TableField("business_scenario")
    @Schema(description = "适用业务场景")
    private String businessScenario;

    @TableField("supplier_name")
    @Schema(description = "供应商名称")
    private String supplierName;

    @TableField("pricing_status")
    @Schema(description = "定价状态: 0-停用, 1-启用")
    private Integer pricingStatus;

    @TableField("pricing_mode")
    @Schema(description = "定价模式: single-单一单价, tiered-阶梯定价, per_call-按次收费")
    private String pricingMode;

    @TableField("per_call_price")
    @Schema(description = "按次单价(元/次)")
    private java.math.BigDecimal perCallPrice;

    @TableField("effective_time")
    @Schema(description = "生效时间")
    private Date effectiveTime;

    @TableField("expire_time")
    @Schema(description = "过期时间")
    private Date expireTime;

    @TableField("remark")
    @Schema(description = "备注")
    private String remark;

}
