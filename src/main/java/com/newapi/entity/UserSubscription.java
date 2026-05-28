package com.newapi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("user_subscriptions")
public class UserSubscription implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("plan_id")
    private Long planId;

    @TableField("amount_total")
    private Long amountTotal;

    @TableField("amount_used")
    private Long amountUsed;

    @TableField("start_time")
    private Long startTime;

    @TableField("end_time")
    private Long endTime;

    @TableField("status")
    private String status;

    @TableField("source")
    private String source;

    @TableField("last_reset_time")
    private Long lastResetTime;

    @TableField("next_reset_time")
    private Long nextResetTime;

    @TableField("upgrade_group")
    private String upgradeGroup;

    @TableField("prev_user_group")
    private String prevUserGroup;

    @TableField("created_at")
    private Long createdAt;

    @TableField("updated_at")
    private Long updatedAt;
}
