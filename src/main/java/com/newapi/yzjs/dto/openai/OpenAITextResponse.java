package com.newapi.yzjs.dto.openai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenAITextResponse {
    @JsonProperty("id")
    private String id;

    @JsonProperty("object")
    private String object;

    @JsonProperty("created")
    private Object created;

    @JsonProperty("model")
    private String model;

    @JsonProperty("choices")
    private List<OpenAITextResponseChoice> choices;

    @JsonProperty("error")
    private Object error;

    @JsonProperty("usage")
    private Usage usage;
}
