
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
@Schema(name = "TieredPricingTierVo", description = "阶梯明细视图对象")
public class TieredPricingTierVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "阶梯ID")
    private Long id;

    @Schema(description = "定价ID")
    private Long pricingId;

    @Schema(description = "阶梯类型")
    private String tierType;

    @Schema(description = "最小token数")
    private Long minTokens;

    @Schema(description = "最大token数")
    private Long maxTokens;

    @Schema(description = "单价")
    private BigDecimal unitPrice;

    @Schema(description = "缓存写入价格")
    private BigDecimal cacheWritePrice;

    @Schema(description = "缓存读取价格")
    private BigDecimal cacheReadPrice;

    @Schema(description = "是否封顶")
    private Boolean isClosed;

    @Schema(description = "排序号")
    private Integer sortOrder;

    @Schema(description = "创建时间")
    private Date createdAt;

    @Schema(description = "更新时间")
    private Date updatedAt;

}
