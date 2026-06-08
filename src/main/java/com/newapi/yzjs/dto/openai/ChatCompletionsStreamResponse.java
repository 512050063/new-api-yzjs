package com.newapi.yzjs.dto.openai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class ChatCompletionsStreamResponse {
    @JsonProperty("id")
    private String id;

    @JsonProperty("object")
    private String object;

    @JsonProperty("created")
    private Long created;

    @JsonProperty("model")
    private String model;

    @JsonProperty("system_fingerprint")
    private String systemFingerprint;

    @JsonProperty("choices")
    private List<ChatCompletionsStreamResponseChoice> choices;

    @JsonProperty("usage")
    private Usage usage;

    public boolean isFinished() {
        if (choices == null || choices.isEmpty()) {
            return false;
        }
        ChatCompletionsStreamResponseChoice choice = choices.get(0);
        return choice.getFinishReason() != null && !choice.getFinishReason().isEmpty();
    }

    public boolean isToolCall() {
        if (choices == null || choices.isEmpty()) {
            return false;
        }
        ChatCompletionsStreamResponseChoice choice = choices.get(0);
        return choice.getDelta() != null && choice.getDelta().getToolCalls() != null && !choice.getDelta().getToolCalls().isEmpty();
    }
}
