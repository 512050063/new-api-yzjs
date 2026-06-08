package com.newapi.yzjs.dto.claude;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ClaudeServerToolUse {
    @JsonProperty("web_search_requests")
    private Integer webSearchRequests;
}
