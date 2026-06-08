
package com.newapi.yzjs.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OpenAIModelsResponse {
    private String object;
    private List<OpenAIModel> data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OpenAIModel {
        private String id;
        private String object;
        private Long created;
        private String ownedBy;
    }

    public static OpenAIModelsResponse createSampleResponse() {
        List<OpenAIModel> modelList = new ArrayList<>();
        String[] modelNames = {"gpt-4", "gpt-4-turbo", "gpt-4o", "gpt-4o-mini", 
                               "gpt-3.5-turbo", "gpt-3.5-turbo-16k",
                               "claude-3-opus", "claude-3-sonnet", "claude-3-haiku",
                               "gemini-pro", "gemini-1.5-pro", "gemini-1.5-flash",
                               "llama-3-70b", "llama-3-8b",
                               "qwen-turbo", "qwen-plus", "qwen-max"};
        
        for (String name : modelNames) {
            modelList.add(OpenAIModel.builder()
                    .id(name)
                    .object("model")
                    .created(1626777600L)
                    .ownedBy("new-api")
                    .build());
        }
        
        return OpenAIModelsResponse.builder()
                .object("list")
                .data(modelList)
                .build();
    }
}
