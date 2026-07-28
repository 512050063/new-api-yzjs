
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
@Schema(name = "TieredPricingDurationDto", description = "时长档位数据传输对象")
public class TieredPricingDurationDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "时长档位ID")
    private Long id;

    @Schema(description = "时长类型")
    private String durationType;

    @Schema(description = "最小秒数")
    private Long minSeconds;

    @Schema(description = "最大秒数")
    private Long maxSeconds;

    @Schema(description = "价格倍率")
    private BigDecimal priceMultiplier;

    @Schema(description = "排序号")
    private Integer sortOrder;

}
