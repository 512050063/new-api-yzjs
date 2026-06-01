
package com.newapi.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Schema(name = "PricingResponse", description = "定价响应对象")
public class PricingResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "是否成功")
    private Boolean success;

    @Schema(description = "消息")
    private String message;

    @Schema(description = "定价数据")
    private List<PricingVo> data;

    @Schema(description = "供应商列表")
    private List<PricingVendorVo> vendors;

    @Schema(description = "分组比例")
    @JsonProperty("group_ratio")
    private Map<String, Double> groupRatio;

    @Schema(description = "可用分组")
    @JsonProperty("usable_group")
    private Map<String, UsableGroupVo> usableGroup;

    @Schema(description = "支持的端点")
    @JsonProperty("supported_endpoint")
    private Map<String, String> supportedEndpoint;

    @Schema(description = "自动分组")
    @JsonProperty("auto_groups")
    private List<String> autoGroups;

    @Schema(description = "定价版本")
    @JsonProperty("pricing_version")
    private String pricingVersion;
}
