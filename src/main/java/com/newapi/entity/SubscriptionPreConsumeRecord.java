package com.newapi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("subscription_pre_consume_records")
public class SubscriptionPreConsumeRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @TableField("request_id")
    private String requestId;

    @TableField("user_id")
    private Integer userId;

    @TableField("user_subscription_id")
    private Integer userSubscriptionId;

    @TableField("pre_consumed")
    private Long preConsumed;

    @TableField("status")
    private String status;

    @TableField("created_at")
    private Long createdAt;

    @TableField("updated_at")
    private Long updatedAt;
}
