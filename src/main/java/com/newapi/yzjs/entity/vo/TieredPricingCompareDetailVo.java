
package com.newapi.yzjs.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "对比明细：一个 model_id × 一个渠道")
public class TieredPricingCompareDetailVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "渠道ID")
    private Long channelId;

    @Schema(description = "渠道名称")
    private String channelName;

    @Schema(description = "模型ID")
    private String modelId;

    @Schema(description = "模型名称")
    private String modelName;

    @Schema(description = "对比状态")
    private String diffStatus;

    @Schema(description = "差异总评标题")
    private String diffSummary;

    @Schema(description = "主表字段对比三栏：[{field, fieldLabel, globalVal, channelVal, diffFlag('=','≠','LEFT','RIGHT')}]")
    private List<MainFieldDiff> mainFields;

    @Schema(description = "输入/输出 Tier 对比三栏，按 tier_type 分组")
    private List<TierGroupDiff> tierGroups;

    @Schema(description = "分辨率档位对比三栏")
    private List<ResolutionDiff> resolutions;

    @Schema(description = "视频时长档位对比三栏")
    private List<DurationDiff> durations;

    @Schema(description = "费率规则对比三栏")
    private List<RateRuleDiff> rateRules;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MainFieldDiff implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
        private String field;
        private String fieldLabel;
        private String globalVal;
        private String channelVal;
        private String diffFlag;
        private String priceDeltaPct;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TierGroupDiff implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
        private String tierType;
        private String tierTypeLabel;
        private List<TierDiff> rows;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TierDiff implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
        private String tierKey;
        private Long minTokens;
        private Long maxTokens;
        private String globalUnitPrice;
        private String channelUnitPrice;
        private String diffFlag;
        private String deltaPct;
        private String globalIsClosed;
        private String channelIsClosed;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResolutionDiff implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
        private String resKey;
        private String tierName;
        private Integer width;
        private Integer height;
        private String globalPrice;
        private String channelPrice;
        private String diffFlag;
        private String deltaPct;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DurationDiff implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
        private String durKey;
        private Long minSeconds;
        private Long maxSeconds;
        private String globalMultiplier;
        private String channelMultiplier;
        private String diffFlag;
        private String deltaPct;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RateRuleDiff implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
        private String ruleKey;
        private String ruleType;
        private String ruleTypeLabel;
        private String ruleName;
        private String spec;
        private String globalMultiplier;
        private String channelMultiplier;
        private Integer globalPriority;
        private Integer channelPriority;
        private String globalStatus;
        private String channelStatus;
        private String diffFlag;
        private String deltaPct;
    }
}
