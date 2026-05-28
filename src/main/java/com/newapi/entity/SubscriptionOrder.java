package com.newapi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("subscription_orders")
public class SubscriptionOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("plan_id")
    private Integer planId;

    @TableField("money")
    private Double money;

    @TableField("trade_no")
    private String tradeNo;

    @TableField("payment_method")
    private String paymentMethod;

    @TableField("payment_provider")
    private String paymentProvider;

    @TableField("status")
    private String status;

    @TableField("create_time")
    private Long createTime;

    @TableField("complete_time")
    private Long completeTime;

    @TableField("provider_payload")
    private String providerPayload;
}
