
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
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "TieredPricingVo", description = "阶梯定价视图对象")
public class TieredPricingVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "定价ID")
    private Long id;

    @Schema(description = "模型名称")
    private String modelName;

    @Schema(description = "模型ID")
    private String modelId;

    @Schema(description = "模型品类")
    private String modelCategory;

    @Schema(description = "模型版本")
    private String modelVersion;

    @Schema(description = "业务场景")
    private String businessScenario;

    @Schema(description = "供应商名称")
    private String supplierName;

    @Schema(description = "定价状态")
    private Integer pricingStatus;

    @Schema(description = "计费模式: progressive-分段累进, flat-全额阶梯")
    private String billingMode;

    @Schema(description = "定价模式")
    private String pricingMode;

    @Schema(description = "按次单价(元/次)")
    private BigDecimal perCallPrice;

    @Schema(description = "生效时间")
    private Date effectiveTime;

    @Schema(description = "失效时间")
    private Date expireTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "模型Logo图片URL(MinIO路径)")
    private String modelIcon;

    @Schema(description = "最大上下文长度Token数")
    private Long contextLength;

    @Schema(description = "输入模态逗号分隔text/image/audio/video/file")
    private String inputModalities;

    @Schema(description = "输出模态逗号分隔")
    private String outputModalities;

    @Schema(description = "能力标签逗号分隔")
    private String capabilities;

    @Schema(description = "单次批量上限张次")
    private Integer batchLimit;

    @Schema(description = "创建时间")
    private Date createdAt;

    @Schema(description = "更新时间")
    private Date updatedAt;

    @Schema(description = "阶梯列表")
    private List<TieredPricingTierVo> tiers;

    @Schema(description = "分辨率档位列表")
    private List<TieredPricingResolutionVo> resolutions;

    @Schema(description = "时长档位列表")
    private List<TieredPricingDurationVo> durations;

    @Schema(description = "费率规则列表")
    private List<TieredPricingRateRuleVo> rateRules;

    @Schema(description = "定价范围: -1官方参考定价, 0-全局阶梯(默认), 1-渠道阶梯")
    private Integer pricingScope;

    @Schema(description = "关联渠道ID")
    private Long channelId;

    @Schema(description = "关联的官方参考定价主表ID(pricing_scope=-1)")
    private Long officialRefId;

    @Schema(description = "转发策略: cost_first-成本优先, latency_first-延迟优先, smart-智能加权(默认)")
    private String forwardStrategy;

    @Schema(description = "关联渠道名称(LEFT JOIN channels表补)")
    private String channelName;

}
