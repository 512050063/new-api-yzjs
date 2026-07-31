package com.newapi.yzjs.strategy;

import com.newapi.yzjs.entity.dto.PricingContext;
import com.newapi.yzjs.entity.dto.TieredPricingFullDto;
import com.newapi.yzjs.enums.BillingModeEnum;
import com.newapi.yzjs.enums.ModelCategoryEnum;
import com.newapi.yzjs.util.TieredPricingCalculator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Slf4j
@Service("visionPricingStrategy")
public class VisionPricingStrategy implements PricingStrategy {

    @Override
    public BigDecimal calculateCost(TieredPricingFullDto pricingConfig, PricingContext context) {
        try {
            if (pricingConfig == null || pricingConfig.getPricing() == null) {
                log.warn("视觉模型计费参数异常：定价配置为空");
                return BigDecimal.ZERO;
            }

            if (context == null || context.getModelCategory() == null) {
                log.warn("视觉模型计费参数异常：模型分类为空");
                return BigDecimal.ZERO;
            }

            String billingModeStr = pricingConfig.getPricing().getBillingMode();
            BillingModeEnum billingMode = BillingModeEnum.getByCode(billingModeStr);
            boolean isProgressive = billingMode == BillingModeEnum.PROGRESSIVE;

            ModelCategoryEnum modelCategory = context.getModelCategory();

            if (modelCategory == ModelCategoryEnum.VISION_IMAGE) {
                return calcImageCost(pricingConfig, context, isProgressive);
            } else if (modelCategory == ModelCategoryEnum.VISION_VIDEO) {
                return calcVideoCost(pricingConfig, context, isProgressive);
            }

            log.warn("视觉模型计费参数异常：不支持的模型分类 - {}", modelCategory);
            return BigDecimal.ZERO;
        } catch (Exception e) {
            log.error("视觉模型计费计算异常", e);
            return BigDecimal.ZERO;
        }
    }

    private BigDecimal calcImageCost(TieredPricingFullDto pricingConfig, PricingContext context, boolean isProgressive) {
        long inputTokens = 0L;
        long outputTokens = 0L;
        int width = 0;
        int height = 0;

        if (context != null) {
            if (context.getInputTokens() != null) {
                inputTokens = context.getInputTokens();
            }

            if (context.isPreEstimate()) {
                if (context.getMaxOutputTokens() != null) {
                    outputTokens = context.getMaxOutputTokens();
                }
            } else {
                if (context.getOutputTokens() != null) {
                    outputTokens = context.getOutputTokens();
                }
            }

            if (context.getImageWidth() != null) {
                width = context.getImageWidth();
            }

            if (context.getImageHeight() != null) {
                height = context.getImageHeight();
            }
        }

        BigDecimal resolutionMultiplier = TieredPricingCalculator.findResolutionMultiplier(
                width,
                height,
                pricingConfig.getImageResolutions()
        );

        return TieredPricingCalculator.calcImageModelCost(
                inputTokens,
                outputTokens,
                pricingConfig.getInputTiers(),
                pricingConfig.getOutputTiers(),
                resolutionMultiplier,
                isProgressive
        );
    }

    private BigDecimal calcVideoCost(TieredPricingFullDto pricingConfig, PricingContext context, boolean isProgressive) {
        long inputTokens = 0L;
        long outputTokens = 0L;
        int videoSeconds = 0;
        int width = 0;
        int height = 0;

        if (context != null) {
            if (context.getInputTokens() != null) {
                inputTokens = context.getInputTokens();
            }

            if (context.isPreEstimate()) {
                if (context.getMaxOutputTokens() != null) {
                    outputTokens = context.getMaxOutputTokens();
                }
                if (context.getMaxOutputSeconds() != null) {
                    videoSeconds = context.getMaxOutputSeconds().intValue();
                }
            } else {
                if (context.getOutputTokens() != null) {
                    outputTokens = context.getOutputTokens();
                }
                if (context.getVideoSeconds() != null) {
                    videoSeconds = context.getVideoSeconds().intValue();
                }
            }

            if (context.getVideoWidth() != null) {
                width = context.getVideoWidth();
            }

            if (context.getVideoHeight() != null) {
                height = context.getVideoHeight();
            }
        }

        BigDecimal durationMultiplier;
        if (isProgressive) {
            durationMultiplier = TieredPricingCalculator.calcDurationProgressive(
                    videoSeconds,
                    pricingConfig.getVideoDurations()
            );
        } else {
            durationMultiplier = TieredPricingCalculator.calcDurationFlat(
                    videoSeconds,
                    pricingConfig.getVideoDurations()
            );
        }

        BigDecimal resolutionMultiplier = TieredPricingCalculator.findResolutionMultiplier(
                width,
                height,
                pricingConfig.getVideoResolutions()
        );

        return TieredPricingCalculator.calcVideoModelCost(
                inputTokens,
                outputTokens,
                videoSeconds,
                pricingConfig.getInputTiers(),
                pricingConfig.getOutputTiers(),
                durationMultiplier,
                resolutionMultiplier,
                isProgressive
        );
    }
}
