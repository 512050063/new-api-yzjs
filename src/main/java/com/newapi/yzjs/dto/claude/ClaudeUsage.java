package com.newapi.yzjs.dto.claude;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ClaudeUsage {
    @JsonProperty("input_tokens")
    private Integer inputTokens;

    @JsonProperty("cache_creation_input_tokens")
    private Integer cacheCreationInputTokens;

    @JsonProperty("cache_read_input_tokens")
    private Integer cacheReadInputTokens;

    @JsonProperty("output_tokens")
    private Integer outputTokens;

    @JsonProperty("cache_creation")
    private ClaudeCacheCreationUsage cacheCreation;

    @JsonProperty("claude_cache_creation_5_m_tokens")
    private Integer claudeCacheCreation5mTokens;

    @JsonProperty("claude_cache_creation_1_h_tokens")
    private Integer claudeCacheCreation1hTokens;

    @JsonProperty("server_tool_use")
    private ClaudeServerToolUse serverToolUse;
}
