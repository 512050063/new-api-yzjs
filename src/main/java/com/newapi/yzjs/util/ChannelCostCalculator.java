package com.newapi.yzjs.util;

import com.newapi.yzjs.entity.dto.PricingContext;
import com.newapi.yzjs.enums.ModelCategoryEnum;
import com.newapi.yzjs.service.ITieredBillingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Slf4j
@Component
public class ChannelCostCalculator {

    @Autowired
    private ITieredBillingService tieredBillingService;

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
