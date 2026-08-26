package com.newapi.yzjs.dto.openai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GeneralOpenAIRequest {
    @JsonProperty("model")
    private String model;

    @JsonProperty("messages")
    private List<Message> messages;

    @JsonProperty("prompt")
    private Object prompt;

    @JsonProperty("stream")
    private Boolean stream;

    @JsonProperty("stream_options")
    private StreamOptions streamOptions;

    @JsonProperty("max_tokens")
    private Integer maxTokens;

    @JsonProperty("max_completion_tokens")
    private Integer maxCompletionTokens;

    @JsonProperty("temperature")
    private Double temperature;

    @JsonProperty("top_p")
    private Double topP;
    
    @JsonProperty("topP")
    public void setTopPFromCamel(Double topP) {
        this.topP = topP;
    }

    @JsonProperty("top_k")
    private Integer topK;
    
    @JsonProperty("topK")
    public void setTopKFromCamel(Integer topK) {
        this.topK = topK;
    }

    @JsonProperty("stop")
    private Object stop;

    @JsonProperty("n")
    private Integer n;

    @JsonProperty("input")
    private Object input;

    @JsonProperty("instruction")
    private String instruction;

    @JsonProperty("size")
    private String size;

    @JsonProperty("frequency_penalty")
    private Double frequencyPenalty;
    
    @JsonProperty("frequencyPenalty")
    public void setFrequencyPenaltyFromCamel(Double frequencyPenalty) {
        this.frequencyPenalty = frequencyPenalty;
    }

    @JsonProperty("presence_penalty")
    private Double presencePenalty;
    
    @JsonProperty("presencePenalty")
    public void setPresencePenaltyFromCamel(Double presencePenalty) {
        this.presencePenalty = presencePenalty;
    }

    @JsonProperty("response_format")
    private String responseFormat;

    @JsonProperty("seed")
    private Double seed;

    @JsonProperty("parallel_tool_calls")
    private Boolean parallelToolCalls;

    @JsonProperty("tools")
    private List<ToolCallRequest> tools;

    @JsonProperty("tool_choice")
    private Object toolChoice;

    @JsonProperty("logprobs")
    private Boolean logprobs;

    @JsonProperty("top_logprobs")
    private Integer topLogprobs;

    @JsonProperty("dimensions")
    private Integer dimensions;

    @JsonProperty("web_search_options")
    private WebSearchOptions webSearchOptions;

    private String group;

    public boolean isStream() {
        return stream != null && stream;
    }

    public void setModelName(String modelName) {
        if (modelName != null && !modelName.isEmpty()) {
            this.model = modelName;
        }
    }

    public Integer getEffectiveMaxTokens() {
        if (maxCompletionTokens != null) {
            return maxCompletionTokens;
        }
        return maxTokens;
    }
}
