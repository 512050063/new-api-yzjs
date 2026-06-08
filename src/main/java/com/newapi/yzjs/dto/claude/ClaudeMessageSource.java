package com.newapi.yzjs.dto.claude;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ClaudeMessageSource {
    @JsonProperty("type")
    private String type;

    @JsonProperty("media_type")
    private String mediaType;

    @JsonProperty("data")
    private Object data;

    @JsonProperty("url")
    private String url;
}
