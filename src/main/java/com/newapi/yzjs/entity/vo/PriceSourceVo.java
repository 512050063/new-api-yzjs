package com.newapi.yzjs.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;

@Data
@SuperBuilder
@Schema(name = "PriceSourceVo", description = "价格来源VO")
public class PriceSourceVo implements Serializable {

    private Long id;
    private String name;
    private String type;
    private String baseUrl;
    private String endpointType;
    private Integer enabled;
    private Long channelId;
    private String extraConfig;
}
