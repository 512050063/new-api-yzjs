
package com.newapi.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "PricingVo", description = "模型定价视图对象")
public class PricingVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "定价ID")
    private Long id;

    @Schema(description = "模型名称")
    @JsonProperty("model_name")
    private String modelName;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "标签")
    private String tags;

    @Schema(description = "厂商ID")
    @JsonProperty("vendor_id")
    private Integer vendorId;

    @Schema(description = "配额类型")
    @JsonProperty("quota_type")
    private Integer quotaType;

    @Schema(description = "模型比例")
    @JsonProperty("model_ratio")
    private Double modelRatio;

    @Schema(description = "模型价格")
    @JsonProperty("model_price")
    private Double modelPrice;

    @Schema(description = "所有者")
    @JsonProperty("owner_by")
    private String ownerBy;

    @Schema(description = "完成比例")
    @JsonProperty("completion_ratio")
    private Double completionRatio;

    @Schema(description = "缓存比例")
    @JsonProperty("cache_ratio")
    private Double cacheRatio;

    @Schema(description = "创建缓存比例")
    @JsonProperty("create_cache_ratio")
    private Double createCacheRatio;

    @Schema(description = "图片比例")
    @JsonProperty("image_ratio")
    private Double imageRatio;

    @Schema(description = "音频比例")
    @JsonProperty("audio_ratio")
    private Double audioRatio;

    @Schema(description = "音频完成比例")
    @JsonProperty("audio_completion_ratio")
    private Double audioCompletionRatio;

    @Schema(description = "计费模式")
    @JsonProperty("billing_mode")
    private String billingMode;

    @Schema(description = "计费表达式")
    @JsonProperty("billing_expr")
    private String billingExpr;

    @Schema(description = "创建时间")
    @JsonProperty("created_at")
    private Long createdAt;

    @Schema(description = "更新时间")
    @JsonProperty("updated_at")
    private Long updatedAt;

    @Schema(description = "启用的分组")
    @JsonProperty("enable_groups")
    private List<String> enableGroups;

    @Schema(description = "支持的端点类型")
    @JsonProperty("supported_endpoint_types")
    private List<String> supportedEndpointTypes;

    @Schema(description = "定价版本")
    @JsonProperty("pricing_version")
    private String pricingVersion;

}
