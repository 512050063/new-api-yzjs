package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@TableName("user_subscriptions")
@Schema(description = "用户订阅")
public class UserSubscription implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订阅ID")
    private Long id;

    @TableField("user_id")
    @Schema(description = "用户ID")
    private Long userId;

    @TableField("plan_id")
    @Schema(description = "计划ID")
    private Long planId;

    @TableField("amount_total")
    @Schema(description = "总金额")
    private Long amountTotal;

    @TableField("amount_used")
    @Schema(description = "已用金额")
    private Long amountUsed;

    @TableField("start_time")
    @Schema(description = "开始时间")
    private Long startTime;

    @TableField("end_time")
    @Schema(description = "结束时间")
    private Long endTime;

    @TableField("status")
    @Schema(description = "状态")
    private String status;

    @TableField("source")
    @Schema(description = "来源")
    private String source;

    @TableField("last_reset_time")
    @Schema(description = "上次重置时间")
    private Long lastResetTime;

    @TableField("next_reset_time")
    @Schema(description = "下次重置时间")
    private Long nextResetTime;

    @TableField("upgrade_group")
    @Schema(description = "升级组")
    private String upgradeGroup;

    @TableField("prev_user_group")
    @Schema(description = "之前用户组")
    private String prevUserGroup;

    @TableField("created_at")
    @Schema(description = "创建时间")
    private Date createdAt;

    @TableField("updated_at")
    @Schema(description = "更新时间")
    private Date updatedAt;
}
