package com.newapi.yzjs.dto.openai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class StreamOptions {
    @JsonProperty("include_usage")
    private Boolean includeUsage;

    @JsonProperty("include_obfuscation")
    private Boolean includeObfuscation;
}
