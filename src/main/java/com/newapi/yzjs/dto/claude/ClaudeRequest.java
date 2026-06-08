package com.newapi.yzjs.dto.claude;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ClaudeRequest {
    @JsonProperty("model")
    private String model;

    @JsonProperty("prompt")
    private String prompt;

    @JsonProperty("system")
    private Object system;

    @JsonProperty("messages")
    private List<ClaudeMessage> messages;

    @JsonProperty("max_tokens")
    private Integer maxTokens;

    @JsonProperty("max_tokens_to_sample")
    private Integer maxTokensToSample;

    @JsonProperty("stop_sequences")
    private List<String> stopSequences;

    @JsonProperty("temperature")
    private Double temperature;

    @JsonProperty("top_p")
    private Double topP;

    @JsonProperty("top_k")
    private Integer topK;

    @JsonProperty("stream")
    private Boolean stream;

    @JsonProperty("tools")
    private Object tools;

    @JsonProperty("tool_choice")
    private Object toolChoice;

    @JsonProperty("thinking")
    private Thinking thinking;

    @JsonProperty("output_config")
    private Object outputConfig;

    public boolean isStream() {
        return stream != null && stream;
    }

    public void setModelName(String modelName) {
        if (modelName != null && !modelName.isEmpty()) {
            this.model = modelName;
        }
    }
}
