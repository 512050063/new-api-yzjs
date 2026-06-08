
package com.newapi.yzjs.entity.dto;

import lombok.Data;
import java.util.List;

@Data
public class OllamaModelsResponse {
    private List<OllamaModel> models;

    @Data
    public static class OllamaModel {
        private String name;
    }
}

