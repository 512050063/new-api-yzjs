package com.newapi.yzjs.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Schema(name = "PriceSourceDto", description = "价格来源DTO")
public class PriceSourceDto implements Serializable {

    @Schema(description = "ID（编辑时必填）")
    private Long id;

    @Schema(description = "来源名称")
    private String name;

    @Schema(description = "类型：preset/channel/custom")
    private String type;

    @Schema(description = "API基础地址")
    private String baseUrl;

    @Schema(description = "端点类型：pricing/ratio_config/openrouter/custom")
    private String endpointType;

    @Schema(description = "是否启用")
    private Integer enabled;

    @Schema(description = "关联渠道ID")
    private Long channelId;

    @Schema(description = "扩展配置JSON")
    private String extraConfig;
}
