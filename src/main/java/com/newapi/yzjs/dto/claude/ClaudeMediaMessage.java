package com.newapi.yzjs.dto.claude;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ClaudeMediaMessage {
    @JsonProperty("type")
    private String type;

    @JsonProperty("text")
    private String text;

    @JsonProperty("model")
    private String model;

    @JsonProperty("source")
    private ClaudeMessageSource source;

    @JsonProperty("usage")
    private ClaudeUsage usage;

    @JsonProperty("stop_reason")
    private String stopReason;

    @JsonProperty("partial_json")
    private String partialJson;

    @JsonProperty("role")
    private String role;

    @JsonProperty("thinking")
    private String thinking;

    @JsonProperty("signature")
    private String signature;

    @JsonProperty("delta")
    private String delta;

    @JsonProperty("id")
    private String id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("input")
    private Object input;

    @JsonProperty("content")
    private Object content;

    @JsonProperty("tool_use_id")
    private String toolUseId;
}
