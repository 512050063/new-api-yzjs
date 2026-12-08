package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@TableName("subscription_plans")
@Schema(description = "订阅套餐")
public class SubscriptionPlan implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @TableField("title")
    private String title;

    @TableField("subtitle")
    private String subtitle;

    @TableField("price_amount")
    private BigDecimal priceAmount;

    @TableField("currency")
    private String currency;

    @TableField("duration_unit")
    private String durationUnit;

    @TableField("duration_value")
    private Long durationValue;

    @TableField("custom_seconds")
    private Long customSeconds;

    @TableField("enabled")
    private Integer enabled;

    @TableField("sort_order")
    private Long sortOrder;

    @TableField("max_purchase_per_user")
    private Long maxPurchasePerUser;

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

    @TableField("deleted")
    private Integer deleted;
}
