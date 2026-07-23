package com.newapi.yzjs.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "CreationModelVo", description = "AI 创作工具模型能力")
public class CreationModelVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "模型名称")
    private String model;

    @Schema(description = "定价标签")
    private String tagName;

    @Schema(description = "是否存在真实定价记录")
    private boolean hasPricing;

    @Schema(description = "已确认支持的中转端点")
    private List<String> supportedEndpointTypes;
}
