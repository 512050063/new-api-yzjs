package com.newapi.yzjs.dto.claude;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ClaudeCacheCreationUsage {
    @JsonProperty("ephemeral_5m_input_tokens")
    private Integer ephemeral5mInputTokens;

    @JsonProperty("ephemeral_1h_input_tokens")
    private Integer ephemeral1hInputTokens;
}
