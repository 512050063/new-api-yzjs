
package com.newapi.yzjs.entity.dto;

import lombok.Data;

@Data
public class MultiKeyManageRequest {
    private Long channelId;
    private String action;
    private Integer keyIndex;
    private Integer page;
    private Integer pageSize;
    private Integer status;
}

