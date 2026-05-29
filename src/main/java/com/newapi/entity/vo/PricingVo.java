package com.newapi.entity.vo;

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
    private String modelName;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "标签")
    private String tags;

    @Schema(description = "厂商ID")
    private Integer vendorId;

    @Schema(description = "配额类型")
    private Integer quotaType;

    @Schema(description = "模型比例")
    private Double modelRatio;

    @Schema(description = "模型价格")
    private Double modelPrice;

    @Schema(description = "所有者")
    private String ownerBy;

    @Schema(description = "完成比例")
    private Double completionRatio;

    @Schema(description = "缓存比例")
    private Double cacheRatio;

    @Schema(description = "创建缓存比例")
    private Double createCacheRatio;

    @Schema(description = "图片比例")
    private Double imageRatio;

    @Schema(description = "音频比例")
    private Double audioRatio;

    @Schema(description = "音频完成比例")
    private Double audioCompletionRatio;

    @Schema(description = "计费模式")
    private String billingMode;

    @Schema(description = "计费表达式")
    private String billingExpr;

    @Schema(description = "创建时间")
    private Long createdAt;

    @Schema(description = "更新时间")
    private Long updatedAt;

    @Schema(description = "启用的分组")
    private List<String> enableGroups;

    @Schema(description = "支持的端点类型")
    private List<String> supportedEndpointTypes;

    @Schema(description = "定价版本")
    private String pricingVersion;

}
