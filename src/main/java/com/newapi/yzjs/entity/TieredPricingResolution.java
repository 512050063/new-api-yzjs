package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tiered_pricing_resolution")
@Schema(description = "分辨率档位")
public class TieredPricingResolution extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("pricing_id")
    @Schema(description = "主表ID")
    private Long pricingId;

    @TableField("resolution_type")
    @Schema(description = "类型: image_output/video_input/video_output")
    private String resolutionType;

    @TableField("tier_name")
    @Schema(description = "档位名称")
    private String tierName;

    @TableField("width")
    @Schema(description = "宽度像素")
    private Integer width;

    @TableField("height")
    @Schema(description = "高度像素")
    private Integer height;

    @TableField("price_multiplier")
    @Schema(description = "溢价系数")
    private BigDecimal priceMultiplier;

    @TableField("fixed_price")
    @Schema(description = "固定单价, 可选")
    private BigDecimal fixedPrice;

    @TableField("price_per_image")
    @Schema(description = "单张图片价格(元/张), image_output类型使用")
    private BigDecimal pricePerImage;

    @TableField("sort_order")
    @Schema(description = "排序")
    private Integer sortOrder;

}
