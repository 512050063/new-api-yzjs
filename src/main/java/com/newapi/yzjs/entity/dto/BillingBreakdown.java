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
 * 计费明细总览
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "BillingBreakdown", description = "计费明细总览，该结构会写入日志 other 的 billing_details 键")
public class BillingBreakdown implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "总计金额")
    @JsonProperty("total_cost")
    private BigDecimal totalCost;

    @Schema(description = "计分明细列表")
    private List<BillingDetailItem> items;

}