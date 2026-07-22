
package com.newapi.yzjs.entity.vo;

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
import java.math.BigDecimal;
import java.util.Date;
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

    @Schema(description = "厂商名称")
    private String vendorName;

    @Schema(description = "厂商图标")
    private String vendorIcon;

    @Schema(description = "厂商描述")
    private String vendorDescription;

    @Schema(description = "标签名称")
    private String tagName;

    @Schema(description = "供应商名称")
    private String suppliersName;

    @Schema(description = "分组")
    private String groups;

    @Schema(description = "配额类型")
    private Integer quotaType;

    @Schema(description = "模型倍率(输入价格/单次价格)")
    private BigDecimal modelRatio;

    @Schema(description = "模型单价")
    private BigDecimal modelPrice;

    @Schema(description = "所有者")
    private String ownerBy;

    @Schema(description = "完成倍率（输出价格/M）")
    private BigDecimal completionRatio;

    @Schema(description = "缓存倍率（输出价格/M）")
    private BigDecimal cacheRatio;

    @Schema(description = "创建缓存倍率(缓存构建价格/M)")
    private BigDecimal createCacheRatio;

    @Schema(description = "图片倍率（输入价格/M）")
    private BigDecimal imageRatio;

    @Schema(description = "音频倍率（输入价格/M）")
    private BigDecimal audioRatio;

    @Schema(description = "音频完成倍率（输出价格/M）")
    private BigDecimal audioCompletionRatio;

    @Schema(description = "收费模式(按量计费/按次计费)")
    private String billingMode;

    @Schema(description = "计费表达式")
    private String billingExpr;

    @Schema(description = "创建时间")
    private Date createdAt;

    @Schema(description = "更新时间")
    private Date updatedAt;

    @Schema(description = "启用的分组")
    private List<String> enableGroups;

    @Schema(description = "支持的端点类型")
    private List<String> supportedEndpointTypes;

    @Schema(description = "定价版本")
    private String pricingVersion;

}
