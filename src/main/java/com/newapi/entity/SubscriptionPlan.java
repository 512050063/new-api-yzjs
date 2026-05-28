package com.newapi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("subscription_plans")
public class SubscriptionPlan extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("title")
    private String title;

    @TableField("subtitle")
    private String subtitle;

    @TableField("price_amount")
    private Double priceAmount;

    @TableField("currency")
    private String currency;

    @TableField("duration_unit")
    private String durationUnit;

    @TableField("duration_value")
    private Integer durationValue;

    @TableField("custom_seconds")
    private Long customSeconds;

    @TableField("enabled")
    private Boolean enabled;

    @TableField("sort_order")
    private Integer sortOrder;

    @TableField("stripe_price_id")
    private String stripePriceId;

    @TableField("creem_product_id")
    private String creemProductId;

    @TableField("max_purchase_per_user")
    private Integer maxPurchasePerUser;

    @TableField("upgrade_group")
    private String upgradeGroup;

    @TableField("total_amount")
    private Long totalAmount;

    @TableField("quota_reset_period")
    private String quotaResetPeriod;

    @TableField("quota_reset_custom_seconds")
    private Long quotaResetCustomSeconds;

    @TableField("created_at")
    private Long createdAt;

    @TableField("updated_at")
    private Long updatedAt;
}
