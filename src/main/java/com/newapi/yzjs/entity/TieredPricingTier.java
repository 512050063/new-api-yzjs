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
@TableName("tiered_pricing_tier")
@Schema(description = "阶梯区间明细")
public class TieredPricingTier extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("pricing_id")
    @Schema(description = "主表ID")
    private Long pricingId;

    @TableField("tier_type")
    @Schema(description = "阶梯类型")
    private String tierType;

    @TableField("min_tokens")
    @Schema(description = "区间下限Token数")
    private Long minTokens;

    @TableField("max_tokens")
    @Schema(description = "区间上限Token数, -1表示无上限")
    private Long maxTokens;

    @TableField("unit_price")
    @Schema(description = "单价 元/千Token")
    private BigDecimal unitPrice;

    @TableField("cache_write_price")
    @Schema(description = "缓存写入价格 元/千Token，null 表示未配置")
    private BigDecimal cacheWritePrice;

    @TableField("cache_read_price")
    @Schema(description = "缓存读取价格 元/千Token，null 表示未配置")
    private BigDecimal cacheReadPrice;

    @TableField("is_closed")
    @Schema(description = "是否闭区间: 0-左开右闭, 1-双闭")
    private Integer isClosed;

    @TableField("sort_order")
    @Schema(description = "排序")
    private Integer sortOrder;

}
