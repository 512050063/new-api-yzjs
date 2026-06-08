package com.newapi.yzjs.dto.openai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class Usage {
    @JsonProperty("prompt_tokens")
    private Integer promptTokens;

    @JsonProperty("completion_tokens")
    private Integer completionTokens;

    @JsonProperty("total_tokens")
    private Integer totalTokens;

    @JsonProperty("prompt_cache_hit_tokens")
    private Integer promptCacheHitTokens;

    @JsonProperty("usage_semantic")
    private String usageSemantic;

    @JsonProperty("usage_source")
    private String usageSource;

    @JsonProperty("prompt_tokens_details")
    private InputTokenDetails promptTokensDetails;

    @JsonProperty("completion_tokens_details")
    private OutputTokenDetails completionTokensDetails;

    @JsonProperty("input_tokens")
    private Integer inputTokens;

    @JsonProperty("output_tokens")
    private Integer outputTokens;

    @JsonProperty("input_tokens_details")
    private InputTokenDetails inputTokensDetails;

    @JsonProperty("claude_cache_creation_5_m_tokens")
    private Integer claudeCacheCreation5mTokens;

    @JsonProperty("claude_cache_creation_1_h_tokens")
    private Integer claudeCacheCreation1hTokens;

    @JsonProperty("cost")
    private Object cost;
}
