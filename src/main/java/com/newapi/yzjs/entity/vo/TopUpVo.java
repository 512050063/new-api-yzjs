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
@Schema(name = "TopUpVo", description = "充值视图对象")
public class TopUpVo implements Serializable {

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

    @Schema(description = "交易号")
    private String tradeNo;

    @Schema(description = "支付方式")
    private String paymentMethod;

    @Schema(description = "支付提供商")
    private String paymentProvider;

    @Schema(description = "创建时间")
    private Long createTime;

    @Schema(description = "完成时间")
    private Long completeTime;

    @Schema(description = "状态")
    private String status;

}
