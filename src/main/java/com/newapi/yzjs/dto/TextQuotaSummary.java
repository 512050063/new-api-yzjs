
package com.newapi.yzjs.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TextQuotaSummary {
    private Integer promptTokens;
    private Integer completionTokens;
    private Integer totalTokens;
    private Integer cacheTokens;
    private Integer cacheCreationTokens;
    private Integer cacheCreationTokens5m;
    private Integer cacheCreationTokens1h;
    private Integer claudeCacheCreation5mTokens;
    private Integer claudeCacheCreation1hTokens;
    private Integer imageTokens;
    private Integer audioTokens;
    private String modelName;
    private String tokenName;
    private Long useTimeSeconds;
    private BigDecimal completionRatio;
    private BigDecimal cacheRatio;
    private BigDecimal imageRatio;
    private BigDecimal audioRatio;
    private BigDecimal modelRatio;
    private BigDecimal groupRatio;
    private BigDecimal modelPrice;
    private BigDecimal cacheCreationRatio;
    private BigDecimal cacheCreationRatio5m;
    private BigDecimal cacheCreationRatio1h;
    private BigDecimal quota;
    private Boolean isClaudeUsageSemantic;
    private String usageSemantic;
    private BigDecimal webSearchPrice;
    private Integer webSearchCallCount;
    private BigDecimal claudeWebSearchPrice;
    private Integer claudeWebSearchCallCount;
    private BigDecimal fileSearchPrice;
    private Integer fileSearchCallCount;
    private BigDecimal audioInputPrice;
    private BigDecimal imageGenerationCallPrice;
    private BigDecimal toolCallSurchargeQuota;
}
