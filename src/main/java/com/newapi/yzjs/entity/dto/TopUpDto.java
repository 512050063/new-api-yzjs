package com.newapi.yzjs.entity.dto;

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
@Schema(name = "TopUpDto", description = "充值数据传输对象")
public class TopUpDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "充值ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "配额数量")
    private Long amount;

    @Schema(description = "金额")
    private Double money;

    @Schema(description = "支付方式")
    private String paymentMethod;

    @Schema(description = "支付提供商")
    private String paymentProvider;

}
