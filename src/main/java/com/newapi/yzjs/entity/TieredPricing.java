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

    @TableField("billing_mode")
    @Schema(description = "计费模式: progressive-分段累进, flat-全额阶梯")
    private String billingMode;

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

    @TableField("model_icon")
    @Schema(description = "模型Logo图片URL(MinIO路径)")
    private String modelIcon;

    @TableField("context_length")
    @Schema(description = "最大上下文长度Token数")
    private Long contextLength;

    @TableField("input_modalities")
    @Schema(description = "输入模态逗号分隔text/image/audio/video/file")
    private String inputModalities;

    @TableField("output_modalities")
    @Schema(description = "输出模态逗号分隔")
    private String outputModalities;

    @TableField("capabilities")
    @Schema(description = "能力标签逗号分隔")
    private String capabilities;

    @TableField("batch_limit")
    @Schema(description = "单次批量上限张次")
    private Integer batchLimit;

    @Schema(description = "定价范围: -1官方参考定价 0-全局阶梯(默认), 1-渠道阶梯")
    @TableField("pricing_scope")
    private Integer pricingScope;

    @Schema(description = "关联渠道ID(pricing_scope=1时有效)")
    @TableField("channel_id")
    private Long channelId;

    @Schema(description = "关联的官方参考定价主表ID(pricing_scope=-1)")
    @TableField("official_ref_id")
    private Long officialRefId;

    @Schema(description = "转发策略: cost_first-成本优先, latency_first-延迟优先, smart-智能加权(默认)")
    @TableField("forward_strategy")
    private String forwardStrategy;

}
