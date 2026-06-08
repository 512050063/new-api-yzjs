package com.newapi.yzjs.dto.openai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ResponseFormat {
    @JsonProperty("type")
    private String type;

    @JsonProperty("json_schema")
    private Object jsonSchema;
}
