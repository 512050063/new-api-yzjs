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
@TableName("tiered_pricing_duration")
@Schema(description = "视频时长档位")
public class TieredPricingDuration extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("pricing_id")
    @Schema(description = "主表ID")
    private Long pricingId;

    @TableField("duration_type")
    @Schema(description = "类型: video_input/video_output")
    private String durationType;

    @TableField("min_seconds")
    @Schema(description = "最小时长秒")
    private Integer minSeconds;

    @TableField("max_seconds")
    @Schema(description = "最大时长秒, -1表示无上限")
    private Integer maxSeconds;

    @TableField("price_multiplier")
    @Schema(description = "溢价系数")
    private BigDecimal priceMultiplier;

    @TableField("sort_order")
    @Schema(description = "排序")
    private Integer sortOrder;

}
