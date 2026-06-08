package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("subscription_orders")
@Schema(description = "订阅订单")
public class SubscriptionOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单ID")
    private Long id;

    @TableField("user_id")
    @Schema(description = "用户ID")
    private Long userId;

    @TableField("plan_id")
    @Schema(description = "计划ID")
    private Integer planId;

    @TableField("money")
    @Schema(description = "金额")
    private Double money;

    @TableField("trade_no")
    @Schema(description = "交易号")
    private String tradeNo;

    @TableField("payment_method")
    @Schema(description = "支付方式")
    private String paymentMethod;

    @TableField("payment_provider")
    @Schema(description = "支付提供商")
    private String paymentProvider;

    @TableField("status")
    @Schema(description = "状态")
    private String status;

    @TableField("create_time")
    @Schema(description = "创建时间")
    private Long createTime;

    @TableField("complete_time")
    @Schema(description = "完成时间")
    private Long completeTime;

    @TableField("provider_payload")
    @Schema(description = "提供商数据")
    private String providerPayload;
}
