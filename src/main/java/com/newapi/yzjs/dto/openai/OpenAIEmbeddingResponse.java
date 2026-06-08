package com.newapi.yzjs.dto.openai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class OpenAIEmbeddingResponse {
    @JsonProperty("object")
    private String object;

    @JsonProperty("data")
    private List<OpenAIEmbeddingResponseItem> data;

    @JsonProperty("model")
    private String model;

    @JsonProperty("usage")
    private Usage usage;
}
