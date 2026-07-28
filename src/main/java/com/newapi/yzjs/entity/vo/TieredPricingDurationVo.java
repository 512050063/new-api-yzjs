
package com.newapi.yzjs.entity.vo;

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

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "TieredPricingDurationVo", description = "时长档位视图对象")
public class TieredPricingDurationVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "时长档位ID")
    private Long id;

    @Schema(description = "定价ID")
    private Long pricingId;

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

    @Schema(description = "创建时间")
    private Date createdAt;

    @Schema(description = "更新时间")
    private Date updatedAt;

}
