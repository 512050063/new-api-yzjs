package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tiered_pricing_rate_rule")
@Schema(description = "阶梯定价费率规则")
public class TieredPricingRateRule extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("pricing_id")
    @Schema(description = "主表ID")
    private Long pricingId;

    @TableField("rule_type")
    @Schema(description = "规则类型: time_slot/date_priority/date_regular")
    private String ruleType;

    @TableField("rule_name")
    @Schema(description = "规则名称")
    private String ruleName;

    @TableField("start_time")
    @Schema(description = "时间段开始 HH:mm, 仅time_slot")
    private String startTime;

    @TableField("end_time")
    @Schema(description = "时间段结束 HH:mm, 支持跨天(end<=start)")
    private String endTime;

    @TableField("start_date")
    @Schema(description = "日期开始 MM-dd, 每年循环, 仅date_*")
    private String startDate;

    @TableField("end_date")
    @Schema(description = "日期结束 MM-dd, 支持跨年(end<=start)")
    private String endDate;

    @TableField("rate_multiplier")
    @Schema(description = "费率系数(倍), <1打折 >1加价")
    private BigDecimal rateMultiplier;

    @TableField("priority")
    @Schema(description = "优先级, 越大越优先")
    private Integer priority;

    @TableField("status")
    @Schema(description = "状态: 0-停用, 1-启用")
    private Integer status;

    @TableField("sort_order")
    @Schema(description = "排序")
    private Integer sortOrder;

    @TableField("remark")
    @Schema(description = "备注")
    private String remark;

}