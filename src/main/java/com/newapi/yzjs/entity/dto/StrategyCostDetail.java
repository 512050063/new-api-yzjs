package com.newapi.yzjs.entity.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 策略层计算结果（内部使用，snake_case 序列化保持一致）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "StrategyCostDetail", description = "策略层计算结果（内部使用）")
public class StrategyCostDetail implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "总计金额")
    @JsonProperty("total_cost")
    private BigDecimal totalCost;

    @Schema(description = "计分明细列表")
    private List<BillingDetailItem> items;

}