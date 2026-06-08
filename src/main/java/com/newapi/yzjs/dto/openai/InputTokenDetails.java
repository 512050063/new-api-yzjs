package com.newapi.yzjs.dto.openai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class InputTokenDetails {
    @JsonProperty("cached_tokens")
    private Integer cachedTokens;

    @JsonProperty("cached_creation_tokens")
    private Integer cachedCreationTokens;

    @JsonProperty("text_tokens")
    private Integer textTokens;

    @JsonProperty("audio_tokens")
    private Integer audioTokens;

    @JsonProperty("image_tokens")
    private Integer imageTokens;
}
