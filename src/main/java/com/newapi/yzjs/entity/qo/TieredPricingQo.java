package com.newapi.yzjs.entity.qo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "TieredPricingQo", description = "阶梯定价查询对象")
public class TieredPricingQo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "模型名称")
    private String modelName;

    @Schema(description = "模型品类")
    private String modelCategory;

    @Schema(description = "定价状态")
    private Integer pricingStatus;

    @Schema(description = "计费模式: progressive-分段累进, flat-全额阶梯")
    private String billingMode;

    @Schema(description = "定价模式")
    private String pricingMode;

    @Schema(description = "定价范围(查询过滤): -1官方参考定价, 0-全局阶梯, 1-渠道阶梯")
    private Integer pricingScope;

    @Schema(description = "关联渠道ID(查询过滤)")
    private Long channelId;

    @Schema(description = "模型ID(精确匹配)")
    private String modelId;

}
