
package com.newapi.yzjs.entity.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class KeyStatus {
    private Integer index;
    private Integer status;
    private Long disabledTime;
    private String reason;
    private String keyPreview;
}

