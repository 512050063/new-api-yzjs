package com.newapi.yzjs.util;

import com.newapi.yzjs.entity.dto.PricingContext;
import com.newapi.yzjs.enums.ModelCategoryEnum;
import com.newapi.yzjs.service.ITieredBillingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class ChannelCostCalculator {

    @Autowired
    private ITieredBillingService tieredBillingService;

    /** 多点采样场景权重：轻量25%、中等50%、重度25% */
    private static final BigDecimal LIGHT_WEIGHT = new BigDecimal("0.25");
    private static final BigDecimal MEDIUM_WEIGHT = new BigDecimal("0.50");
    private static final BigDecimal HEAVY_WEIGHT = new BigDecimal("0.25");

    /**
     * 计算指定渠道+模型的标准参考请求成本（文本模型：输入1k+输出1k tokens）
     * @return 成本（元），异常或未配置返回null
     */
    public BigDecimal calculateStandardCost(Long channelId, String modelId, ModelCategoryEnum category) {
        try {
            PricingContext context = buildStandardContext(category);
            if (context == null) {
                return null;
            }
            return tieredBillingService.calculateCost(modelId, channelId, context);
        } catch (Exception e) {
            log.warn("计算渠道[{}]模型[{}]标准成本失败: {}", channelId, modelId, e.getMessage());
            return null;
        }
    }

    private PricingContext buildStandardContext(ModelCategoryEnum category) {
        if (category == null) {
            category = ModelCategoryEnum.TEXT;
        }

        PricingContext.PricingContextBuilder builder = PricingContext.builder()
                .modelCategory(category)
                .isPreEstimate(true);

        switch (category) {
            case TEXT:
                builder.inputTokens(1000L)
                        .outputTokens(1000);
                break;
            case EMBEDDING:
                builder.inputTokens(1000L);
                break;
            case VOICE:
                builder.outputSeconds(60L);
                break;
            case VISION_IMAGE:
                builder.inputImageCount(1L)
                        .imageWidth(1024)
                        .imageHeight(1024);
                break;
            case VISION_VIDEO:
                builder.videoSeconds(5L)
                        .videoWidth(1280)
                        .videoHeight(720);
                break;
            default:
                builder.inputTokens(1000L)
                        .outputTokens(1000);
        }

        return builder.build();
    }

    /**
     * 多点采样加权成本计算：模拟轻/中/重三种典型用量场景，加权平均后得到综合成本。
     * <p>
     * 解决不同计费模式（按次/单一/阶梯）在单一参考量下无法客观对比的问题：
     * - 按次计费在各场景下成本恒定，天然适合低频调用
     * - 阶梯计价在重度场景下体现单价优势
     * - 单一计价成本线性增长
     * 加权后的综合分能反映渠道在典型混合用量下的真实成本水平。
     * </p>
     *
     * @return 加权平均成本（元），异常或未配置返回null
     */
    public BigDecimal calculateWeightedCost(Long channelId, String modelId, ModelCategoryEnum category) {
        try {
            if (category == null) {
                category = ModelCategoryEnum.TEXT;
            }
            List<PricingContext> contexts = buildSamplingContexts(category);
            BigDecimal[] weights = {LIGHT_WEIGHT, MEDIUM_WEIGHT, HEAVY_WEIGHT};

            BigDecimal totalWeightedCost = BigDecimal.ZERO;
            BigDecimal totalValidWeight = BigDecimal.ZERO;

            for (int i = 0; i < contexts.size(); i++) {
                BigDecimal cost = tieredBillingService.calculateCost(modelId, channelId, contexts.get(i));
                if (cost != null) {
                    totalWeightedCost = totalWeightedCost.add(weights[i].multiply(cost));
                    totalValidWeight = totalValidWeight.add(weights[i]);
                }
            }

            if (totalValidWeight.compareTo(BigDecimal.ZERO) == 0) {
                return null;
            }

            return totalWeightedCost.divide(totalValidWeight, 6, RoundingMode.HALF_UP);
        } catch (Exception e) {
            log.warn("计算渠道[{}]模型[{}]加权成本失败: {}", channelId, modelId, e.getMessage());
            return null;
        }
    }

    /**
     * 构建多场景采样上下文（轻量/中等/重度），覆盖不同用量级别。
     */
    private List<PricingContext> buildSamplingContexts(ModelCategoryEnum category) {
        List<PricingContext> contexts = new ArrayList<>();

        switch (category) {
            case TEXT:
                contexts.add(PricingContext.builder().modelCategory(category).isPreEstimate(true)
                        .inputTokens(200L).outputTokens(200).build());
                contexts.add(PricingContext.builder().modelCategory(category).isPreEstimate(true)
                        .inputTokens(1000L).outputTokens(1000).build());
                contexts.add(PricingContext.builder().modelCategory(category).isPreEstimate(true)
                        .inputTokens(8000L).outputTokens(4000).build());
                break;
            case EMBEDDING:
                contexts.add(PricingContext.builder().modelCategory(category).isPreEstimate(true)
                        .inputTokens(200L).build());
                contexts.add(PricingContext.builder().modelCategory(category).isPreEstimate(true)
                        .inputTokens(1000L).build());
                contexts.add(PricingContext.builder().modelCategory(category).isPreEstimate(true)
                        .inputTokens(8000L).build());
                break;
            case VOICE:
                contexts.add(PricingContext.builder().modelCategory(category).isPreEstimate(true)
                        .outputSeconds(10L).build());
                contexts.add(PricingContext.builder().modelCategory(category).isPreEstimate(true)
                        .outputSeconds(60L).build());
                contexts.add(PricingContext.builder().modelCategory(category).isPreEstimate(true)
                        .outputSeconds(300L).build());
                break;
            case VISION_IMAGE:
                contexts.add(PricingContext.builder().modelCategory(category).isPreEstimate(true)
                        .inputImageCount(1L).imageWidth(512).imageHeight(512).build());
                contexts.add(PricingContext.builder().modelCategory(category).isPreEstimate(true)
                        .inputImageCount(1L).imageWidth(1024).imageHeight(1024).build());
                contexts.add(PricingContext.builder().modelCategory(category).isPreEstimate(true)
                        .inputImageCount(1L).imageWidth(1024).imageHeight(1024).resolution("hd").build());
                break;
            case VISION_VIDEO:
                contexts.add(PricingContext.builder().modelCategory(category).isPreEstimate(true)
                        .videoSeconds(3L).videoWidth(1280).videoHeight(720).build());
                contexts.add(PricingContext.builder().modelCategory(category).isPreEstimate(true)
                        .videoSeconds(5L).videoWidth(1280).videoHeight(720).build());
                contexts.add(PricingContext.builder().modelCategory(category).isPreEstimate(true)
                        .videoSeconds(10L).videoWidth(1920).videoHeight(1080).build());
                break;
            default:
                contexts.add(PricingContext.builder().modelCategory(category).isPreEstimate(true)
                        .inputTokens(200L).outputTokens(200).build());
                contexts.add(PricingContext.builder().modelCategory(category).isPreEstimate(true)
                        .inputTokens(1000L).outputTokens(1000).build());
                contexts.add(PricingContext.builder().modelCategory(category).isPreEstimate(true)
                        .inputTokens(8000L).outputTokens(4000).build());
        }

        return contexts;
    }

    /**
     * 将成本列表归一化为0~1分值（成本越低分值越高）
     * @param costs 成本列表
     * @return 归一化后的分值列表，顺序与输入一致
     */
    public static BigDecimal[] normalizeCosts(List<BigDecimal> costs) {
        if (costs == null || costs.isEmpty()) {
            return new BigDecimal[0];
        }

        BigDecimal max = costs.stream()
                .filter(c -> c != null)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ONE);

        BigDecimal min = costs.stream()
                .filter(c -> c != null)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        BigDecimal range = max.subtract(min);
        BigDecimal[] result = new BigDecimal[costs.size()];

        for (int i = 0; i < costs.size(); i++) {
            BigDecimal cost = costs.get(i);
            if (cost == null) {
                result[i] = new BigDecimal("0.5");
                continue;
            }
            if (range.compareTo(BigDecimal.ZERO) == 0) {
                result[i] = new BigDecimal("0.5");
            } else {
                // (max - cost) / range -> 成本越低分值越高
                result[i] = max.subtract(cost).divide(range, 4, RoundingMode.HALF_UP);
            }
        }

        return result;
    }
}
