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
@Schema(name = "TopUpQo", description = "充值查询对象")
public class TopUpQo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "充值ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "交易号")
    private String tradeNo;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "支付方式")
    private String paymentMethod;

    @Schema(description = "支付提供商")
    private String paymentProvider;

    @Schema(description = "开始时间戳")
    private Long startTimestamp;

    @Schema(description = "结束时间戳")
    private Long endTimestamp;

    @Schema(description = "页码")
    private Integer pageNum;

    @Schema(description = "每页数量")
    private Integer pageSize;

}
