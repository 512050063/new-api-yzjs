package com.newapi.yzjs.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Schema(name = "EndpointInfo", description = "端点信息")
public class EndpointInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "路径")
    private String path;

    @Schema(description = "方法")
    private String method;
}
