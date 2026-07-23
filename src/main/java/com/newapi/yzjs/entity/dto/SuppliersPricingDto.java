package com.newapi.yzjs.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "供应商模型定价DTO")
public class SuppliersPricingDto {

    @Schema(description = "模型名称")
    private String modelName;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "图标地址")
    private String icon;

    @Schema(description = "供应商名称")
    private String suppliersName;

    @Schema(description = "模型倍率(输入价格/单次价格)")
    private BigDecimal modelRatio;

    @Schema(description = "模型单价")
    private BigDecimal modelPrice;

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

    @Schema(description = "计费模式")
    private String billingMode;
}
