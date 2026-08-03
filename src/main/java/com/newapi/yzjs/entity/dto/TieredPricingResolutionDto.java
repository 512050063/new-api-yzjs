
package com.newapi.yzjs.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "TieredPricingResolutionDto", description = "分辨率档位数据传输对象")
public class TieredPricingResolutionDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "分辨率档位ID")
    private Long id;

    @Schema(description = "分辨率类型")
    private String resolutionType;

    @Schema(description = "档位名称")
    private String tierName;

    @Schema(description = "宽度")
    private Integer width;

    @Schema(description = "高度")
    private Integer height;

    @Schema(description = "价格倍率")
    private BigDecimal priceMultiplier;

    @Schema(description = "固定价格")
    private BigDecimal fixedPrice;

    @Schema(description = "单张图片价格(元/张)")
    private BigDecimal pricePerImage;

    @Schema(description = "排序号")
    private Integer sortOrder;

}
