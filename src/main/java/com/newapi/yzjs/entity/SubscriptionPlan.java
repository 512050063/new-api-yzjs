package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("subscription_plans")
@Schema(description = "订阅计划")
public class SubscriptionPlan extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("title")
    @Schema(description = "标题")
    private String title;

    @TableField("subtitle")
    @Schema(description = "副标题")
    private String subtitle;

    @TableField("price_amount")
    @Schema(description = "价格金额")
    private Double priceAmount;

    @TableField("currency")
    @Schema(description = "货币")
    private String currency;

    @TableField("duration_unit")
    @Schema(description = "持续时间单位")
    private String durationUnit;

    @TableField("duration_value")
    @Schema(description = "持续时间值")
    private Integer durationValue;

    @TableField("custom_seconds")
    @Schema(description = "自定义秒数")
    private Long customSeconds;

    @TableField("enabled")
    @Schema(description = "是否启用")
    private Boolean enabled;

    @TableField("sort_order")
    @Schema(description = "排序")
    private Integer sortOrder;

    @TableField("stripe_price_id")
    @Schema(description = "Stripe价格ID")
    private String stripePriceId;

    @TableField("creem_product_id")
    @Schema(description = "Creem产品ID")
    private String creemProductId;

    @TableField("max_purchase_per_user")
    @Schema(description = "每用户最大购买数")
    private Integer maxPurchasePerUser;

    @TableField("upgrade_group")
    @Schema(description = "升级组")
    private String upgradeGroup;

    @TableField("total_amount")
    @Schema(description = "总金额")
    private Long totalAmount;

    @TableField("quota_reset_period")
    @Schema(description = "配额重置周期")
    private String quotaResetPeriod;

    @TableField("quota_reset_custom_seconds")
    @Schema(description = "配额重置自定义秒数")
    private Long quotaResetCustomSeconds;

    @TableField("created_at")
    @Schema(description = "创建时间")
    private Long createdAt;

    @TableField("updated_at")
    @Schema(description = "更新时间")
    private Long updatedAt;
}
