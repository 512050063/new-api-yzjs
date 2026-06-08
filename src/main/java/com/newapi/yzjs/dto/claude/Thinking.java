package com.newapi.yzjs.dto.claude;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class Thinking {
    @JsonProperty("type")
    private String type;

    @JsonProperty("budget_tokens")
    private Integer budgetTokens;

    @JsonProperty("display")
    private String display;
}
