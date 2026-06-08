package com.newapi.yzjs.dto.claude;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class ClaudeResponse {
    @JsonProperty("id")
    private String id;

    @JsonProperty("type")
    private String type;

    @JsonProperty("role")
    private String role;

    @JsonProperty("content")
    private List<ClaudeMediaMessage> content;

    @JsonProperty("completion")
    private String completion;

    @JsonProperty("stop_reason")
    private String stopReason;

    @JsonProperty("model")
    private String model;

    @JsonProperty("error")
    private Object error;

    @JsonProperty("usage")
    private ClaudeUsage usage;

    @JsonProperty("index")
    private Integer index;

    @JsonProperty("content_block")
    private ClaudeMediaMessage contentBlock;

    @JsonProperty("delta")
    private ClaudeMediaMessage delta;

    @JsonProperty("message")
    private ClaudeMediaMessage message;
}
