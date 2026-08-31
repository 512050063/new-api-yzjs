package com.newapi.yzjs.strategy;

import com.newapi.yzjs.entity.TieredPricing;
import com.newapi.yzjs.entity.TieredPricingDuration;
import com.newapi.yzjs.entity.TieredPricingResolution;
import com.newapi.yzjs.entity.TieredPricingTier;
import com.newapi.yzjs.entity.dto.PricingContext;
import com.newapi.yzjs.entity.dto.StrategyCostDetail;
import com.newapi.yzjs.entity.dto.TieredPricingFullDto;
import com.newapi.yzjs.enums.BillingModeEnum;
import com.newapi.yzjs.enums.ModelCategoryEnum;
import com.newapi.yzjs.util.ChannelCostCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PricingStrategyTest {

    private TextPricingStrategy textPricingStrategy;
    private EmbeddingPricingStrategy embeddingPricingStrategy;
    private VoicePricingStrategy voicePricingStrategy;
    private VisionPricingStrategy visionPricingStrategy;
    private PricingStrategyFactory pricingStrategyFactory;
    private  ChannelCostCalculator channelCostCalculator;

    @BeforeEach
    void setUp() {
        textPricingStrategy = new TextPricingStrategy();
        embeddingPricingStrategy = new EmbeddingPricingStrategy();
        voicePricingStrategy = new VoicePricingStrategy();
        visionPricingStrategy = new VisionPricingStrategy();
        channelCostCalculator = new ChannelCostCalculator();

        pricingStrategyFactory = new PricingStrategyFactory();
        Map<String, PricingStrategy> strategyMap = new HashMap<>();
        strategyMap.put("textPricingStrategy", textPricingStrategy);
        strategyMap.put("embeddingPricingStrategy", embeddingPricingStrategy);
        strategyMap.put("voicePricingStrategy", voicePricingStrategy);
        strategyMap.put("visionPricingStrategy", visionPricingStrategy);
        try {
            java.lang.reflect.Field field = PricingStrategyFactory.class.getDeclaredField("strategyMap");
            field.setAccessible(true);
            field.set(pricingStrategyFactory, strategyMap);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ==================== 测试辅助方法 ====================

    private TieredPricingFullDto buildTextPricingConfig() {
        TieredPricing pricing = new TieredPricing();
        pricing.setBillingMode(BillingModeEnum.PROGRESSIVE.getCode());

        TieredPricingTier inputTier1 = new TieredPricingTier();
        inputTier1.setMinTokens(0L);
        inputTier1.setMaxTokens(1000L);
        inputTier1.setUnitPrice(new BigDecimal("0.5"));

        TieredPricingTier inputTier2 = new TieredPricingTier();
        inputTier2.setMinTokens(1000L);
        inputTier2.setMaxTokens(10000L);
        inputTier2.setUnitPrice(new BigDecimal("0.4"));

        TieredPricingTier inputTier3 = new TieredPricingTier();
        inputTier3.setMinTokens(10000L);
        inputTier3.setMaxTokens(-1L);
        inputTier3.setUnitPrice(new BigDecimal("0.3"));

        List<TieredPricingTier> inputTiers = Arrays.asList(inputTier1, inputTier2, inputTier3);

        TieredPricingTier outputTier = new TieredPricingTier();
        outputTier.setMinTokens(0L);
        outputTier.setMaxTokens(-1L);
        outputTier.setUnitPrice(new BigDecimal("0.6"));

        List<TieredPricingTier> outputTiers = Collections.singletonList(outputTier);

        TieredPricingFullDto dto = new TieredPricingFullDto();
        dto.setPricing(pricing);
        dto.setInputTiers(inputTiers);
        dto.setOutputTiers(outputTiers);
        return dto;
    }

    private TieredPricingFullDto buildEmbeddingPricingConfig() {
        TieredPricing pricing = new TieredPricing();
        pricing.setBillingMode(BillingModeEnum.FLAT.getCode());

        TieredPricingTier inputTier1 = new TieredPricingTier();
        inputTier1.setMinTokens(0L);
        inputTier1.setMaxTokens(10000L);
        inputTier1.setUnitPrice(new BigDecimal("0.1"));

        TieredPricingTier inputTier2 = new TieredPricingTier();
        inputTier2.setMinTokens(10000L);
        inputTier2.setMaxTokens(-1L);
        inputTier2.setUnitPrice(new BigDecimal("0.08"));

        List<TieredPricingTier> inputTiers = Arrays.asList(inputTier1, inputTier2);

        TieredPricingFullDto dto = new TieredPricingFullDto();
        dto.setPricing(pricing);
        dto.setInputTiers(inputTiers);
        return dto;
    }

    private TieredPricingFullDto buildVoicePricingConfig() {
        TieredPricing pricing = new TieredPricing();
        pricing.setBillingMode(BillingModeEnum.PROGRESSIVE.getCode());

        TieredPricingTier inputTier = new TieredPricingTier();
        inputTier.setMinTokens(0L);
        inputTier.setMaxTokens(-1L);
        inputTier.setUnitPrice(new BigDecimal("0.01"));

        List<TieredPricingTier> inputTiers = Collections.singletonList(inputTier);

        TieredPricingTier outputTier1 = new TieredPricingTier();
        outputTier1.setMinTokens(0L);
        outputTier1.setMaxTokens(10L);
        outputTier1.setUnitPrice(new BigDecimal("0.5"));

        TieredPricingTier outputTier2 = new TieredPricingTier();
        outputTier2.setMinTokens(10L);
        outputTier2.setMaxTokens(60L);
        outputTier2.setUnitPrice(new BigDecimal("0.4"));

        TieredPricingTier outputTier3 = new TieredPricingTier();
        outputTier3.setMinTokens(60L);
        outputTier3.setMaxTokens(-1L);
        outputTier3.setUnitPrice(new BigDecimal("0.3"));

        List<TieredPricingTier> outputTiers = Arrays.asList(outputTier1, outputTier2, outputTier3);

        TieredPricingFullDto dto = new TieredPricingFullDto();
        dto.setPricing(pricing);
        dto.setInputTiers(inputTiers);
        dto.setOutputTiers(outputTiers);
        return dto;
    }

    private TieredPricingFullDto buildVisionImageConfig() {
        TieredPricing pricing = new TieredPricing();
        pricing.setBillingMode(BillingModeEnum.FLAT.getCode());

        TieredPricingTier inputTier = new TieredPricingTier();
        inputTier.setMinTokens(0L);
        inputTier.setMaxTokens(-1L);
        inputTier.setUnitPrice(new BigDecimal("0.001"));

        List<TieredPricingTier> inputTiers = Collections.singletonList(inputTier);

        TieredPricingTier outputTier = new TieredPricingTier();
        outputTier.setMinTokens(0L);
        outputTier.setMaxTokens(-1L);
        outputTier.setUnitPrice(new BigDecimal("0.02"));

        List<TieredPricingTier> outputTiers = Collections.singletonList(outputTier);

        TieredPricingResolution r1 = new TieredPricingResolution();
        r1.setWidth(512);
        r1.setHeight(512);
        r1.setPriceMultiplier(new BigDecimal("0.5"));

        TieredPricingResolution r2 = new TieredPricingResolution();
        r2.setWidth(1024);
        r2.setHeight(1024);
        r2.setPriceMultiplier(new BigDecimal("1.0"));

        TieredPricingResolution r3 = new TieredPricingResolution();
        r3.setWidth(2048);
        r3.setHeight(2048);
        r3.setPriceMultiplier(new BigDecimal("2.0"));

        List<TieredPricingResolution> imageResolutions = Arrays.asList(r1, r2, r3);

        TieredPricingFullDto dto = new TieredPricingFullDto();
        dto.setPricing(pricing);
        dto.setInputTiers(inputTiers);
        dto.setOutputTiers(outputTiers);
        dto.setImageResolutions(imageResolutions);
        return dto;
    }

    private TieredPricingFullDto buildVisionImageConfigWithPerImage() {
        TieredPricingFullDto fullDto = buildVisionImageConfig();
        List<TieredPricingResolution> resolutions = fullDto.getImageResolutions();
        if (resolutions != null) {
            for (TieredPricingResolution r : resolutions) {
                if (r.getWidth() != null && r.getWidth() == 1024
                        && r.getHeight() != null && r.getHeight() == 1024) {
                    r.setPricePerImage(new BigDecimal("0.08"));
                    break;
                }
            }
        }
        return fullDto;
    }

    private TieredPricingFullDto buildVisionImageConfigWithImageInputTiers() {
        TieredPricingFullDto fullDto = buildVisionImageConfig();
        fullDto.getPricing().setBillingMode(BillingModeEnum.PROGRESSIVE.getCode());

        TieredPricingTier iit1 = new TieredPricingTier();
        iit1.setTierType("image_input");
        iit1.setMinTokens(0L);
        iit1.setMaxTokens(2L);
        iit1.setUnitPrice(new BigDecimal("1"));

        TieredPricingTier iit2 = new TieredPricingTier();
        iit2.setTierType("image_input");
        iit2.setMinTokens(2L);
        iit2.setMaxTokens(-1L);
        iit2.setUnitPrice(new BigDecimal("0.8"));

        List<TieredPricingTier> imageInputTiers = Arrays.asList(iit1, iit2);
        fullDto.setImageInputTiers(imageInputTiers);
        return fullDto;
    }

    private TieredPricingFullDto buildVisionVideoConfig() {
        TieredPricing pricing = new TieredPricing();
        pricing.setBillingMode(BillingModeEnum.PROGRESSIVE.getCode());

        TieredPricingTier inputTier = new TieredPricingTier();
        inputTier.setMinTokens(0L);
        inputTier.setMaxTokens(-1L);
        inputTier.setUnitPrice(new BigDecimal("0.001"));

        List<TieredPricingTier> inputTiers = Collections.singletonList(inputTier);

        TieredPricingTier outputTier = new TieredPricingTier();
        outputTier.setMinTokens(0L);
        outputTier.setMaxTokens(-1L);
        outputTier.setUnitPrice(new BigDecimal("0.5"));

        List<TieredPricingTier> outputTiers = Collections.singletonList(outputTier);

        TieredPricingResolution r1 = new TieredPricingResolution();
        r1.setWidth(854);
        r1.setHeight(480);
        r1.setPriceMultiplier(new BigDecimal("0.5"));
        r1.setTierName("480p");

        TieredPricingResolution r2 = new TieredPricingResolution();
        r2.setWidth(1280);
        r2.setHeight(720);
        r2.setPriceMultiplier(new BigDecimal("1.0"));
        r2.setTierName("720p");

        TieredPricingResolution r3 = new TieredPricingResolution();
        r3.setWidth(1920);
        r3.setHeight(1080);
        r3.setPriceMultiplier(new BigDecimal("2.0"));
        r3.setTierName("1080p");

        List<TieredPricingResolution> videoResolutions = Arrays.asList(r1, r2, r3);

        TieredPricingDuration d1 = new TieredPricingDuration();
        d1.setMinSeconds(0);
        d1.setMaxSeconds(10);
        d1.setPriceMultiplier(new BigDecimal("1.5"));

        TieredPricingDuration d2 = new TieredPricingDuration();
        d2.setMinSeconds(10);
        d2.setMaxSeconds(60);
        d2.setPriceMultiplier(new BigDecimal("1.2"));

        TieredPricingDuration d3 = new TieredPricingDuration();
        d3.setMinSeconds(60);
        d3.setMaxSeconds(-1);
        d3.setPriceMultiplier(new BigDecimal("1.0"));

        List<TieredPricingDuration> videoDurations = Arrays.asList(d1, d2, d3);

        TieredPricingFullDto dto = new TieredPricingFullDto();
        dto.setPricing(pricing);
        dto.setInputTiers(inputTiers);
        dto.setOutputTiers(outputTiers);
        dto.setVideoResolutions(videoResolutions);
        dto.setVideoDurations(videoDurations);
        return dto;
    }

    // ==================== 文本模型策略测试 ====================

    @Test
    void testTextModelProgressive() {
        TieredPricingFullDto config = buildTextPricingConfig();
        PricingContext context = PricingContext.builder()
                .inputTokens(5000L)
                .outputTokens(2000)
                .build();

        BigDecimal result = textPricingStrategy.calculateCost(config, context);

        BigDecimal inputCost = new BigDecimal("1000")
                .multiply(new BigDecimal("0.5"))
                .divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP)
                .add(new BigDecimal("4000")
                        .multiply(new BigDecimal("0.4"))
                        .divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP));
        BigDecimal outputCost = new BigDecimal("2000")
                .multiply(new BigDecimal("0.6"))
                .divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP);
        BigDecimal expected = inputCost.add(outputCost);

        assertThat(result).isEqualByComparingTo(expected);
    }

    @Test
    void testTextModelPreEstimate() {
        TieredPricingFullDto config = buildTextPricingConfig();
        PricingContext context = new PricingContext();
        context.setInputTokens(5000L);
        context.setMaxOutputTokens(3000L);
        context.setPreEstimate(true);

        BigDecimal result = textPricingStrategy.calculateCost(config, context);

        BigDecimal inputCost = new BigDecimal("1000")
                .multiply(new BigDecimal("0.5"))
                .divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP)
                .add(new BigDecimal("4000")
                        .multiply(new BigDecimal("0.4"))
                        .divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP));
        BigDecimal outputCost = new BigDecimal("3000")
                .multiply(new BigDecimal("0.6"))
                .divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP);
        BigDecimal expected = inputCost.add(outputCost);

        assertThat(result).isEqualByComparingTo(expected);
    }

    // ==================== 向量模型策略测试 ====================

    @Test
    void testEmbeddingModelFlat() {
        TieredPricingFullDto config = buildEmbeddingPricingConfig();
        PricingContext context = PricingContext.builder()
                .inputTokens(5000L)
                .build();

        BigDecimal result = embeddingPricingStrategy.calculateCost(config, context);

        BigDecimal expected = new BigDecimal("5000")
                .multiply(new BigDecimal("0.1"))
                .divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP);

        assertThat(result).isEqualByComparingTo(expected);
    }

    @Test
    void testEmbeddingModelZero() {
        TieredPricingFullDto config = buildEmbeddingPricingConfig();
        PricingContext context = PricingContext.builder()
                .inputTokens(0L)
                .build();

        BigDecimal result = embeddingPricingStrategy.calculateCost(config, context);

        assertThat(result).isEqualByComparingTo(BigDecimal.ZERO);
    }

    // ==================== 语音模型策略测试 ====================

    @Test
    void testVoiceModelProgressive() {
        TieredPricingFullDto config = buildVoicePricingConfig();
        PricingContext context = PricingContext.builder()
                .inputTokens(100L)
                .outputSeconds(30L)
                .build();

        BigDecimal result = voicePricingStrategy.calculateCost(config, context);

        BigDecimal inputCost = new BigDecimal("100")
                .multiply(new BigDecimal("0.01"))
                .divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP);
        BigDecimal outputCost = new BigDecimal("10")
                .multiply(new BigDecimal("0.5"))
                .add(new BigDecimal("20").multiply(new BigDecimal("0.4")));
        BigDecimal expected = inputCost.add(outputCost);

        assertThat(result).isEqualByComparingTo(expected);
    }

    @Test
    void testVoiceModelPreEstimate() {
        TieredPricingFullDto config = buildVoicePricingConfig();
        PricingContext context = new PricingContext();
        context.setInputTokens(100L);
        context.setMaxOutputSeconds(45L);
        context.setPreEstimate(true);

        BigDecimal result = voicePricingStrategy.calculateCost(config, context);

        BigDecimal inputCost = new BigDecimal("100")
                .multiply(new BigDecimal("0.01"))
                .divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP);
        BigDecimal outputCost = new BigDecimal("10")
                .multiply(new BigDecimal("0.5"))
                .add(new BigDecimal("35").multiply(new BigDecimal("0.4")));
        BigDecimal expected = inputCost.add(outputCost);

        assertThat(result).isEqualByComparingTo(expected);
    }

    // ==================== 视觉模型-图片测试 ====================

    @Test
    void testVisionImageModelFlat_1024x1024() {
        TieredPricingFullDto config = buildVisionImageConfig();
        PricingContext context = PricingContext.builder()
                .modelCategory(ModelCategoryEnum.VISION_IMAGE)
                .inputTokens(1000L)
                .outputTokens(1)
                .imageWidth(1024)
                .imageHeight(1024)
                .build();

        BigDecimal result = visionPricingStrategy.calculateCost(config, context);

        BigDecimal inputCost = new BigDecimal("1000")
                .multiply(new BigDecimal("0.001"))
                .divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP);
        BigDecimal outputBase = new BigDecimal("1")
                .multiply(new BigDecimal("0.02"))
                .divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP);
        BigDecimal outputCost = outputBase.multiply(new BigDecimal("1.0"));
        BigDecimal expected = inputCost.add(outputCost);

        assertThat(result).isEqualByComparingTo(expected);
    }

    @Test
    void testVisionImageModelFlat_512x512() {
        TieredPricingFullDto config = buildVisionImageConfig();
        PricingContext context = PricingContext.builder()
                .modelCategory(ModelCategoryEnum.VISION_IMAGE)
                .inputTokens(1000L)
                .outputTokens(1)
                .imageWidth(512)
                .imageHeight(512)
                .build();

        BigDecimal result = visionPricingStrategy.calculateCost(config, context);

        BigDecimal inputCost = new BigDecimal("1000")
                .multiply(new BigDecimal("0.001"))
                .divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP);
        BigDecimal outputBase = new BigDecimal("1")
                .multiply(new BigDecimal("0.02"))
                .divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP);
        BigDecimal outputCost = outputBase.multiply(new BigDecimal("0.5"));
        BigDecimal expected = inputCost.add(outputCost);

        assertThat(result).isEqualByComparingTo(expected);
    }

    @Test
    void testVisionImage_PerImagePrice() {
        TieredPricingFullDto config = buildVisionImageConfigWithPerImage();
        PricingContext context = PricingContext.builder()
                .modelCategory(ModelCategoryEnum.VISION_IMAGE)
                .inputTokens(1000L)
                .outputTokens(1)
                .imageWidth(1024)
                .imageHeight(1024)
                .outputImageCount(4L)
                .build();

        BigDecimal result = visionPricingStrategy.calculateCost(config, context);

        assertThat(result).isEqualByComparingTo(new BigDecimal("0.321000"));
    }

    @Test
    void testVisionImage_PerImagePrice_N2_Size1024() {
        TieredPricingFullDto config = buildVisionImageConfigWithPerImage();
        PricingContext context = PricingContext.builder()
                .modelCategory(ModelCategoryEnum.VISION_IMAGE)
                .inputTokens(100L)
                .outputTokens(1)
                .imageWidth(1024)
                .imageHeight(1024)
                .outputImageCount(2L)
                .build();

        BigDecimal result = visionPricingStrategy.calculateCost(config, context);

        assertThat(result).isEqualByComparingTo(new BigDecimal("0.160100"));
    }

    @Test
    void testVisionImage_PreEstimate_WithPerImage() {
        TieredPricingFullDto config = buildVisionImageConfigWithPerImage();
        PricingContext context = new PricingContext();
        context.setModelCategory(ModelCategoryEnum.VISION_IMAGE);
        context.setInputTokens(1000L);
        context.setMaxOutputTokens(3000L);
        context.setPreEstimate(true);
        context.setImageWidth(1024);
        context.setImageHeight(1024);
        context.setOutputImageCount(4L);

        BigDecimal result = visionPricingStrategy.calculateCost(config, context);

        assertThat(result).isEqualByComparingTo(new BigDecimal("0.321000"));
    }

    @Test
    void testVisionImage_ImageInputTiers_Progressive() {
        TieredPricingFullDto config = buildVisionImageConfigWithImageInputTiers();
        PricingContext context = PricingContext.builder()
                .modelCategory(ModelCategoryEnum.VISION_IMAGE)
                .inputTokens(1000L)
                .inputImageCount(5L)
                .outputTokens(1)
                .imageWidth(1024)
                .imageHeight(1024)
                .build();

        BigDecimal result = visionPricingStrategy.calculateCost(config, context);

        assertThat(result).isEqualByComparingTo(new BigDecimal("4.401020"));
    }

    @Test
    void testVisionImage_NoPerImage_NoRegression() {
        TieredPricingFullDto config = buildVisionImageConfig();
        PricingContext context = PricingContext.builder()
                .modelCategory(ModelCategoryEnum.VISION_IMAGE)
                .inputTokens(1000L)
                .outputTokens(1)
                .imageWidth(1024)
                .imageHeight(1024)
                .outputImageCount(4L)
                .build();

        BigDecimal result = visionPricingStrategy.calculateCost(config, context);

        BigDecimal inputCost = new BigDecimal("1000")
                .multiply(new BigDecimal("0.001"))
                .divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP);
        BigDecimal outputBase = new BigDecimal("1")
                .multiply(new BigDecimal("0.02"))
                .divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP);
        BigDecimal outputCost = outputBase.multiply(new BigDecimal("1.0"));
        BigDecimal expected = inputCost.add(outputCost);

        assertThat(result).isEqualByComparingTo(expected);
    }

    // ==================== 视觉模型-视频测试 ====================

    @Test
    void testVisionVideoModel_720p_30s() {
        TieredPricingFullDto config = buildVisionVideoConfig();
        PricingContext context = PricingContext.builder()
                .modelCategory(ModelCategoryEnum.VISION_VIDEO)
                .inputTokens(1000L)
                .outputTokens(1)
                .videoSeconds(30L)
                .videoWidth(1280)
                .videoHeight(720)
                .build();

        BigDecimal result = visionPricingStrategy.calculateCost(config, context);

        BigDecimal inputCost = new BigDecimal("1000")
                .multiply(new BigDecimal("0.001"))
                .divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP);
        BigDecimal outputBase = new BigDecimal("1")
                .multiply(new BigDecimal("0.5"))
                .divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP);

        BigDecimal durationMultiplier = new BigDecimal("10")
                .multiply(new BigDecimal("1.5"))
                .add(new BigDecimal("20").multiply(new BigDecimal("1.2")))
                .divide(new BigDecimal("30"), 6, java.math.RoundingMode.HALF_UP);

        BigDecimal resolutionMultiplier = new BigDecimal("1.0");
        BigDecimal outputCost = outputBase
                .multiply(durationMultiplier)
                .multiply(resolutionMultiplier);
        BigDecimal expected = inputCost.add(outputCost);

        assertThat(result).isEqualByComparingTo(expected);
    }

    @Test
    void testVisionVideoModelPreEstimate() {
        TieredPricingFullDto config = buildVisionVideoConfig();
        PricingContext context = new PricingContext();
        context.setModelCategory(ModelCategoryEnum.VISION_VIDEO);
        context.setInputTokens(1000L);
        context.setMaxOutputTokens(2L);
        context.setMaxOutputSeconds(15L);
        context.setVideoWidth(1920);
        context.setVideoHeight(1080);
        context.setPreEstimate(true);

        BigDecimal result = visionPricingStrategy.calculateCost(config, context);

        BigDecimal inputCost = new BigDecimal("1000")
                .multiply(new BigDecimal("0.001"))
                .divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP);
        BigDecimal outputBase = new BigDecimal("2")
                .multiply(new BigDecimal("0.5"))
                .divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP);

        BigDecimal durationMultiplier = new BigDecimal("10")
                .multiply(new BigDecimal("1.5"))
                .add(new BigDecimal("5").multiply(new BigDecimal("1.2")))
                .divide(new BigDecimal("15"), 6, java.math.RoundingMode.HALF_UP);

        BigDecimal resolutionMultiplier = new BigDecimal("2.0");
        BigDecimal outputCost = outputBase
                .multiply(durationMultiplier)
                .multiply(resolutionMultiplier);
        BigDecimal expected = inputCost.add(outputCost);

        assertThat(result).isEqualByComparingTo(expected);
    }

    // ==================== 策略工厂测试 ====================

    @Test
    void testStrategyFactory_AllTypes() {
        assertThat(pricingStrategyFactory.getStrategy(ModelCategoryEnum.TEXT))
                .isInstanceOf(TextPricingStrategy.class);
        assertThat(pricingStrategyFactory.getStrategy(ModelCategoryEnum.EMBEDDING))
                .isInstanceOf(EmbeddingPricingStrategy.class);
        assertThat(pricingStrategyFactory.getStrategy(ModelCategoryEnum.VOICE))
                .isInstanceOf(VoicePricingStrategy.class);
        assertThat(pricingStrategyFactory.getStrategy(ModelCategoryEnum.VISION_IMAGE))
                .isInstanceOf(VisionPricingStrategy.class);
        assertThat(pricingStrategyFactory.getStrategy(ModelCategoryEnum.VISION_VIDEO))
                .isInstanceOf(VisionPricingStrategy.class);
    }

    @Test
    void testStrategyFactory_Unknown() {
        assertThatThrownBy(() -> pricingStrategyFactory.getStrategy(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("不能为空");
    }

    // ==================== calculateCostDetail 明细求和一致性测试（Task 7.3） ====================

    /**
     * 汇总明细行金额
     */
    private java.math.BigDecimal sumDetailItems(StrategyCostDetail detail) {
        return detail.getItems().stream()
                .map(com.newapi.yzjs.entity.dto.BillingDetailItem::getAmount)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
    }

    @Test
    void testTextCalculateCostDetail_sumItemsEqualsTotalCost() {
        TieredPricingFullDto config = buildTextPricingConfig();
        PricingContext context = PricingContext.builder()
                .inputTokens(5000L)
                .outputTokens(2000)
                .build();

        StrategyCostDetail detail = textPricingStrategy.calculateCostDetail(config, context);

        assertThat(detail.getTotalCost()).isNotNull();
        assertThat(detail.getItems()).isNotEmpty();
        // sum(items.amount) 与 totalCost 数值一致（忽略 scale 差异）
        assertThat(sumDetailItems(detail)).isEqualByComparingTo(detail.getTotalCost());
    }

    @Test
    void testEmbeddingCalculateCostDetail_sumItemsEqualsTotalCost() {
        TieredPricingFullDto config = buildEmbeddingPricingConfig();
        PricingContext context = PricingContext.builder()
                .inputTokens(5000L)
                .build();

        StrategyCostDetail detail = embeddingPricingStrategy.calculateCostDetail(config, context);

        assertThat(detail.getTotalCost()).isNotNull();
        assertThat(detail.getItems()).isNotEmpty();
        assertThat(sumDetailItems(detail)).isEqualByComparingTo(detail.getTotalCost());
    }

    @Test
    void testVoiceCalculateCostDetail_sumItemsEqualsTotalCost() {
        TieredPricingFullDto config = buildVoicePricingConfig();
        PricingContext context = PricingContext.builder()
                .inputTokens(100L)
                .outputSeconds(30L)
                .build();

        StrategyCostDetail detail = voicePricingStrategy.calculateCostDetail(config, context);

        assertThat(detail.getTotalCost()).isNotNull();
        assertThat(detail.getItems()).isNotEmpty();
        assertThat(sumDetailItems(detail)).isEqualByComparingTo(detail.getTotalCost());
    }

    @Test
    void testVisionImageCalculateCostDetail_sumItemsEqualsTotalCost() {
        TieredPricingFullDto config = buildVisionImageConfig();
        PricingContext context = PricingContext.builder()
                .modelCategory(ModelCategoryEnum.VISION_IMAGE)
                .inputTokens(1000L)
                .outputTokens(1)
                .imageWidth(1024)
                .imageHeight(1024)
                .build();

        StrategyCostDetail detail = visionPricingStrategy.calculateCostDetail(config, context);

        assertThat(detail.getTotalCost()).isNotNull();
        assertThat(detail.getItems()).isNotEmpty();
        assertThat(sumDetailItems(detail)).isEqualByComparingTo(detail.getTotalCost());
    }

    @Test
    void testVisionImageWithPerImageCalculateCostDetail_sumItemsEqualsTotalCost() {
        TieredPricingFullDto config = buildVisionImageConfigWithPerImage();
        PricingContext context = PricingContext.builder()
                .modelCategory(ModelCategoryEnum.VISION_IMAGE)
                .inputTokens(1000L)
                .outputTokens(1)
                .imageWidth(1024)
                .imageHeight(1024)
                .outputImageCount(4L)
                .build();

        StrategyCostDetail detail = visionPricingStrategy.calculateCostDetail(config, context);

        assertThat(detail.getTotalCost()).isNotNull();
        assertThat(detail.getItems()).isNotEmpty();
        // 按张模式：应包含"图片输出按张"行且不含 base 输出/溢价行
        assertThat(detail.getItems())
                .anySatisfy(item -> assertThat(item.getFeeType()).contains("按张"));
        assertThat(sumDetailItems(detail)).isEqualByComparingTo(detail.getTotalCost());
    }

    @Test
    void testVisionVideoCalculateCostDetail_sumItemsEqualsTotalCost() {
        TieredPricingFullDto config = buildVisionVideoConfig();
        PricingContext context = PricingContext.builder()
                .modelCategory(ModelCategoryEnum.VISION_VIDEO)
                .inputTokens(1000L)
                .outputTokens(1)
                .videoSeconds(30L)
                .videoWidth(1280)
                .videoHeight(720)
                .build();

        StrategyCostDetail detail = visionPricingStrategy.calculateCostDetail(config, context);

        assertThat(detail.getTotalCost()).isNotNull();
        assertThat(detail.getItems()).isNotEmpty();
        // 视频 30s 时时长系数为 1.3（(10×1.5+20×1.2)/30），720p 分辨率系数 1.0，
        // 共生成 文本输入 + 视频输出(base) + 时长溢价 三行
        assertThat(detail.getItems())
                .anySatisfy(item -> assertThat(item.getFeeType()).startsWith("视频时长溢价"));
        assertThat(sumDetailItems(detail)).isEqualByComparingTo(detail.getTotalCost());
    }





}
