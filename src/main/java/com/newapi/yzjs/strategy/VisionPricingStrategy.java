package com.newapi.yzjs.strategy;

import com.newapi.yzjs.entity.TieredPricingDuration;
import com.newapi.yzjs.entity.TieredPricingResolution;
import com.newapi.yzjs.entity.dto.BillingDetailItem;
import com.newapi.yzjs.entity.dto.PricingContext;
import com.newapi.yzjs.entity.dto.StrategyCostDetail;
import com.newapi.yzjs.entity.dto.TieredPricingFullDto;
import com.newapi.yzjs.enums.BillingModeEnum;
import com.newapi.yzjs.enums.ModelCategoryEnum;
import com.newapi.yzjs.util.TieredPricingCalculator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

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
        long inputImageCount = 0L;
        long outputImageCount = 0L;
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

            if (context.getInputImageCount() != null) {
                inputImageCount = context.getInputImageCount();
            }

            if (context.getOutputImageCount() != null) {
                outputImageCount = context.getOutputImageCount();
            }

            if (context.getImageWidth() != null) {
                width = context.getImageWidth();
            }

            if (context.getImageHeight() != null) {
                height = context.getImageHeight();
            }
        }

        BigDecimal resolutionMultiplier = BigDecimal.ONE;
        BigDecimal resolutionPricePerImage = null;
        List<TieredPricingResolution> imageResolutions = pricingConfig.getImageResolutions();
        if (imageResolutions != null && !imageResolutions.isEmpty()) {
            for (TieredPricingResolution resolution : imageResolutions) {
                Integer resWidth = resolution.getWidth();
                Integer resHeight = resolution.getHeight();
                if (resWidth != null && resHeight != null && resWidth == width && resHeight == height) {
                    BigDecimal multiplier = resolution.getPriceMultiplier();
                    resolutionMultiplier = multiplier != null ? multiplier : BigDecimal.ONE;
                    resolutionPricePerImage = resolution.getPricePerImage();
                    break;
                }
            }
        }

        BigDecimal imageInputCost = BigDecimal.ZERO;
        if (inputImageCount > 0 && pricingConfig.getImageInputTiers() != null && !pricingConfig.getImageInputTiers().isEmpty()) {
            if (isProgressive) {
                imageInputCost = TieredPricingCalculator.calcPerItemProgressive(inputImageCount, pricingConfig.getImageInputTiers());
            } else {
                imageInputCost = TieredPricingCalculator.calcPerItemFlat(inputImageCount, pricingConfig.getImageInputTiers());
            }
        }

        BigDecimal calcImageModelCostResult = TieredPricingCalculator.calcImageModelCost(
                inputTokens,
                outputTokens,
                outputImageCount,
                resolutionPricePerImage,
                pricingConfig.getInputTiers(),
                pricingConfig.getOutputTiers(),
                resolutionMultiplier,
                isProgressive
        );

        String modelName = "n/a";
        if (pricingConfig.getPricing() != null && pricingConfig.getPricing().getModelName() != null) {
            modelName = pricingConfig.getPricing().getModelName();
        }

        if (resolutionPricePerImage != null && outputImageCount > 0) {
            BigDecimal perImageCost = TieredPricingCalculator.calcImagePerImageCost(outputImageCount, resolutionPricePerImage);
            log.info(String.format("VisionImagePerImage|model=%s|count=%d|pricePerImage=%s|resolution=%dx%d|cost=%s",
                    modelName, outputImageCount, resolutionPricePerImage.toPlainString(), width, height, perImageCost.toPlainString()));
        }

        if (imageInputCost.compareTo(BigDecimal.ZERO) > 0) {
            log.info(String.format("VisionImageInputPerCount|count=%d|cost=%s", inputImageCount, imageInputCost.toPlainString()));
        }

        return imageInputCost.add(calcImageModelCostResult);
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

    @Override
    public StrategyCostDetail calculateCostDetail(TieredPricingFullDto pricingConfig, PricingContext context) {
        try {
            if (pricingConfig == null || pricingConfig.getPricing() == null) {
                log.warn("视觉模型计费参数异常：定价配置为空");
                return StrategyCostDetail.builder()
                        .totalCost(BigDecimal.ZERO)
                        .items(Collections.emptyList())
                        .build();
            }

            if (context == null || context.getModelCategory() == null) {
                log.warn("视觉模型计费参数异常：模型分类为空");
                return StrategyCostDetail.builder()
                        .totalCost(BigDecimal.ZERO)
                        .items(Collections.emptyList())
                        .build();
            }

            String billingModeStr = pricingConfig.getPricing().getBillingMode();
            BillingModeEnum billingMode = BillingModeEnum.getByCode(billingModeStr);
            boolean isProgressive = billingMode == BillingModeEnum.PROGRESSIVE;

            ModelCategoryEnum modelCategory = context.getModelCategory();
            List<BillingDetailItem> items;
            if (modelCategory == ModelCategoryEnum.VISION_IMAGE) {
                items = buildImageCostItems(pricingConfig, context, isProgressive);
            } else if (modelCategory == ModelCategoryEnum.VISION_VIDEO) {
                items = buildVideoCostItems(pricingConfig, context, isProgressive);
            } else {
                log.warn("视觉模型计费参数异常：不支持的模型分类 - {}", modelCategory);
                items = Collections.emptyList();
            }

            return StrategyCostDetail.builder()
                    // totalCost 复用原 calculateCost 返回值（按品类分支出 calcImageCost/calcVideoCost），保证严格一致
                    .totalCost(calculateCost(pricingConfig, context))
                    .items(items)
                    .build();
        } catch (Exception e) {
            log.error("视觉模型计分明细计算异常", e);
            return StrategyCostDetail.builder()
                    .totalCost(BigDecimal.ZERO)
                    .items(Collections.emptyList())
                    .build();
        }
    }

    /**
     * 图片分支逐行计费明细
     * <p>
     * 参数解析与 {@link #calcImageCost} 完全一致；分辨率命中循环额外记录命中的
     * TieredPricingResolution 的 id 与 tierName，供明细行展示来源。
     * </p>
     */
    private List<BillingDetailItem> buildImageCostItems(TieredPricingFullDto pricingConfig, PricingContext context, boolean isProgressive) {
        long inputTokens = 0L;
        long outputTokens = 0L;
        long inputImageCount = 0L;
        long outputImageCount = 0L;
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

            if (context.getInputImageCount() != null) {
                inputImageCount = context.getInputImageCount();
            }

            if (context.getOutputImageCount() != null) {
                outputImageCount = context.getOutputImageCount();
            }

            if (context.getImageWidth() != null) {
                width = context.getImageWidth();
            }

            if (context.getImageHeight() != null) {
                height = context.getImageHeight();
            }
        }

        BigDecimal resolutionMultiplier = BigDecimal.ONE;
        BigDecimal resolutionPricePerImage = null;
        Long resolutionId = null;
        String resolutionTierName = null;
        List<TieredPricingResolution> imageResolutions = pricingConfig.getImageResolutions();
        if (imageResolutions != null && !imageResolutions.isEmpty()) {
            for (TieredPricingResolution resolution : imageResolutions) {
                Integer resWidth = resolution.getWidth();
                Integer resHeight = resolution.getHeight();
                if (resWidth != null && resHeight != null && resWidth == width && resHeight == height) {
                    BigDecimal multiplier = resolution.getPriceMultiplier();
                    resolutionMultiplier = multiplier != null ? multiplier : BigDecimal.ONE;
                    resolutionPricePerImage = resolution.getPricePerImage();
                    resolutionId = resolution.getId();
                    resolutionTierName = resolution.getTierName();
                    break;
                }
            }
        }

        return TieredPricingCalculator.buildImageModelCostItems(
                inputTokens,
                outputTokens,
                inputImageCount,
                outputImageCount,
                resolutionPricePerImage,
                resolutionId,
                resolutionTierName,
                pricingConfig.getImageInputTiers(),
                pricingConfig.getInputTiers(),
                pricingConfig.getOutputTiers(),
                resolutionMultiplier,
                isProgressive
        );
    }

    /**
     * 视频分支逐行计费明细
     * <p>
     * 参数解析与 {@link #calcVideoCost} 完全一致；时长命中循环沿用
     * calcDurationProgressive/calcDurationFlat 的区间命中逻辑（左闭右开 [min, max)，max=-1 无上限），
     * 分辨率命中循环沿用 findResolutionMultiplier 的精确匹配逻辑，分别取命中条目的 id/minSeconds/maxSeconds
     * 与 id/tierName 供明细行展示来源。
     * </p>
     */
    private List<BillingDetailItem> buildVideoCostItems(TieredPricingFullDto pricingConfig, PricingContext context, boolean isProgressive) {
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

        // 时长溢价系数：与 calcVideoCost 完全一致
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

        // 命中时长条目：沿用 calcDurationProgressive/calcDurationFlat 的区间命中逻辑
        Long durationId = null;
        Integer durationMinSeconds = null;
        Integer durationMaxSeconds = null;
        List<TieredPricingDuration> videoDurations = pricingConfig.getVideoDurations();
        if (videoDurations != null && !videoDurations.isEmpty()) {
            for (TieredPricingDuration duration : videoDurations) {
                int minSeconds = duration.getMinSeconds() != null ? duration.getMinSeconds() : 0;
                int maxSeconds = duration.getMaxSeconds() != null ? duration.getMaxSeconds() : 0;
                if (videoSeconds >= minSeconds && (maxSeconds == -1 || videoSeconds < maxSeconds)) {
                    durationId = duration.getId();
                    durationMinSeconds = duration.getMinSeconds();
                    durationMaxSeconds = duration.getMaxSeconds();
                    break;
                }
            }
        }

        // 分辨率溢价系数：与 calcVideoCost 完全一致
        BigDecimal resolutionMultiplier = TieredPricingCalculator.findResolutionMultiplier(
                width,
                height,
                pricingConfig.getVideoResolutions()
        );

        // 命中分辨率条目：沿用 findResolutionMultiplier 的精确匹配逻辑
        Long resolutionId = null;
        String resolutionTierName = null;
        List<TieredPricingResolution> videoResolutions = pricingConfig.getVideoResolutions();
        if (videoResolutions != null && !videoResolutions.isEmpty()) {
            for (TieredPricingResolution resolution : videoResolutions) {
                Integer resWidth = resolution.getWidth();
                Integer resHeight = resolution.getHeight();
                if (resWidth != null && resHeight != null && resWidth == width && resHeight == height) {
                    resolutionId = resolution.getId();
                    resolutionTierName = resolution.getTierName();
                    break;
                }
            }
        }

        return TieredPricingCalculator.buildVideoModelCostItems(
                inputTokens,
                outputTokens,
                videoSeconds,
                pricingConfig.getInputTiers(),
                pricingConfig.getOutputTiers(),
                durationMultiplier,
                durationId,
                durationMinSeconds,
                durationMaxSeconds,
                resolutionMultiplier,
                resolutionId,
                resolutionTierName,
                isProgressive
        );
    }
}
