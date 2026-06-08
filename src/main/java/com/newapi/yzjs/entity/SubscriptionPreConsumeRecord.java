package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("subscription_pre_consume_records")
@Schema(description = "订阅预消费记录")
public class SubscriptionPreConsumeRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "记录ID")
    private Long id;

    @TableField("request_id")
    @Schema(description = "请求ID")
    private String requestId;

    @TableField("user_id")
    @Schema(description = "用户ID")
    private Integer userId;

    @TableField("user_subscription_id")
    @Schema(description = "用户订阅ID")
    private Integer userSubscriptionId;

    @TableField("pre_consumed")
    @Schema(description = "预消费")
    private Long preConsumed;

    @TableField("status")
    @Schema(description = "状态")
    private String status;

    @TableField("created_at")
    @Schema(description = "创建时间")
    private Long createdAt;

    @TableField("updated_at")
    @Schema(description = "更新时间")
    private Long updatedAt;
}
