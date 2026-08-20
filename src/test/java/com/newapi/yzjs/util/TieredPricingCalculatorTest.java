package com.newapi.yzjs.util;

import com.newapi.yzjs.entity.TieredPricingDuration;
import com.newapi.yzjs.entity.TieredPricingResolution;
import com.newapi.yzjs.entity.TieredPricingTier;
import com.newapi.yzjs.entity.dto.BillingDetailItem;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 阶梯计费工具类单元测试
 * <p>
 * 覆盖分段累进、全额阶梯两种计费模式，以及Token计费、时长计费、分辨率溢价、
 * 五类模型完整计费公式、各种边界场景的测试验证。
 * </p>
 *
 * @author New API Team
 */
class TieredPricingCalculatorTest {

    /**
     * 构建三档Token阶梯配置（用于核心算法测试）
     * <p>
     * 阶梯配置：
     * <ul>
     *   <li>0~1000: 0.5元/千Token</li>
     *   <li>1000~10000: 0.4元/千Token</li>
     *   <li>10000以上: 0.3元/千Token（无上限）</li>
     * </ul>
     * </p>
     *
     * @return Token阶梯列表
     */
    private List<TieredPricingTier> buildTokenTiers() {
        TieredPricingTier tier1 = new TieredPricingTier();
        tier1.setMinTokens(0L);
        tier1.setMaxTokens(1000L);
        tier1.setUnitPrice(new BigDecimal("0.5"));

        TieredPricingTier tier2 = new TieredPricingTier();
        tier2.setMinTokens(1000L);
        tier2.setMaxTokens(10000L);
        tier2.setUnitPrice(new BigDecimal("0.4"));

        TieredPricingTier tier3 = new TieredPricingTier();
        tier3.setMinTokens(10000L);
        tier3.setMaxTokens(-1L);
        tier3.setUnitPrice(new BigDecimal("0.3"));

        return Arrays.asList(tier1, tier2, tier3);
    }

    /**
     * 构建单档无上限Token阶梯（用于输出端测试）
     * <p>
     * 配置：0以上 0.6元/千Token（单一单价）
     * </p>
     *
     * @return 单档Token阶梯列表
     */
    private List<TieredPricingTier> buildSingleTier() {
        TieredPricingTier tier = new TieredPricingTier();
        tier.setMinTokens(0L);
        tier.setMaxTokens(-1L);
        tier.setUnitPrice(new BigDecimal("0.6"));
        return Collections.singletonList(tier);
    }

    /**
     * 构建三档时长溢价阶梯（用于视频时长系数测试）
     * <p>
     * 阶梯配置：
     * <ul>
     *   <li>0~10秒: 1.5倍溢价</li>
     *   <li>10~60秒: 1.2倍溢价</li>
     *   <li>60秒以上: 1.0倍溢价（原价）</li>
     * </ul>
     * </p>
     *
     * @return 时长阶梯列表
     */
    private List<TieredPricingDuration> buildDurationTiers() {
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

        return Arrays.asList(d1, d2, d3);
    }

    /**
     * 构建语音输出时长阶梯（用于TTS语音计费测试）
     * <p>
     * 阶梯配置：
     * <ul>
     *   <li>0~10秒: 0.1元/秒</li>
     *   <li>10~60秒: 0.08元/秒</li>
     *   <li>60秒以上: 0.05元/秒</li>
     * </ul>
     * </p>
     *
     * @return 语音输出时长阶梯列表
     */
    private List<TieredPricingTier> buildVoiceOutputTiers() {
        TieredPricingTier tier1 = new TieredPricingTier();
        tier1.setMinTokens(0L);
        tier1.setMaxTokens(10L);
        tier1.setUnitPrice(new BigDecimal("0.1"));

        TieredPricingTier tier2 = new TieredPricingTier();
        tier2.setMinTokens(10L);
        tier2.setMaxTokens(60L);
        tier2.setUnitPrice(new BigDecimal("0.08"));

        TieredPricingTier tier3 = new TieredPricingTier();
        tier3.setMinTokens(60L);
        tier3.setMaxTokens(-1L);
        tier3.setUnitPrice(new BigDecimal("0.05"));

        return Arrays.asList(tier1, tier2, tier3);
    }

    /**
     * 构建三档分辨率溢价配置（用于图片/视频分辨率测试）
     * <p>
     * 档位配置：
     * <ul>
     *   <li>512×512: 1.0倍（原价）</li>
     *   <li>1024×1024: 1.3倍</li>
     *   <li>2048×2048: 1.8倍（2K）</li>
     * </ul>
     * </p>
     *
     * @return 分辨率档位列表
     */
    private List<TieredPricingResolution> buildResolutionTiers() {
        TieredPricingResolution r1 = new TieredPricingResolution();
        r1.setWidth(512);
        r1.setHeight(512);
        r1.setPriceMultiplier(new BigDecimal("1.0"));

        TieredPricingResolution r2 = new TieredPricingResolution();
        r2.setWidth(1024);
        r2.setHeight(1024);
        r2.setPriceMultiplier(new BigDecimal("1.3"));

        TieredPricingResolution r3 = new TieredPricingResolution();
        r3.setWidth(2048);
        r3.setHeight(2048);
        r3.setPriceMultiplier(new BigDecimal("1.8"));

        return Arrays.asList(r1, r2, r3);
    }

    // ==================== 分段累进Token计费测试 ====================

    /**
     * 测试：分段累进模式 - 三档阶梯 - 12000 tokens
     * <p>
     * 验证计费规则文档中的核心示例：
     * 1000*0.5/1000 + 9000*0.4/1000 + 2000*0.3/1000 = 0.5+3.6+0.6 = 4.7元
     * </p>
     */
    @Test
    void calcProgressiveTier_threeTiers_12000Tokens_correctResult() {
        List<TieredPricingTier> tiers = buildTokenTiers();
        BigDecimal result = TieredPricingCalculator.calcTokenProgressive(12000, tiers);
        assertThat(result).isEqualByComparingTo(new BigDecimal("4.700000"));
    }

    /**
     * 测试：分段累进模式 - Token数量为0
     * <p>
     * 边界场景：输入为空时，费用应为0。
     * </p>
     */
    @Test
    void calcProgressiveTier_zeroTokens_returnsZero() {
        List<TieredPricingTier> tiers = buildTokenTiers();
        BigDecimal result = TieredPricingCalculator.calcTokenProgressive(0, tiers);
        assertThat(result).isEqualByComparingTo(BigDecimal.ZERO);
    }

    /**
     * 测试：分段累进模式 - Token数量为负数
     * <p>
     * 异常场景：传入负数值时，安全返回0。
     * </p>
     */
    @Test
    void calcProgressiveTier_negativeTokens_returnsZero() {
        List<TieredPricingTier> tiers = buildTokenTiers();
        BigDecimal result = TieredPricingCalculator.calcTokenProgressive(-100, tiers);
        assertThat(result).isEqualByComparingTo(BigDecimal.ZERO);
    }

    /**
     * 测试：分段累进模式 - 空阶梯列表
     * <p>
     * 边界场景：未配置任何阶梯时，返回0。
     * </p>
     */
    @Test
    void calcProgressiveTier_emptyTiers_returnsZero() {
        BigDecimal result = TieredPricingCalculator.calcTokenProgressive(1000, Collections.emptyList());
        assertThat(result).isEqualByComparingTo(BigDecimal.ZERO);
    }

    /**
     * 测试：分段累进模式 - null阶梯列表
     * <p>
     * 防御式编程：传入null时不抛异常，安全返回0。
     * </p>
     */
    @Test
    void calcProgressiveTier_nullTiers_returnsZero() {
        BigDecimal result = TieredPricingCalculator.calcTokenProgressive(1000, null);
        assertThat(result).isEqualByComparingTo(BigDecimal.ZERO);
    }

    /**
     * 测试：分段累进模式 - 单档无上限阶梯
     * <p>
     * 场景：只有一个无上限档位时，累进和全额结果应一致。
     * 5000 tokens × 0.6元/k = 3.0元
     * </p>
     */
    @Test
    void calcProgressiveTier_singleUnlimitedTier_correctResult() {
        List<TieredPricingTier> tiers = buildSingleTier();
        BigDecimal result = TieredPricingCalculator.calcTokenProgressive(5000, tiers);
        assertThat(result).isEqualByComparingTo(new BigDecimal("3.000000"));
    }

    /**
     * 测试：分段累进模式 - 边界值1000（刚好第一档上限）
     * <p>
     * 验证区间为左闭右开 [min, max)，1000 仍属于第一档。
     * 1000 × 0.5 / 1000 = 0.5元
     * </p>
     */
    @Test
    void calcProgressiveTier_exactBoundary_firstTier() {
        List<TieredPricingTier> tiers = buildTokenTiers();
        BigDecimal result = TieredPricingCalculator.calcTokenProgressive(1000, tiers);
        BigDecimal expected = new BigDecimal("0.500000");
        assertThat(result).isEqualByComparingTo(expected);
    }

    /**
     * 测试：分段累进模式 - 小金额仅使用第一档
     * <p>
     * 场景：500 tokens 只落在第一档，验证单档计算正确。
     * 500 × 0.5 / 1000 = 0.25元
     * </p>
     */
    @Test
    void calcProgressiveTier_smallAmount_firstTierOnly() {
        List<TieredPricingTier> tiers = buildTokenTiers();
        BigDecimal result = TieredPricingCalculator.calcTokenProgressive(500, tiers);
        assertThat(result).isEqualByComparingTo(new BigDecimal("0.250000"));
    }

    // ==================== 全额阶梯Token计费测试 ====================

    /**
     * 测试：全额阶梯模式 - 三档阶梯 - 12000 tokens
     * <p>
     * 验证全额阶梯计费：12000落在第三档（10000以上），全额按0.3元/k计算。
     * 12000 × 0.3 / 1000 = 3.6元
     * </p>
     */
    @Test
    void calcFlatTier_threeTiers_12000Tokens_correctResult() {
        List<TieredPricingTier> tiers = buildTokenTiers();
        BigDecimal result = TieredPricingCalculator.calcTokenFlat(12000, tiers);
        assertThat(result).isEqualByComparingTo(new BigDecimal("3.600000"));
    }

    /**
     * 测试：全额阶梯模式 - 单档无上限阶梯
     * <p>
     * 场景：只有一个无上限档位时，累进和全额结果应一致。
     * </p>
     */
    @Test
    void calcFlatTier_singleUnlimitedTier_correctResult() {
        List<TieredPricingTier> tiers = buildSingleTier();
        BigDecimal result = TieredPricingCalculator.calcTokenFlat(5000, tiers);
        assertThat(result).isEqualByComparingTo(new BigDecimal("3.000000"));
    }

    /**
     * 测试：全额阶梯模式 - 边界值1000（落在第二档）
     * <p>
     * 验证区间为左闭右开 [min, max)，1000 属于第二档 [1000, 10000)。
     * 1000 × 0.4 / 1000 = 0.4元
     * </p>
     */
    @Test
    void calcFlatTier_exactBoundary_secondTier() {
        List<TieredPricingTier> tiers = buildTokenTiers();
        BigDecimal result = TieredPricingCalculator.calcTokenFlat(1000, tiers);
        assertThat(result).isEqualByComparingTo(new BigDecimal("0.400000"));
    }

    /**
     * 测试：全额阶梯模式 - 边界值10000（落在第三档）
     * <p>
     * 验证区间为左闭右开 [min, max)，10000 属于第三档 [10000, ∞)。
     * 10000 × 0.3 / 1000 = 3.0元
     * </p>
     */
    @Test
    void calcFlatTier_boundaryAt10000_matchesThirdTier() {
        List<TieredPricingTier> tiers = buildTokenTiers();
        BigDecimal result = TieredPricingCalculator.calcTokenFlat(10000, tiers);
        assertThat(result).isEqualByComparingTo(new BigDecimal("3.000000"));
    }

    // ==================== 时长阶梯计费测试 ====================

    /**
     * 测试：时长分段累进计费 - 65秒
     * <p>
     * 验证时长累进计费：
     * 10秒×0.1 + 50秒×0.08 + 5秒×0.05 = 1 + 4 + 0.25 = 5.25元
     * </p>
     */
    @Test
    void calcProgressiveTier_duration_65seconds_correctResult() {
        List<TieredPricingTier> tiers = buildVoiceOutputTiers();
        BigDecimal result = TieredPricingCalculator.calcProgressiveTier(65, tiers, false);
        assertThat(result).isEqualByComparingTo(new BigDecimal("5.250000"));
    }

    // ==================== 时长溢价系数测试 ====================

    /**
     * 测试：时长全额阶梯溢价系数 - 120秒落在第三档
     * <p>
     * 120秒 >= 60秒，属于第三档，溢价系数 = 1.0
     * </p>
     */
    @Test
    void calcDurationFlat_matchesThirdTier_correctMultiplier() {
        List<TieredPricingDuration> durations = buildDurationTiers();
        BigDecimal result = TieredPricingCalculator.calcDurationFlat(120, durations);
        assertThat(result).isEqualByComparingTo(new BigDecimal("1.0"));
    }

    /**
     * 测试：时长全额阶梯溢价系数 - 0秒返回1.0
     * <p>
     * 边界场景：时长为0时，返回默认系数1.0（不溢价）。
     * </p>
     */
    @Test
    void calcDurationFlat_zeroSeconds_returnsOne() {
        List<TieredPricingDuration> durations = buildDurationTiers();
        BigDecimal result = TieredPricingCalculator.calcDurationFlat(0, durations);
        assertThat(result).isEqualByComparingTo(BigDecimal.ONE);
    }

    /**
     * 测试：时长分段累进溢价系数 - 65秒加权平均
     * <p>
     * 验证加权平均算法：
     * (10×1.5 + 50×1.2 + 5×1.0) / 65 = (15 + 60 + 5) / 65 = 80/65 ≈ 1.230769
     * </p>
     */
    @Test
    void calcDurationProgressive_65seconds_weightedAverage() {
        List<TieredPricingDuration> durations = buildDurationTiers();
        BigDecimal result = TieredPricingCalculator.calcDurationProgressive(65, durations);
        BigDecimal expected = new BigDecimal("10")
                .multiply(new BigDecimal("1.5"))
                .add(new BigDecimal("50").multiply(new BigDecimal("1.2")))
                .add(new BigDecimal("5").multiply(new BigDecimal("1.0")))
                .divide(new BigDecimal("65"), 6, java.math.RoundingMode.HALF_UP);
        assertThat(result).isEqualByComparingTo(expected);
    }

    /**
     * 测试：时长分段累进溢价系数 - 空列表返回1.0
     * <p>
     * 边界场景：未配置时长阶梯时，返回默认系数1.0。
     * </p>
     */
    @Test
    void calcDurationProgressive_emptyList_returnsOne() {
        BigDecimal result = TieredPricingCalculator.calcDurationProgressive(100, Collections.emptyList());
        assertThat(result).isEqualByComparingTo(BigDecimal.ONE);
    }

    // ==================== 分辨率溢价测试 ====================

    /**
     * 测试：分辨率溢价系数 - 精确匹配
     * <p>
     * 1024×1024 精确匹配第二档，系数 = 1.3
     * </p>
     */
    @Test
    void findResolutionMultiplier_exactMatch_returnsMultiplier() {
        List<TieredPricingResolution> resolutions = buildResolutionTiers();
        BigDecimal result = TieredPricingCalculator.findResolutionMultiplier(1024, 1024, resolutions);
        assertThat(result).isEqualByComparingTo(new BigDecimal("1.3"));
    }

    /**
     * 测试：分辨率溢价系数 - 无匹配返回1.0
     * <p>
     * 800×600 不在配置中，返回默认系数1.0（原价）。
     * </p>
     */
    @Test
    void findResolutionMultiplier_noMatch_returnsOne() {
        List<TieredPricingResolution> resolutions = buildResolutionTiers();
        BigDecimal result = TieredPricingCalculator.findResolutionMultiplier(800, 600, resolutions);
        assertThat(result).isEqualByComparingTo(BigDecimal.ONE);
    }

    /**
     * 测试：分辨率溢价系数 - 空列表返回1.0
     * <p>
     * 边界场景：未配置分辨率档位时，返回默认系数1.0。
     * </p>
     */
    @Test
    void findResolutionMultiplier_emptyList_returnsOne() {
        BigDecimal result = TieredPricingCalculator.findResolutionMultiplier(1024, 1024, Collections.emptyList());
        assertThat(result).isEqualByComparingTo(BigDecimal.ONE);
    }

    // ==================== 五类模型完整计费测试 ====================

    /**
     * 测试：文本LLM模型计费 - 分段累进模式
     * <p>
     * 公式：总费用 = 输入Token费 + 输出Token费
     * 输入12000tokens = 4.7元，输出8000tokens = 4.8元，总计 = 9.5元
     * </p>
     */
    @Test
    void calcTextModelCost_progressive_correctTotal() {
        List<TieredPricingTier> inputTiers = buildTokenTiers();
        List<TieredPricingTier> outputTiers = buildSingleTier();

        BigDecimal result = TieredPricingCalculator.calcTextModelCost(12000, 8000, inputTiers, outputTiers, true);

        BigDecimal inputCost = new BigDecimal("4.700000");
        BigDecimal outputCost = new BigDecimal("4.800000");
        BigDecimal expected = inputCost.add(outputCost);
        assertThat(result).isEqualByComparingTo(expected);
    }

    /**
     * 测试：语音模型计费 - 分段累进模式
     * <p>
     * 公式：总费用 = 输入Token费 + 输出时长费
     * 输入2000tokens + 输出65秒（5.25元）
     * </p>
     */
    @Test
    void calcVoiceModelCost_progressive_correctTotal() {
        List<TieredPricingTier> inputTiers = buildTokenTiers();
        List<TieredPricingTier> voiceOutputTiers = buildVoiceOutputTiers();

        BigDecimal result = TieredPricingCalculator.calcVoiceModelCost(2000, 65, inputTiers, voiceOutputTiers, true);

        BigDecimal inputCost = TieredPricingCalculator.calcTokenProgressive(2000, inputTiers);
        BigDecimal outputCost = new BigDecimal("5.250000");
        BigDecimal expected = inputCost.add(outputCost);
        assertThat(result).isEqualByComparingTo(expected);
    }

    /**
     * 测试：图片生成模型计费 - 文档示例验证
     * <p>
     * 验证计费规则文档中的完整示例：
     * 输入12000tokens = 4.7元
     * 输出8000tokens × 0.6元/k = 4.8元（基础价）
     * 叠加2K分辨率系数1.8：4.8 × 1.8 = 8.64元
     * 总计：4.7 + 8.64 = 13.34元
     * </p>
     */
    @Test
    void calcImageModelCost_progressive_matchesDocumentExample() {
        List<TieredPricingTier> inputTiers = buildTokenTiers();
        List<TieredPricingTier> outputTiers = buildSingleTier();
        BigDecimal resolutionMultiplier = new BigDecimal("1.8");

        BigDecimal result = TieredPricingCalculator.calcImageModelCost(12000, 8000, inputTiers, outputTiers, resolutionMultiplier, true);

        assertThat(result).isEqualByComparingTo(new BigDecimal("13.340000"));
    }

    /**
     * 测试：图片生成模型计费 - null分辨率系数默认1.0
     * <p>
     * 防御式编程：分辨率系数为null时，默认按原价计算（×1.0）。
     * </p>
     */
    @Test
    void calcImageModelCost_nullMultiplier_defaultsToOne() {
        List<TieredPricingTier> inputTiers = buildTokenTiers();
        List<TieredPricingTier> outputTiers = buildSingleTier();

        BigDecimal result = TieredPricingCalculator.calcImageModelCost(12000, 8000, inputTiers, outputTiers, null, true);

        BigDecimal inputCost = new BigDecimal("4.700000");
        BigDecimal outputCost = new BigDecimal("4.800000");
        assertThat(result).isEqualByComparingTo(inputCost.add(outputCost));
    }

    /**
     * 测试：视频生成模型计费 - 三重叠加（基础价×时长×分辨率）
     * <p>
     * 公式：总费用 = 输入Token费 + 输出Token基础价 × 时长系数 × 分辨率系数
     * 验证乘法叠加逻辑的正确性。
     * </p>
     */
    @Test
    void calcVideoModelCost_progressive_threeMultipliers() {
        List<TieredPricingTier> inputTiers = buildTokenTiers();
        List<TieredPricingTier> outputTiers = buildSingleTier();
        BigDecimal durationMultiplier = new BigDecimal("0.5");
        BigDecimal resolutionMultiplier = new BigDecimal("2.0");

        BigDecimal result = TieredPricingCalculator.calcVideoModelCost(5000, 3000, 120, inputTiers, outputTiers, durationMultiplier, resolutionMultiplier, true);

        BigDecimal inputCost = TieredPricingCalculator.calcTokenProgressive(5000, inputTiers);
        BigDecimal outputBase = TieredPricingCalculator.calcTokenProgressive(3000, outputTiers);
        BigDecimal outputCost = outputBase.multiply(durationMultiplier).multiply(resolutionMultiplier);
        BigDecimal expected = inputCost.add(outputCost);
        assertThat(result).isEqualByComparingTo(expected.setScale(6, java.math.RoundingMode.HALF_UP));
    }

    /**
     * 测试：向量模型计费 - 仅输入Token费
     * <p>
     * 向量模型无输出计费，总费用 = 输入Token费。
     * </p>
     */
    @Test
    void calcEmbeddingModelCost_progressive_onlyInputCost() {
        List<TieredPricingTier> inputTiers = buildTokenTiers();

        BigDecimal result = TieredPricingCalculator.calcEmbeddingModelCost(2000, inputTiers, true);

        BigDecimal expected = TieredPricingCalculator.calcTokenProgressive(2000, inputTiers);
        assertThat(result).isEqualByComparingTo(expected);
    }

    // ==================== 精度与格式测试 ====================

    /**
     * 测试：结果精度验证 - 保留6位小数，四舍五入
     * <p>
     * 验证BigDecimal精度处理：
     * 1234 tokens × 0.001元/k = 0.001234元（6位小数）
     * </p>
     */
    @Test
    void result_scaleIsSix_halfUpRounding() {
        TieredPricingTier tier = new TieredPricingTier();
        tier.setMinTokens(0L);
        tier.setMaxTokens(-1L);
        tier.setUnitPrice(new BigDecimal("0.001"));

        List<TieredPricingTier> tiers = Collections.singletonList(tier);
        BigDecimal result = TieredPricingCalculator.calcTokenProgressive(1234, tiers);

        // 验证小数位数为6
        assertThat(result.scale()).isEqualTo(6);
        // 验证值正确：1234 × 0.001 / 1000 = 0.001234
        assertThat(result).isEqualByComparingTo(new BigDecimal("0.001234"));
    }

    // ==================== 追加测试（扩展覆盖率至39+） ====================

    @Test
    void calcProgressiveTier_exactBoundary10000_matchesThirdTierStart() {
        List<TieredPricingTier> tiers = buildTokenTiers();
        BigDecimal result = TieredPricingCalculator.calcTokenProgressive(10000, tiers);
        BigDecimal expected = new BigDecimal("1000")
                .multiply(new BigDecimal("0.5"))
                .add(new BigDecimal("9000").multiply(new BigDecimal("0.4")))
                .divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP);
        assertThat(result).isEqualByComparingTo(expected);
    }

    @Test
    void calcProgressiveTier_500Tokens_matchesFirstTier() {
        List<TieredPricingTier> tiers = buildTokenTiers();
        BigDecimal result = TieredPricingCalculator.calcTokenProgressive(500, tiers);
        assertThat(result).isEqualByComparingTo(new BigDecimal("0.250000"));
    }

    @Test
    void calcFlatTier_zeroTokens_returnsZero() {
        List<TieredPricingTier> tiers = buildTokenTiers();
        BigDecimal result = TieredPricingCalculator.calcTokenFlat(0, tiers);
        assertThat(result).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void calcFlatTier_negativeTokens_returnsZero() {
        List<TieredPricingTier> tiers = buildTokenTiers();
        BigDecimal result = TieredPricingCalculator.calcTokenFlat(-500, tiers);
        assertThat(result).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void calcFlatTier_nullTiers_returnsZero() {
        BigDecimal result = TieredPricingCalculator.calcTokenFlat(1000, null);
        assertThat(result).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void calcFlatTier_emptyTiers_returnsZero() {
        BigDecimal result = TieredPricingCalculator.calcTokenFlat(1000, Collections.emptyList());
        assertThat(result).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void calcFlatTier_smallAmount_firstTierBelowBoundary() {
        List<TieredPricingTier> tiers = buildTokenTiers();
        BigDecimal result = TieredPricingCalculator.calcTokenFlat(999, tiers);
        assertThat(result).isEqualByComparingTo(new BigDecimal("0.499500"));
    }

    @Test
    void calcDurationFlat_firstTierBoundary_10seconds() {
        List<TieredPricingDuration> durations = buildDurationTiers();
        BigDecimal result = TieredPricingCalculator.calcDurationFlat(10, durations);
        assertThat(result).isEqualByComparingTo(new BigDecimal("1.2"));
    }

    @Test
    void calcDurationFlat_secondTierBoundary_60seconds() {
        List<TieredPricingDuration> durations = buildDurationTiers();
        BigDecimal result = TieredPricingCalculator.calcDurationFlat(60, durations);
        assertThat(result).isEqualByComparingTo(new BigDecimal("1.0"));
    }

    @Test
    void calcDurationFlat_nullDurations_returnsOne() {
        BigDecimal result = TieredPricingCalculator.calcDurationFlat(100, null);
        assertThat(result).isEqualByComparingTo(BigDecimal.ONE);
    }

    @Test
    void calcDurationProgressive_nullDurations_returnsOne() {
        BigDecimal result = TieredPricingCalculator.calcDurationProgressive(100, null);
        assertThat(result).isEqualByComparingTo(BigDecimal.ONE);
    }

    @Test
    void findResolutionMultiplier_nullList_returnsOne() {
        BigDecimal result = TieredPricingCalculator.findResolutionMultiplier(1024, 1024, null);
        assertThat(result).isEqualByComparingTo(BigDecimal.ONE);
    }

    @Test
    void findResolutionMultiplier_smallestResolution_512x512() {
        List<TieredPricingResolution> resolutions = buildResolutionTiers();
        BigDecimal result = TieredPricingCalculator.findResolutionMultiplier(512, 512, resolutions);
        assertThat(result).isEqualByComparingTo(new BigDecimal("1.0"));
    }

    @Test
    void findResolutionMultiplier_largestResolution_2048x2048() {
        List<TieredPricingResolution> resolutions = buildResolutionTiers();
        BigDecimal result = TieredPricingCalculator.findResolutionMultiplier(2048, 2048, resolutions);
        assertThat(result).isEqualByComparingTo(new BigDecimal("1.8"));
    }

    @Test
    void calcTextModelCost_flatMode_correctTotal() {
        List<TieredPricingTier> inputTiers = buildTokenTiers();
        List<TieredPricingTier> outputTiers = buildSingleTier();
        BigDecimal result = TieredPricingCalculator.calcTextModelCost(12000, 8000, inputTiers, outputTiers, false);
        BigDecimal inputCost = TieredPricingCalculator.calcTokenFlat(12000, inputTiers);
        BigDecimal outputCost = TieredPricingCalculator.calcTokenFlat(8000, outputTiers);
        assertThat(result).isEqualByComparingTo(inputCost.add(outputCost));
    }

    @Test
    void calcEmbeddingModelCost_flatMode_onlyInputCost() {
        List<TieredPricingTier> inputTiers = buildTokenTiers();
        BigDecimal result = TieredPricingCalculator.calcEmbeddingModelCost(2000, inputTiers, false);
        BigDecimal expected = TieredPricingCalculator.calcTokenFlat(2000, inputTiers);
        assertThat(result).isEqualByComparingTo(expected);
    }

    @Test
    void calcVoiceModelCost_flatMode_correctTotal() {
        List<TieredPricingTier> inputTiers = buildTokenTiers();
        List<TieredPricingTier> voiceOutputTiers = buildVoiceOutputTiers();
        BigDecimal result = TieredPricingCalculator.calcVoiceModelCost(2000, 65, inputTiers, voiceOutputTiers, false);
        BigDecimal inputCost = TieredPricingCalculator.calcTokenFlat(2000, inputTiers);
        BigDecimal outputCost = TieredPricingCalculator.calcFlatTier(65, voiceOutputTiers, false);
        assertThat(result).isEqualByComparingTo(inputCost.add(outputCost));
    }

    @Test
    void calcImageModelCost_flatMode_1024resolution() {
        List<TieredPricingTier> inputTiers = buildTokenTiers();
        List<TieredPricingTier> outputTiers = buildSingleTier();
        BigDecimal multiplier = new BigDecimal("1.3");
        BigDecimal result = TieredPricingCalculator.calcImageModelCost(12000, 8000, inputTiers, outputTiers, multiplier, false);
        BigDecimal inputCost = TieredPricingCalculator.calcTokenFlat(12000, inputTiers);
        BigDecimal outputBase = TieredPricingCalculator.calcTokenFlat(8000, outputTiers);
        BigDecimal expected = inputCost.add(outputBase.multiply(multiplier));
        assertThat(result).isEqualByComparingTo(expected.setScale(6, java.math.RoundingMode.HALF_UP));
    }

    @Test
    void calcVideoModelCost_flatMode_basicMultipliers() {
        List<TieredPricingTier> inputTiers = buildTokenTiers();
        List<TieredPricingTier> outputTiers = buildSingleTier();
        BigDecimal durMul = new BigDecimal("1.0");
        BigDecimal resMul = new BigDecimal("1.0");
        BigDecimal result = TieredPricingCalculator.calcVideoModelCost(5000, 3000, 120, inputTiers, outputTiers, durMul, resMul, false);
        BigDecimal inputCost = TieredPricingCalculator.calcTokenFlat(5000, inputTiers);
        BigDecimal outputBase = TieredPricingCalculator.calcTokenFlat(3000, outputTiers);
        BigDecimal expected = inputCost.add(outputBase);
        assertThat(result).isEqualByComparingTo(expected.setScale(6, java.math.RoundingMode.HALF_UP));
    }

    @Test
    void calcProgressiveTier_duration_10seconds_exactFirstTier() {
        List<TieredPricingTier> tiers = buildVoiceOutputTiers();
        BigDecimal result = TieredPricingCalculator.calcProgressiveTier(10, tiers, false);
        assertThat(result).isEqualByComparingTo(new BigDecimal("1.000000"));
    }

    // ==================== Task3 新增：按张计费与按件阶梯测试 ====================

    @Test
    void testCalcImagePerImageCost_Basic() {
        BigDecimal result = TieredPricingCalculator.calcImagePerImageCost(4L, new BigDecimal("0.08"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("0.320000"));
    }

    @Test
    void testCalcImagePerImageCost_ZeroOrNull() {
        BigDecimal resultZero = TieredPricingCalculator.calcImagePerImageCost(0L, new BigDecimal("0.08"));
        assertThat(resultZero).isEqualByComparingTo(BigDecimal.ZERO);

        BigDecimal resultNegative = TieredPricingCalculator.calcImagePerImageCost(-3L, new BigDecimal("0.08"));
        assertThat(resultNegative).isEqualByComparingTo(BigDecimal.ZERO);

        BigDecimal resultNullPrice = TieredPricingCalculator.calcImagePerImageCost(4L, null);
        assertThat(resultNullPrice).isEqualByComparingTo(BigDecimal.ZERO);
    }

    private List<TieredPricingTier> buildPerItemTwoTiers() {
        TieredPricingTier tier1 = new TieredPricingTier();
        tier1.setMinTokens(0L);
        tier1.setMaxTokens(2L);
        tier1.setUnitPrice(new BigDecimal("1.0"));

        TieredPricingTier tier2 = new TieredPricingTier();
        tier2.setMinTokens(2L);
        tier2.setMaxTokens(-1L);
        tier2.setUnitPrice(new BigDecimal("0.8"));

        return Arrays.asList(tier1, tier2);
    }

    @Test
    void testCalcPerItemProgressive() {
        List<TieredPricingTier> tiers = buildPerItemTwoTiers();
        BigDecimal result = TieredPricingCalculator.calcPerItemProgressive(5L, tiers);
        assertThat(result).isEqualByComparingTo(new BigDecimal("4.400000"));
    }

    @Test
    void testCalcPerItemFlat() {
        List<TieredPricingTier> tiers = buildPerItemTwoTiers();
        BigDecimal result = TieredPricingCalculator.calcPerItemFlat(5L, tiers);
        assertThat(result).isEqualByComparingTo(new BigDecimal("4.000000"));
    }

    private List<TieredPricingTier> buildImageInputSingleTier() {
        TieredPricingTier tier = new TieredPricingTier();
        tier.setMinTokens(0L);
        tier.setMaxTokens(-1L);
        tier.setUnitPrice(new BigDecimal("0.001"));
        return Collections.singletonList(tier);
    }

    private List<TieredPricingTier> buildImageOutputSingleTier() {
        TieredPricingTier tier = new TieredPricingTier();
        tier.setMinTokens(0L);
        tier.setMaxTokens(-1L);
        tier.setUnitPrice(new BigDecimal("0.02"));
        return Collections.singletonList(tier);
    }

    @Test
    void testCalcImageModelCost_PerImageOverridesTokenBased() {
        List<TieredPricingTier> inputTiers = buildImageInputSingleTier();
        List<TieredPricingTier> outputTiers = buildImageOutputSingleTier();
        BigDecimal multiplier = new BigDecimal("1.0");
        long outputImageCount = 4L;
        BigDecimal pricePerImage = new BigDecimal("0.08");

        BigDecimal result = TieredPricingCalculator.calcImageModelCost(
                1000L, 1L, outputImageCount, pricePerImage,
                inputTiers, outputTiers, multiplier, true);

        assertThat(result).isEqualByComparingTo(new BigDecimal("0.321000"));
    }

    @Test
    void testCalcImageModelCost_NoPerImageFallsBack() {
        List<TieredPricingTier> inputTiers = buildImageInputSingleTier();
        List<TieredPricingTier> outputTiers = buildImageOutputSingleTier();
        BigDecimal multiplier = new BigDecimal("1.0");
        long outputImageCount = 4L;

        BigDecimal result = TieredPricingCalculator.calcImageModelCost(
                1000L, 1L, outputImageCount, null,
                inputTiers, outputTiers, multiplier, true);

        assertThat(result).isEqualByComparingTo(new BigDecimal("0.001020"));
    }

    // ==================== 缓存写入/读取价格计费测试 ====================

    /**
     * 测试：缓存读取全命中
     * <p>
     * 场景：outputTokens=2000，cacheReadTokens=2000（全命中），
     * inputTiers: unitPrice=0.5，outputTiers: unitPrice=0.6、cacheReadPrice=0.3。
     * 预期：inputCost=1.0，outputCost（全命中用缓存读取价）=0.6，总计=1.6
     * </p>
     */
    @Test
    void calcTextModelCostWithCacheReadHit() {
        TieredPricingTier inputTier = new TieredPricingTier();
        inputTier.setMinTokens(0L);
        inputTier.setMaxTokens(-1L);
        inputTier.setUnitPrice(new BigDecimal("0.5"));

        TieredPricingTier outputTier = new TieredPricingTier();
        outputTier.setMinTokens(0L);
        outputTier.setMaxTokens(-1L);
        outputTier.setUnitPrice(new BigDecimal("0.6"));
        outputTier.setCacheReadPrice(new BigDecimal("0.3"));

        BigDecimal result = TieredPricingCalculator.calcTextModelCost(
                2000, 2000,
                Collections.singletonList(inputTier),
                Collections.singletonList(outputTier),
                true, 0, 2000);

        assertThat(result).isEqualByComparingTo(new BigDecimal("1.600000"));
    }

    /**
     * 测试：缓存读取部分命中
     * <p>
     * 场景：outputTokens=3000，cacheReadTokens=1000（部分命中），
     * inputTokens=1000，inputTiers: unitPrice=0.5，
     * outputTiers: unitPrice=0.6、cacheReadPrice=0.3。
     * 预期：missCost=1.2，hitCost=0.3，outputCost=1.5，inputCost=0.5，总计=2.0
     * </p>
     */
    @Test
    void calcTextModelCostWithCacheReadPartialHit() {
        TieredPricingTier inputTier = new TieredPricingTier();
        inputTier.setMinTokens(0L);
        inputTier.setMaxTokens(-1L);
        inputTier.setUnitPrice(new BigDecimal("0.5"));

        TieredPricingTier outputTier = new TieredPricingTier();
        outputTier.setMinTokens(0L);
        outputTier.setMaxTokens(-1L);
        outputTier.setUnitPrice(new BigDecimal("0.6"));
        outputTier.setCacheReadPrice(new BigDecimal("0.3"));

        BigDecimal result = TieredPricingCalculator.calcTextModelCost(
                1000, 3000,
                Collections.singletonList(inputTier),
                Collections.singletonList(outputTier),
                true, 0, 1000);

        assertThat(result).isEqualByComparingTo(new BigDecimal("2.000000"));
    }

    /**
     * 测试：缓存写入计费
     * <p>
     * 场景：outputTokens=0，cacheWriteTokens=5000，
     * outputTiers: unitPrice=0.6、cacheWritePrice=0.1。
     * 预期：cacheWriteCost=0.5，outputCost=0，inputCost=0，总计=0.5
     * </p>
     */
    @Test
    void calcTextModelCostWithCacheWriteTokens() {
        TieredPricingTier outputTier = new TieredPricingTier();
        outputTier.setMinTokens(0L);
        outputTier.setMaxTokens(-1L);
        outputTier.setUnitPrice(new BigDecimal("0.6"));
        outputTier.setCacheWritePrice(new BigDecimal("0.1"));

        BigDecimal result = TieredPricingCalculator.calcTextModelCost(
                0, 0,
                Collections.emptyList(),
                Collections.singletonList(outputTier),
                true, 5000, 0);

        assertThat(result).isEqualByComparingTo(new BigDecimal("0.500000"));
    }

    /**
     * 测试：缓存读取+写入同时存在
     * <p>
     * 场景：inputTokens=1000，outputTokens=2000，cacheWriteTokens=500，cacheReadTokens=1500，
     * inputTiers: unitPrice=0.5；outputTiers: unitPrice=0.6，cacheReadPrice=0.3，cacheWritePrice=0.1。
     * 预期：inputCost=0.5，missTokens=500，missCost=0.3，hitCost=0.45，outputCost=0.75，
     * cacheWriteCost=0.05，总计=1.3
     * </p>
     */
    @Test
    void calcTextModelCostWithCacheBoth() {
        TieredPricingTier inputTier = new TieredPricingTier();
        inputTier.setMinTokens(0L);
        inputTier.setMaxTokens(-1L);
        inputTier.setUnitPrice(new BigDecimal("0.5"));

        TieredPricingTier outputTier = new TieredPricingTier();
        outputTier.setMinTokens(0L);
        outputTier.setMaxTokens(-1L);
        outputTier.setUnitPrice(new BigDecimal("0.6"));
        outputTier.setCacheReadPrice(new BigDecimal("0.3"));
        outputTier.setCacheWritePrice(new BigDecimal("0.1"));

        BigDecimal result = TieredPricingCalculator.calcTextModelCost(
                1000, 2000,
                Collections.singletonList(inputTier),
                Collections.singletonList(outputTier),
                true, 500, 1500);

        assertThat(result).isEqualByComparingTo(new BigDecimal("1.300000"));
    }

    /**
     * 测试：缓存Token均为0时与原5参数版本结果一致
     * <p>
     * 场景：cacheWriteTokens=0，cacheReadTokens=0，
     * 验证带缓存参数的版本在 cacheTokens 均为 0 时与原 5 参数版本结果一致。
     * </p>
     */
    @Test
    void calcTextModelCostWithZeroCacheTokens() {
        List<TieredPricingTier> inputTiers = buildTokenTiers();
        List<TieredPricingTier> outputTiers = buildSingleTier();

        BigDecimal expected = TieredPricingCalculator.calcTextModelCost(12000, 8000, inputTiers, outputTiers, true);

        BigDecimal result = TieredPricingCalculator.calcTextModelCost(12000, 8000, inputTiers, outputTiers, true, 0, 0);

        assertThat(result).isEqualByComparingTo(expected);
    }

    /**
     * 测试：缓存价格为null时缓存部分费用为0
     * <p>
     * 场景：outputTiers 的 cacheReadPrice=null、cacheWritePrice=null，
     * cacheReadTokens=1000，cacheWriteTokens=500。
     * 预期：缓存读取命中部分费用=0，缓存写入费用=0，只算基础输入+输出费用。
     * </p>
     */
    @Test
    void calcTextModelCostWithNullCachePricesOnTier() {
        TieredPricingTier inputTier = new TieredPricingTier();
        inputTier.setMinTokens(0L);
        inputTier.setMaxTokens(-1L);
        inputTier.setUnitPrice(new BigDecimal("0.5"));

        TieredPricingTier outputTier = new TieredPricingTier();
        outputTier.setMinTokens(0L);
        outputTier.setMaxTokens(-1L);
        outputTier.setUnitPrice(new BigDecimal("0.6"));
        // cacheReadPrice 和 cacheWritePrice 均为 null

        BigDecimal result = TieredPricingCalculator.calcTextModelCost(
                2000, 3000,
                Collections.singletonList(inputTier),
                Collections.singletonList(outputTier),
                true, 500, 1000);

        // inputCost = 2000/1000*0.5 = 1.0
        // missTokens = 3000 - 1000 = 2000, missCost = 2000/1000*0.6 = 1.2
        // hitCost = 0 (cacheReadPrice is null)
        // outputCost = 1.2
        // cacheWriteCost = 0 (cacheWritePrice is null)
        // total = 1.0 + 1.2 = 2.2
        assertThat(result).isEqualByComparingTo(new BigDecimal("2.200000"));
    }

    // ==================== 计费明细 build*ModelCostItems 系列测试（Task 7.1） ====================

    /**
     * 测试：文本模型明细 - 分段累进模式，行数、金额与calc一致
     * <p>
     * 输入 12000 tokens 按 buildTokenTiers 分段累进应生成 3 行明细；
     * 输出 8000 tokens 按 buildSingleTier 单档应生成 1 行明细，共 4 行。
     * sum(items.amount) 与 calcTextModelCost 结果一致（4.7 + 4.8 = 9.5）。
     * </p>
     */
    @Test
    void buildTextModelCostItems_progressive_matchesCalcAndRowCount() {
        List<BillingDetailItem> items = TieredPricingCalculator.buildTextModelCostItems(
                12000, 8000, buildTokenTiers(), buildSingleTier(), true, 0, 0);

        assertThat(items).hasSize(4);
        // 输入明细行：分段累进跨三档
        assertThat(items).filteredOn(item -> item.getFeeType().startsWith("文本输入")).hasSize(3);
        // 输出明细行：单档
        assertThat(items).filteredOn(item -> item.getFeeType().startsWith("文本输出")).hasSize(1);

        BigDecimal sum = items.stream()
                .map(BillingDetailItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expected = TieredPricingCalculator.calcTextModelCost(12000, 8000, buildTokenTiers(), buildSingleTier(), true, 0, 0);

        assertThat(sum).isEqualByComparingTo(expected);
        assertThat(sum).isEqualByComparingTo(new BigDecimal("9.500000"));
    }

    /**
     * 测试：文本模型明细 - 全额阶梯模式
     * <p>
     * 全额模式输入各行均只生成一行明细（输入 1 行 + 输出 1 行），
     * sum(items.amount) 与 calcTextModelCost 结果一致。
     * </p>
     */
    @Test
    void buildTextModelCostItems_flat_matchesCalc() {
        List<BillingDetailItem> items = TieredPricingCalculator.buildTextModelCostItems(
                12000, 8000, buildTokenTiers(), buildSingleTier(), false, 0, 0);

        assertThat(items).hasSize(2);

        BigDecimal sum = items.stream()
                .map(BillingDetailItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expected = TieredPricingCalculator.calcTextModelCost(12000, 8000, buildTokenTiers(), buildSingleTier(), false, 0, 0);

        assertThat(sum).isEqualByComparingTo(expected);
    }

    /**
     * 测试：文本模型明细 - 缓存读取全命中时输出拆分
     * <p>
     * outputTiers 配置 cacheReadPrice=0.3，cacheReadTokens=2000 全命中输出，
     * 输出部分生成"缓存读取"行（不再生成"文本输出"未命中行），
     * sum(items.amount) 与 calcTextModelCost(..., 0, 2000) 一致（1.0 + 0.6 = 1.6）。
     * </p>
     */
    @Test
    void buildTextModelCostItems_cacheReadHit_splitsOutput() {
        TieredPricingTier inputTier = new TieredPricingTier();
        inputTier.setMinTokens(0L);
        inputTier.setMaxTokens(-1L);
        inputTier.setUnitPrice(new BigDecimal("0.5"));

        TieredPricingTier outputTier = new TieredPricingTier();
        outputTier.setMinTokens(0L);
        outputTier.setMaxTokens(-1L);
        outputTier.setUnitPrice(new BigDecimal("0.6"));
        outputTier.setCacheReadPrice(new BigDecimal("0.3"));

        List<BillingDetailItem> items = TieredPricingCalculator.buildTextModelCostItems(
                2000, 2000,
                Collections.singletonList(inputTier),
                Collections.singletonList(outputTier),
                true, 0, 2000);

        // 输入 1 行 + 缓存读取 1 行（无"文本输出"未命中行）
        assertThat(items).hasSize(2);
        assertThat(items).filteredOn(item -> item.getFeeType().startsWith("文本输入")).hasSize(1);
        assertThat(items).filteredOn(item -> item.getFeeType().startsWith("缓存读取")).hasSize(1);
        assertThat(items).filteredOn(item -> item.getFeeType().startsWith("文本输出")).isEmpty();

        BigDecimal sum = items.stream()
                .map(BillingDetailItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expected = TieredPricingCalculator.calcTextModelCost(
                2000, 2000,
                Collections.singletonList(inputTier),
                Collections.singletonList(outputTier),
                true, 0, 2000);

        assertThat(sum).isEqualByComparingTo(expected);
        assertThat(sum).isEqualByComparingTo(new BigDecimal("1.600000"));
    }

    /**
     * 测试：语音模型明细 - 行数与calc一致
     * <p>
     * 输入 2000 tokens（分段累进跨两档 → 2 行）+ 输出 65 秒（跨三档 → 3 行）= 5 行，
     * sum(items.amount) 与 calcVoiceModelCost 一致。
     * </p>
     */
    @Test
    void buildVoiceModelCostItems_matchesCalcAndRowCount() {
        List<BillingDetailItem> items = TieredPricingCalculator.buildVoiceModelCostItems(
                2000, 65, buildTokenTiers(), buildVoiceOutputTiers(), true);

        assertThat(items).hasSize(5);
        assertThat(items).filteredOn(item -> item.getFeeType().startsWith("文本输入")).hasSize(2);
        assertThat(items).filteredOn(item -> item.getFeeType().startsWith("音频输出")).hasSize(3);
        // 音频输出按秒计价，usage 应带单位"s"
        assertThat(items).filteredOn(item -> item.getFeeType().startsWith("音频输出"))
                .allSatisfy(item -> assertThat(item.getUsage()).endsWith(" s"));

        BigDecimal sum = items.stream()
                .map(BillingDetailItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expected = TieredPricingCalculator.calcVoiceModelCost(2000, 65, buildTokenTiers(), buildVoiceOutputTiers(), true);

        assertThat(sum).isEqualByComparingTo(expected);
        assertThat(sum).isEqualByComparingTo(new BigDecimal("6.150000"));
    }

    /**
     * 测试：图片模型明细 - 分段累进 + 分辨率溢价
     * <p>
     * 输入 12000 tokens（跨三档 → 3 行）+ 输出 8000 tokens base（1 行）+
     * 分辨率系数 1.8 溢价行（1 行，unitPrice=null、coefficient=1.8）= 5 行。
     * sum(items.amount) 与 calcImageModelCost 一致（4.7 + 4.8×1.8 = 13.34）。
     * </p>
     */
    @Test
    void buildImageModelCostItems_matchesCalcAndPremiumRow() {
        List<BillingDetailItem> items = TieredPricingCalculator.buildImageModelCostItems(
                12000, 8000, 0L, 0L,
                null, 1L, "2K",
                null, buildTokenTiers(), buildSingleTier(),
                new BigDecimal("1.8"), true);

        // 输入 3 行 + 输出 1 行 + 分辨率溢价 1 行
        assertThat(items).hasSize(5);
        assertThat(items).filteredOn(item -> item.getFeeType().startsWith("文本输入")).hasSize(3);
        assertThat(items).filteredOn(item -> item.getFeeType().startsWith("图片输出") && !item.getFeeType().contains("溢价")).hasSize(1);
        assertThat(items).filteredOn(item -> item.getFeeType().startsWith("图片分辨率溢价")).hasSize(1);

        BillingDetailItem premium = items.stream()
                .filter(item -> item.getFeeType().startsWith("图片分辨率溢价"))
                .findFirst().orElseThrow();
        assertThat(premium.getSourceId()).isEqualTo("res-1");
        assertThat(premium.getUnitPrice()).isNull();
        assertThat(premium.getCoefficient()).isEqualByComparingTo(new BigDecimal("1.8"));
        // 溢价行金额 = base 输出金额 × (1.8-1) = 4.8×0.8 = 3.84
        assertThat(premium.getAmount()).isEqualByComparingTo(new BigDecimal("3.840000"));

        BigDecimal sum = items.stream()
                .map(BillingDetailItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expected = TieredPricingCalculator.calcImageModelCost(
                12000, 8000, buildTokenTiers(), buildSingleTier(), new BigDecimal("1.8"), true);

        assertThat(sum).isEqualByComparingTo(expected);
        assertThat(sum).isEqualByComparingTo(new BigDecimal("13.340000"));
    }

    /**
     * 测试：图片模型明细 - 按张计价模式
     * <p>
     * resolutionPricePerImage=0.08、outputImageCount=4 时输出仅打一行"图片输出按张"
     * （sourceId=res-?、usage=4 张、amount=0.32），不含 base 输出行与溢价行。
     * </p>
     */
    @Test
    void buildImageModelCostItems_perImageMode_singleOutputRow() {
        List<BillingDetailItem> items = TieredPricingCalculator.buildImageModelCostItems(
                1000, 1, 0L, 4L,
                new BigDecimal("0.08"), null, "2K",
                null, buildImageInputSingleTier(), buildImageOutputSingleTier(),
                BigDecimal.ONE, true);

        // 文本输入按张价模式的输入 1000 tokens 为 1 行 + 图片输出按张 1 行
        assertThat(items).hasSize(2);

        BillingDetailItem imageOutput = items.stream()
                .filter(item -> item.getFeeType().startsWith("图片输出按张"))
                .findFirst().orElseThrow();
        assertThat(imageOutput.getSourceId()).isEqualTo("res-?");
        assertThat(imageOutput.getUsage()).isEqualTo("4 张");
        assertThat(imageOutput.getUnitPrice()).isEqualByComparingTo(new BigDecimal("0.08"));
        assertThat(imageOutput.getCoefficient()).isEqualByComparingTo(BigDecimal.ONE);
        assertThat(imageOutput.getAmount()).isEqualByComparingTo(new BigDecimal("0.320000"));

        // 不生成"图片输出"base 行与"图片分辨率溢价"行
        assertThat(items).filteredOn(item -> item.getFeeType().startsWith("图片输出") && !item.getFeeType().contains("按张")).isEmpty();
        assertThat(items).filteredOn(item -> item.getFeeType().startsWith("图片分辨率溢价")).isEmpty();

        BigDecimal sum = items.stream()
                .map(BillingDetailItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expected = TieredPricingCalculator.calcImageModelCost(
                1000, 1, 4L, new BigDecimal("0.08"),
                buildImageInputSingleTier(), buildImageOutputSingleTier(),
                BigDecimal.ONE, true);

        assertThat(sum).isEqualByComparingTo(expected);
        assertThat(sum).isEqualByComparingTo(new BigDecimal("0.321000"));
    }

    /**
     * 测试：视频模型明细 - 时长系数 0.5 + 分辨率系数 2.0 级联
     * <p>
     * 输入 5000 tokens（跨两档 → 2 行）+ 视频输出 base（1 行）+
     * 时长溢价行（1 行，amount 为负：base×(0.5-1)）+
     * 分辨率溢价行（1 行，amount = base×0.5×(2-1)）= 5 行。
     * sum(items.amount) 与 calcVideoModelCost 一致（含负金额行求和）。
     * </p>
     */
    @Test
    void buildVideoModelCostItems_matchesCalcWithMultipliers() {
        List<BillingDetailItem> items = TieredPricingCalculator.buildVideoModelCostItems(
                5000, 3000, 120,
                buildTokenTiers(), buildSingleTier(),
                new BigDecimal("0.5"), 1L, 0, 120,
                new BigDecimal("2.0"), 2L, "1080p", true);

        assertThat(items).hasSize(5);
        assertThat(items).filteredOn(item -> item.getFeeType().startsWith("文本输入")).hasSize(2);
        assertThat(items).filteredOn(item -> item.getFeeType().startsWith("视频输出") && !item.getFeeType().contains("溢价")).hasSize(1);
        assertThat(items).filteredOn(item -> item.getFeeType().startsWith("视频时长溢价")).hasSize(1);
        assertThat(items).filteredOn(item -> item.getFeeType().startsWith("视频分辨率溢价")).hasSize(1);

        BillingDetailItem durationPremium = items.stream()
                .filter(item -> item.getFeeType().startsWith("视频时长溢价"))
                .findFirst().orElseThrow();
        assertThat(durationPremium.getSourceId()).isEqualTo("duration-1");
        assertThat(durationPremium.getUsage()).isNull();
        assertThat(durationPremium.getCoefficient()).isEqualByComparingTo(new BigDecimal("0.5"));
        // 时长系数 0.5 时溢价行金额为负：base×(0.5-1)
        assertThat(durationPremium.getAmount().signum()).isNegative();

        BillingDetailItem resolutionPremium = items.stream()
                .filter(item -> item.getFeeType().startsWith("视频分辨率溢价"))
                .findFirst().orElseThrow();
        assertThat(resolutionPremium.getSourceId()).isEqualTo("res-2");
        assertThat(resolutionPremium.getCoefficient()).isEqualByComparingTo(new BigDecimal("2.0"));

        BigDecimal sum = items.stream()
                .map(BillingDetailItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expected = TieredPricingCalculator.calcVideoModelCost(
                5000, 3000, 120, buildTokenTiers(), buildSingleTier(),
                new BigDecimal("0.5"), new BigDecimal("2.0"), true);

        assertThat(sum).isEqualByComparingTo(expected);
    }

    /**
     * 测试：视频模型明细 - 无非1系数时无溢价行
     * <p>
     * 时长系数与分辨率系数均为 1.0（或不传）时，仅生成输入 + 视频输出 base 行，
     * sum(items.amount) 与 calcVideoModelCost 一致。
     * </p>
     */
    @Test
    void buildVideoModelCostItems_noPremiums_baseOnly() {
        List<BillingDetailItem> items = TieredPricingCalculator.buildVideoModelCostItems(
                5000, 3000, 120,
                buildTokenTiers(), buildSingleTier(),
                BigDecimal.ONE, null, null, null,
                BigDecimal.ONE, null, null, true);

        assertThat(items).hasSize(3);
        assertThat(items).filteredOn(item -> item.getFeeType().startsWith("视频时长溢价")).isEmpty();
        assertThat(items).filteredOn(item -> item.getFeeType().startsWith("视频分辨率溢价")).isEmpty();

        BigDecimal sum = items.stream()
                .map(BillingDetailItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expected = TieredPricingCalculator.calcVideoModelCost(
                5000, 3000, 120, buildTokenTiers(), buildSingleTier(),
                BigDecimal.ONE, BigDecimal.ONE, true);

        assertThat(sum).isEqualByComparingTo(expected);
    }

    /**
     * 测试：向量模型明细 - 仅输入计费
     * <p>
     * 输入 2000 tokens 分段累进跨两档 → 2 行明细，前缀"向量输入"，
     * sum(items.amount) 与 calcEmbeddingModelCost 一致。
     * </p>
     */
    @Test
    void buildEmbeddingModelCostItems_matchesCalcAndRowCount() {
        List<BillingDetailItem> items = TieredPricingCalculator.buildEmbeddingModelCostItems(2000, buildTokenTiers(), true);

        assertThat(items).hasSize(2);
        assertThat(items).allSatisfy(item -> assertThat(item.getFeeType()).startsWith("向量输入"));

        BigDecimal sum = items.stream()
                .map(BillingDetailItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expected = TieredPricingCalculator.calcEmbeddingModelCost(2000, buildTokenTiers(), true);

        assertThat(sum).isEqualByComparingTo(expected);
        assertThat(sum).isEqualByComparingTo(expected.setScale(6, java.math.RoundingMode.HALF_UP));
    }
}
