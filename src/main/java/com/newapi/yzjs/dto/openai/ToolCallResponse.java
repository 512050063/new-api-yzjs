package com.newapi.yzjs.dto.openai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ToolCallResponse {
    @JsonProperty("index")
    private Integer index;

    @JsonProperty("id")
    private String id;

    @JsonProperty("type")
    private Object type;

    @JsonProperty("function")
    private FunctionResponse function;
}
