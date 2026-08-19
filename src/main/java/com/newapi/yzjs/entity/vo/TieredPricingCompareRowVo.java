
package com.newapi.yzjs.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "对比行：渠道×model_id 的组合")
public class TieredPricingCompareRowVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "渠道ID")
    private Long channelId;

    @Schema(description = "渠道名称")
    private String channelName;

    @Schema(description = "对比行唯一ID（前端rowKey用）：渠道ID_模型ID组合")
    private String rowKey;

    @Schema(description = "模型ID")
    private String modelId;

    @Schema(description = "模型名称")
    private String modelName;

    @Schema(description = "模型品类")
    private String modelCategory;

    @Schema(description = "供应商名")
    private String supplierName;

    @Schema(description = "模型版本")
    private String modelVersion;

    @Schema(description = "全局定价ID，null=全局没有")
    private Long globalPricingId;

    @Schema(description = "全局定价模式")
    private String globalPricingMode;

    @Schema(description = "全局按次单价")
    private BigDecimal globalPerCallPrice;

    @Schema(description = "全局计费模式 progressive/flat")
    private String globalBillingMode;

    @Schema(description = "全局状态 enabled/disabled")
    private String globalStatus;

    @Schema(description = "全局阶梯(tier)档位数")
    private Integer globalTierCount;

    @Schema(description = "全局分辨率档位数")
    private Integer globalResolutionCount;

    @Schema(description = "全局视频时长档位数")
    private Integer globalDurationCount;

    @Schema(description = "全局费率规则条数")
    private Integer globalRateRuleCount;

    @Schema(description = "渠道定价ID，null=渠道缺失")
    private Long channelPricingId;

    @Schema(description = "渠道定价模式")
    private String channelPricingMode;

    @Schema(description = "渠道按次单价")
    private BigDecimal channelPerCallPrice;

    @Schema(description = "渠道计费模式")
    private String channelBillingMode;

    @Schema(description = "渠道状态")
    private String channelStatus;

    @Schema(description = "渠道阶梯档位数")
    private Integer channelTierCount;

    @Schema(description = "渠道分辨率档位数")
    private Integer channelResolutionCount;

    @Schema(description = "渠道视频时长档位数")
    private Integer channelDurationCount;

    @Schema(description = "渠道费率规则条数")
    private Integer channelRateRuleCount;

    @Schema(description = "按次单价差价(渠道-全局)")
    private BigDecimal priceDiff;

    @Schema(description = "按次单价差价百分比：0.13=+13%")
    private BigDecimal priceDiffPct;

    @Schema(description = "对比状态枚举：IDENTICAL(完全一致)/PARTIAL_DIFF(部分差异)/CHANNEL_MISSING(渠道缺失)/CHANNEL_PRIVATE(渠道私有)/GLOBAL_MISSING(全局缺失)")
    private String diffStatus;

    @Schema(description = "差异摘要：『tier有2档+13%，分辨率有1档+25%，主表remark不同』30字以内，前端直接显示")
    private String diffSummary;

    @Schema(description = "差异标签数组，前端打Tag用：主表不同/tier不同/res不同/dur不同/新增tier/少tier")
    private List<String> diffTags;
}
