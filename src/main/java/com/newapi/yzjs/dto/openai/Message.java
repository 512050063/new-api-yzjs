package com.newapi.yzjs.dto.openai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class Message {
    @JsonProperty("role")
    private String role;

    @JsonProperty("content")
    private Object content;

    @JsonProperty("name")
    private String name;

    @JsonProperty("prefix")
    private Boolean prefix;

    @JsonProperty("reasoning_content")
    private String reasoningContent;

    @JsonProperty("reasoning")
    private String reasoning;

    @JsonProperty("tool_calls")
    private Object toolCalls;

    @JsonProperty("tool_call_id")
    private String toolCallId;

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
