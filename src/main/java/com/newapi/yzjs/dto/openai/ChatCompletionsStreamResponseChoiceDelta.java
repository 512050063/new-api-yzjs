package com.newapi.yzjs.dto.openai;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class ChatCompletionsStreamResponseChoiceDelta {
    @JsonProperty("content")
    private String content;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonProperty("reasoning_content")
    private String reasoningContent;

    @JsonProperty("reasoning")
    private String reasoning;

    @JsonProperty("role")
    private String role;

    @JsonProperty("tool_calls")
    private List<ToolCallResponse> toolCalls;
}
