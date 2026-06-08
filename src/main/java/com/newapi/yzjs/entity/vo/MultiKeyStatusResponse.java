
package com.newapi.yzjs.entity.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class MultiKeyStatusResponse {
    private List<KeyStatus> keys;
    private Integer total;
    private Integer page;
    private Integer pageSize;
    private Integer totalPages;
    private Integer enabledCount;
    private Integer manualDisabledCount;
    private Integer autoDisabledCount;
}

