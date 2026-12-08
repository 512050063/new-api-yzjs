package com.newapi.yzjs.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Schema(name = "PriceSyncApplyDto", description = "价格同步确认DTO")
public class PriceSyncApplyDto implements Serializable {

    @Schema(description = "任务ID（预览时返回）")
    private Long taskId;

    @Schema(description = "模型→价格的映射（模型名 -> {modelRatio, completionRatio, ...}）")
    private Map<String, Map<String, Object>> selections;

    @Schema(description = "汇率（>0，最终价格 = 来源价格 × rate）")
    private Double rate;

    @Schema(description = "要应用的模型列表（为空则应用全部 selections）")
    private List<String> models;
}
