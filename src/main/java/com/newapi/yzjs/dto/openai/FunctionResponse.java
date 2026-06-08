package com.newapi.yzjs.dto.openai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class FunctionResponse {
    @JsonProperty("description")
    private String description;

    @JsonProperty("name")
    private String name;

    @JsonProperty("parameters")
    private Object parameters;

    @JsonProperty("arguments")
    private String arguments;
}
