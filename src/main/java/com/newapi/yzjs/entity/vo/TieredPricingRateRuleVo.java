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
import java.math.BigDecimal;
import java.util.Date;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "TieredPricingRateRuleVo", description = "费率规则视图对象")
public class TieredPricingRateRuleVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "费率规则ID")
    private Long id;

    @Schema(description = "主表ID")
    private Long pricingId;

    @Schema(description = "规则类型: time_slot/date_priority/date_regular")
    private String ruleType;

    @Schema(description = "规则名称")
    private String ruleName;

    @Schema(description = "时间段开始 HH:mm, 仅time_slot")
    private String startTime;

    @Schema(description = "时间段结束 HH:mm, 支持跨天(end<=start)")
    private String endTime;

    @Schema(description = "日期开始 MM-dd, 每年循环, 仅date_*")
    private String startDate;

    @Schema(description = "日期结束 MM-dd, 支持跨年(end<=start)")
    private String endDate;

    @Schema(description = "费率系数(倍), <1打折 >1加价")
    private BigDecimal rateMultiplier;

    @Schema(description = "优先级, 越大越优先")
    private Integer priority;

    @Schema(description = "状态: 0-停用, 1-启用")
    private Integer status;

    @Schema(description = "排序")
    private Integer sortOrder;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private Date createdAt;

    @Schema(description = "更新时间")
    private Date updatedAt;

}