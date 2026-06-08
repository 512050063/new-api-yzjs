package com.newapi.yzjs.dto.openai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class WebSearchOptions {
    @JsonProperty("search_context_size")
    private String searchContextSize;

    @JsonProperty("user_location")
    private Object userLocation;
}
