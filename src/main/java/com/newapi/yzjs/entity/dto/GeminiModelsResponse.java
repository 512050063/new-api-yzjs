
package com.newapi.yzjs.entity.dto;

import lombok.Data;
import java.util.List;

@Data
public class GeminiModelsResponse {
    private List<GeminiModel> models;
    private String nextPageToken;

    @Data
    public static class GeminiModel {
        private Object name;
    }
}

