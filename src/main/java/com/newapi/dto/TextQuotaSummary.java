
package com.newapi.dto;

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
    private Double completionRatio;
    private Double cacheRatio;
    private Double imageRatio;
    private Double audioRatio;
    private Double modelRatio;
    private Double groupRatio;
    private Double modelPrice;
    private Double cacheCreationRatio;
    private Double cacheCreationRatio5m;
    private Double cacheCreationRatio1h;
    private Integer quota;
    private Boolean isClaudeUsageSemantic;
    private String usageSemantic;
    private Double webSearchPrice;
    private Integer webSearchCallCount;
    private Double claudeWebSearchPrice;
    private Integer claudeWebSearchCallCount;
    private Double fileSearchPrice;
    private Integer fileSearchCallCount;
    private Double audioInputPrice;
    private Double imageGenerationCallPrice;
    private BigDecimal toolCallSurchargeQuota;
}
