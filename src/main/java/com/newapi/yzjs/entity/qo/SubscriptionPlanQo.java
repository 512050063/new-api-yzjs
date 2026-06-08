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
@Schema(name = "SubscriptionPlanQo", description = "订阅计划查询对象")
public class SubscriptionPlanQo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "计划ID")
    private Long id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "是否启用")
    private Boolean enabled;

    @Schema(description = "货币")
    private String currency;

    @Schema(description = "持续时间单位")
    private String durationUnit;

    @Schema(description = "配额重置周期")
    private String quotaResetPeriod;

}
