package com.newapi.yzjs.dto.claude;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ClaudeMessage {
    @JsonProperty("role")
    private String role;

    @JsonProperty("content")
    private Object content;

    public boolean isStringContent() {
        return content instanceof String;
    }

    public String getStringContent() {
        if (content instanceof String) {
            return (String) content;
        }
        return "";
    }
}
