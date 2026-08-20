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
 * 费率规则计算明细
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "RateRuleMultiplierDetail", description = "费率规则计算明细")
public class RateRuleMultiplierDetail implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "组合费率系数，默认 1.0")
    private BigDecimal multiplier = BigDecimal.ONE;

    @Schema(description = "命中的费率规则列表")
    @JsonProperty("applied_rules")
    private List<AppliedRateRule> appliedRules;

    /**
     * 命中的费率规则
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AppliedRateRule implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(description = "费率规则 ID")
        @JsonProperty("id")
        private Long id;

        @Schema(description = "规则名称")
        @JsonProperty("rule_name")
        private String ruleName;

        @Schema(description = "规则类型：time_slot/date_priority/date_regular")
        @JsonProperty("rule_type")
        private String ruleType;

        @Schema(description = "费率系数(倍)")
        @JsonProperty("rate_multiplier")
        private BigDecimal rateMultiplier;

    }

}