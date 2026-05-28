
package com.newapi.entity.dto;

import lombok.Data;

@Data
public class FetchModelsRequest {
    private String baseUrl;
    private Integer type;
    private String key;
}

