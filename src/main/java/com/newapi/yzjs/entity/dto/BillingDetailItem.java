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

/**
 * 单行计费明细
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "BillingDetailItem", description = "单行计费明细")
public class BillingDetailItem implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "费用类型，如\"文本输入 (0-10000token)\"")
    @JsonProperty("fee_type")
    private String feeType;

    @Schema(description = "来源配置 ID，如\"tier-101\"")
    @JsonProperty("source_id")
    private String sourceId;

    @Schema(description = "用量展示字符串，如\"10000\"、\"1 张\"、\"-\"，允许 null")
    private String usage;

    @Schema(description = "单价，允许 null 表示\"-\"")
    @JsonProperty("unit_price")
    private BigDecimal unitPrice;

    @Schema(description = "系数，如 1.0 / 1.3")
    private BigDecimal coefficient;

    @Schema(description = "分项金额")
    private BigDecimal amount;

}