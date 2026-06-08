package com.newapi.yzjs.dto.openai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ChatCompletionsStreamResponseChoice {
    @JsonProperty("delta")
    private ChatCompletionsStreamResponseChoiceDelta delta;

    @JsonProperty("logprobs")
    private Object logprobs;

    @JsonProperty("finish_reason")
    private String finishReason;

    @JsonProperty("index")
    private Integer index;
}
