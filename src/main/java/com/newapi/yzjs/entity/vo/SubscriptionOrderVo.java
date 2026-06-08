package com.newapi.yzjs.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.io.Serializable;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "SubscriptionOrderVo", description = "订阅订单视图对象")
public class SubscriptionOrderVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "订单ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "计划ID")
    private Integer planId;

    @Schema(description = "金额")
    private Double money;

    @Schema(description = "交易号")
    private String tradeNo;

    @Schema(description = "支付方式")
    private String paymentMethod;

    @Schema(description = "支付提供商")
    private String paymentProvider;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "创建时间")
    private Long createTime;

    @Schema(description = "完成时间")
    private Long completeTime;

    @Schema(description = "提供商负载")
    private String providerPayload;

}
