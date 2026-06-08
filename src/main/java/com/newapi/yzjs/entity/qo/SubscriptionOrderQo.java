package com.newapi.yzjs.entity.qo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "SubscriptionOrderQo", description = "订阅订单查询对象")
public class SubscriptionOrderQo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "订单ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "计划ID")
    private Integer planId;

    @Schema(description = "交易号")
    private String tradeNo;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "支付方式")
    private String paymentMethod;

    @Schema(description = "支付提供商")
    private String paymentProvider;

}
