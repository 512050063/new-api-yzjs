package com.newapi.yzjs.dto.openai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class OpenAIEmbeddingResponseItem {
    @JsonProperty("object")
    private String object;

    @JsonProperty("index")
    private Integer index;

    @JsonProperty("embedding")
    private List<Double> embedding;
}
