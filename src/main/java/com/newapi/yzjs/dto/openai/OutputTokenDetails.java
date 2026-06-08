package com.newapi.yzjs.dto.openai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class OutputTokenDetails {
    @JsonProperty("text_tokens")
    private Integer textTokens;

    @JsonProperty("audio_tokens")
    private Integer audioTokens;

    @JsonProperty("image_tokens")
    private Integer imageTokens;

    @JsonProperty("reasoning_tokens")
    private Integer reasoningTokens;
}
