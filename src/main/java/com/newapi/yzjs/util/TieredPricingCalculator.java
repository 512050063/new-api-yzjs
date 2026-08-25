package com.newapi.yzjs.util;

import com.newapi.yzjs.entity.TieredPricingDuration;
import com.newapi.yzjs.entity.TieredPricingResolution;
import com.newapi.yzjs.entity.TieredPricingTier;
import com.newapi.yzjs.entity.dto.BillingDetailItem;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * 阶梯计费计算工具类
 * <p>
 * 支持分段累进和全额阶梯两种计费模式，覆盖文本LLM、语音、图片生成、视频生成、向量模型五类场景。
 * 全程使用BigDecimal高精度计算，保留6位小数，四舍五入。
 * </p>
 * <p>
 * 设计原则：
 * <ul>
 *   <li>无状态工具类，所有方法均为静态方法，线程安全</li>
 *   <li>不依赖Spring容器，可独立单元测试</li>
 *   <li>防御式编程：null/空列表/零值均安全返回，不抛出异常</li>
 *   <li>区间规则：左闭右开 [min, max)，max=-1 表示无上限</li>
 * </ul>
 * </p>
 *
 * @author New API Team
 */
public class TieredPricingCalculator {

    /** 计算结果保留小数位数 */
    private static final int SCALE = 6;

    /** 舍入模式：四舍五入 */
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    /** MToken换算常量（1 MToken = 1,000,000 Token） */
    private static final BigDecimal MILLION = new BigDecimal("1000000");

    /** 无上限区间的最大值（代替-1用于计算） */
    private static final long UNLIMITED_MAX = 999999999L;

    /**
     * 私有构造函数，禁止实例化
     */
    private TieredPricingCalculator() {
    }

    /**
     * 通用分段累进阶梯计费计算
     * <p>
     * 类似个税计算方式：将总量拆分到每个阶梯区间，分别按区间单价计费，最后累加总和。
     * 例如：0~1k: 500元/M；1k~10k: 400元/M；＞10k: 300元/M
     * 12000 tokens = 1000*500/1000000 + 9000*400/1000000 + 2000*300/1000000 = 4.7元
     * </p>
     *
     * @param totalAmount    总量（Token数 或 时长秒数）
     * @param tiers          已按升序排列的阶梯列表
     * @param isTokenPricing 是否为Token计价（true=除以1000000换算MToken，false=直接按数量计价）
     * @return 阶梯总费用（元），保留6位小数
     */
    public static BigDecimal calcProgressiveTier(long totalAmount, List<TieredPricingTier> tiers, boolean isTokenPricing) {
        // 边界条件：总量<=0 或 阶梯列表为空，直接返回0
        if (totalAmount <= 0 || tiers == null || tiers.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalCost = BigDecimal.ZERO;
        long remaining = totalAmount;

        // 遍历每个阶梯区间，分段计算费用
        for (TieredPricingTier tier : tiers) {
            if (remaining <= 0) {
                break;
            }

            long minTokens = tier.getMinTokens() != null ? tier.getMinTokens() : 0L;
            long maxTokens = tier.getMaxTokens() != null ? tier.getMaxTokens() : 0L;
            BigDecimal unitPrice = tier.getUnitPrice();

            // 单价为空则跳过该档
            if (unitPrice == null) {
                continue;
            }

            // 处理无上限区间（max=-1 表示无穷大）
            long effectiveMax = (maxTokens == -1) ? UNLIMITED_MAX : maxTokens;
            // 当前区间可计费数量 = 剩余量 与 区间长度 的较小值
            long tierAmount = Math.min(remaining, effectiveMax - minTokens);

            if (tierAmount > 0) {
                BigDecimal tierCost = calculateTierCost(tierAmount, unitPrice, isTokenPricing);
                totalCost = totalCost.add(tierCost);
                remaining -= tierAmount;
            }
        }

        return totalCost.setScale(SCALE, ROUNDING_MODE);
    }

    /**
     * 通用全额阶梯计费计算
     * <p>
     * 按量打包优惠模式：总数量落在哪个区间，全部统一使用该区间单价。
     * 例如：0~1k: 500元/M；1k~10k: 400元/M；＞10k: 300元/M
     * 12000 tokens 落在＞10k区间，全额按300元/M计算 = 3.6元
     * </p>
     *
     * @param totalAmount    总量（Token数 或 时长秒数）
     * @param tiers          已按升序排列的阶梯列表
     * @param isTokenPricing 是否为Token计价（true=除以1000000换算MToken，false=直接按数量计价）
     * @return 阶梯总费用（元），保留6位小数
     */
    public static BigDecimal calcFlatTier(long totalAmount, List<TieredPricingTier> tiers, boolean isTokenPricing) {
        // 边界条件：总量<=0 或 阶梯列表为空，直接返回0
        if (totalAmount <= 0 || tiers == null || tiers.isEmpty()) {
            return BigDecimal.ZERO;
        }

        TieredPricingTier matchedTier = null;

        // 遍历阶梯列表，找到总量命中的区间
        for (TieredPricingTier tier : tiers) {
            long minTokens = tier.getMinTokens() != null ? tier.getMinTokens() : 0L;
            long maxTokens = tier.getMaxTokens() != null ? tier.getMaxTokens() : 0L;
            long effectiveMax = (maxTokens == -1) ? UNLIMITED_MAX : maxTokens;

            // 区间判断：左闭右开 [min, max)，无上限区间直接匹配
            if (totalAmount >= minTokens && (maxTokens == -1 || totalAmount < effectiveMax)) {
                matchedTier = tier;
                break;
            }
        }

        // 未找到匹配区间 或 单价为空，返回0
        if (matchedTier == null || matchedTier.getUnitPrice() == null) {
            return BigDecimal.ZERO;
        }

        return calculateTierCost(totalAmount, matchedTier.getUnitPrice(), isTokenPricing)
                .setScale(SCALE, ROUNDING_MODE);
    }

    /**
     * 通用分段累进阶梯计费计算（支持自定义价格提取）
     *
     * @param totalAmount    总量
     * @param tiers          已按升序排列的阶梯列表
     * @param isTokenPricing 是否为Token计价
     * @param priceExtractor 从 tier 中提取价格的函数（如 TieredPricingTier::getUnitPrice / getCacheWritePrice）
     * @return 阶梯总费用（元），保留6位小数
     */
    public static BigDecimal calcProgressiveTier(long totalAmount, List<TieredPricingTier> tiers,
                                                  boolean isTokenPricing,
                                                  Function<TieredPricingTier, BigDecimal> priceExtractor) {
        if (totalAmount <= 0 || tiers == null || tiers.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalCost = BigDecimal.ZERO;
        long remaining = totalAmount;

        for (TieredPricingTier tier : tiers) {
            if (remaining <= 0) break;

            long minTokens = tier.getMinTokens() != null ? tier.getMinTokens() : 0L;
            long maxTokens = tier.getMaxTokens() != null ? tier.getMaxTokens() : 0L;
            BigDecimal price = priceExtractor.apply(tier);
            if (price == null) continue;

            long effectiveMax = (maxTokens == -1) ? UNLIMITED_MAX : maxTokens;
            long tierAmount = Math.min(remaining, effectiveMax - minTokens);

            if (tierAmount > 0) {
                totalCost = totalCost.add(calculateTierCost(tierAmount, price, isTokenPricing));
                remaining -= tierAmount;
            }
        }

        return totalCost.setScale(SCALE, ROUNDING_MODE);
    }

    /**
     * 通用全额阶梯计费计算（支持自定义价格提取）
     */
    public static BigDecimal calcFlatTier(long totalAmount, List<TieredPricingTier> tiers,
                                           boolean isTokenPricing,
                                           Function<TieredPricingTier, BigDecimal> priceExtractor) {
        if (totalAmount <= 0 || tiers == null || tiers.isEmpty()) {
            return BigDecimal.ZERO;
        }

        for (TieredPricingTier tier : tiers) {
            long minTokens = tier.getMinTokens() != null ? tier.getMinTokens() : 0L;
            long maxTokens = tier.getMaxTokens() != null ? tier.getMaxTokens() : 0L;
            long effectiveMax = (maxTokens == -1) ? UNLIMITED_MAX : maxTokens;

            if (totalAmount >= minTokens && (maxTokens == -1 || totalAmount < effectiveMax)) {
                BigDecimal price = priceExtractor.apply(tier);
                if (price == null) return BigDecimal.ZERO;
                return calculateTierCost(totalAmount, price, isTokenPricing).setScale(SCALE, ROUNDING_MODE);
            }
        }

        return BigDecimal.ZERO;
    }

    /**
     * Token分段累进计费（便捷方法）
     * <p>
     * 自动除以1000000换算为MToken单价计算。
     * </p>
     *
     * @param tokens Token数量
     * @param tiers  阶梯列表（单价单位：元/MToken）
     * @return 总费用（元）
     */
    public static BigDecimal calcTokenProgressive(long tokens, List<TieredPricingTier> tiers) {
        return calcProgressiveTier(tokens, tiers, true);
    }

    /**
     * Token全额阶梯计费（便捷方法）
     * <p>
     * 自动除以1000000换算为MToken单价计算。
     * </p>
     *
     * @param tokens Token数量
     * @param tiers  阶梯列表（单价单位：元/MToken）
     * @return 总费用（元）
     */
    public static BigDecimal calcTokenFlat(long tokens, List<TieredPricingTier> tiers) {
        return calcFlatTier(tokens, tiers, true);
    }

    /**
     * 时长分段累进溢价系数计算
     * <p>
     * 视频时长阶梯作为溢价系数使用，采用加权平均方式计算综合溢价系数。
     * 算法：（各区间秒数 × 对应系数）之和 ÷ 总秒数
     * </p>
     * <p>
     * 注意：此方法返回的是溢价系数（乘数），不是费用。
     * </p>
     *
     * @param seconds   总时长（秒）
     * @param durations 时长阶梯列表（priceMultiplier 为溢价系数）
     * @return 加权平均溢价系数，默认返回1.0（不溢价）
     */
    public static BigDecimal calcDurationProgressive(int seconds, List<TieredPricingDuration> durations) {
        // 边界条件：时长<=0 或 列表为空，返回1.0（不溢价）
        if (seconds <= 0 || durations == null || durations.isEmpty()) {
            return BigDecimal.ONE;
        }

        BigDecimal totalMultiplier = BigDecimal.ZERO;
        int remaining = seconds;

        // 遍历每个时长区间，计算加权系数总和
        for (TieredPricingDuration duration : durations) {
            if (remaining <= 0) {
                break;
            }

            int minSeconds = duration.getMinSeconds() != null ? duration.getMinSeconds() : 0;
            int maxSeconds = duration.getMaxSeconds() != null ? duration.getMaxSeconds() : 0;
            BigDecimal priceMultiplier = duration.getPriceMultiplier();

            // 系数为空则跳过
            if (priceMultiplier == null) {
                continue;
            }

            // 处理无上限区间
            int effectiveMax = (maxSeconds == -1) ? (int) UNLIMITED_MAX : maxSeconds;
            int tierSeconds = Math.min(remaining, effectiveMax - minSeconds);

            if (tierSeconds > 0) {
                // 加权累计：系数 × 秒数
                BigDecimal tierContribution = priceMultiplier.multiply(BigDecimal.valueOf(tierSeconds));
                totalMultiplier = totalMultiplier.add(tierContribution);
                remaining -= tierSeconds;
            }
        }

        // 所有档位都无效，返回1.0
        if (totalMultiplier.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ONE;
        }

        // 加权平均 = 总加权和 ÷ 总秒数
        return totalMultiplier.divide(BigDecimal.valueOf(seconds), SCALE, ROUNDING_MODE);
    }

    /**
     * 时长全额阶梯溢价系数计算
     * <p>
     * 找到总时长命中的区间，直接返回该区间的溢价系数。
     * </p>
     *
     * @param seconds   总时长（秒）
     * @param durations 时长阶梯列表
     * @return 匹配的溢价系数，未找到则返回1.0（不溢价）
     */
    public static BigDecimal calcDurationFlat(int seconds, List<TieredPricingDuration> durations) {
        // 边界条件：时长<=0 或 列表为空，返回1.0
        if (seconds <= 0 || durations == null || durations.isEmpty()) {
            return BigDecimal.ONE;
        }

        // 遍历查找命中的时长区间
        for (TieredPricingDuration duration : durations) {
            int minSeconds = duration.getMinSeconds() != null ? duration.getMinSeconds() : 0;
            int maxSeconds = duration.getMaxSeconds() != null ? duration.getMaxSeconds() : 0;
            int effectiveMax = (maxSeconds == -1) ? (int) UNLIMITED_MAX : maxSeconds;

            // 区间判断：左闭右开 [min, max)
            if (seconds >= minSeconds && (maxSeconds == -1 || seconds < effectiveMax)) {
                BigDecimal multiplier = duration.getPriceMultiplier();
                return multiplier != null ? multiplier : BigDecimal.ONE;
            }
        }

        // 未找到匹配区间，返回1.0
        return BigDecimal.ONE;
    }

    /**
     * 根据分辨率查找溢价系数
     * <p>
     * 精确匹配宽高，找到则返回对应档位的溢价系数；找不到返回1.0（原价）。
     * </p>
     *
     * @param width       宽度像素
     * @param height      高度像素
     * @param resolutions 分辨率档位列表
     * @return 溢价系数，默认1.0
     */
    public static BigDecimal findResolutionMultiplier(int width, int height, List<TieredPricingResolution> resolutions) {
        // 边界条件：列表为空，返回1.0
        if (resolutions == null || resolutions.isEmpty()) {
            return BigDecimal.ONE;
        }

        // 遍历查找精确匹配的分辨率
        for (TieredPricingResolution resolution : resolutions) {
            Integer resWidth = resolution.getWidth();
            Integer resHeight = resolution.getHeight();

            // 宽高都匹配则返回对应系数
            if (resWidth != null && resHeight != null
                    && resWidth == width && resHeight == height) {
                BigDecimal multiplier = resolution.getPriceMultiplier();
                return multiplier != null ? multiplier : BigDecimal.ONE;
            }
        }

        // 未找到匹配，返回1.0（原价）
        return BigDecimal.ONE;
    }

    /**
     * 文本LLM模型计费
     * <p>
     * 计算公式：总费用 = 输入Token费用 + 输出Token费用
     * </p>
     *
     * @param inputTokens  输入Token数量
     * @param outputTokens 输出Token数量
     * @param inputTiers   输入Token阶梯配置
     * @param outputTiers  输出Token阶梯配置
     * @param isProgressive 是否使用分段累进模式（true=累进，false=全额）
     * @return 总费用（元）
     */
    public static BigDecimal calcTextModelCost(long inputTokens, long outputTokens,
                                               List<TieredPricingTier> inputTiers,
                                               List<TieredPricingTier> outputTiers,
                                               boolean isProgressive) {
        // 计算输入Token费用
        BigDecimal inputCost = isProgressive
                ? calcTokenProgressive(inputTokens, inputTiers)
                : calcTokenFlat(inputTokens, inputTiers);

        // 计算输出Token费用
        BigDecimal outputCost = isProgressive
                ? calcTokenProgressive(outputTokens, outputTiers)
                : calcTokenFlat(outputTokens, outputTiers);

        return inputCost.add(outputCost).setScale(SCALE, ROUNDING_MODE);
    }

    /**
     * 文本LLM模型计费（带缓存命中计费）
     * <p>
     * 计费公式：
     * <ul>
     *   <li>输入费用 = 输入Token基础价（按 inputTiers 阶梯）</li>
     *   <li>输出费用 = 输出Token基础价（按 outputTiers 阶梯）</li>
     *   <li>缓存命中（cacheReadTokens ≥ 输出Token数时）：
     *       命中部分使用 cacheReadPrice（缓存读取价格），未命中部分按基础输出价</li>
     *   <li>缓存写入（cacheWriteTokens 累计到对应阶梯时）：写入部分使用 cacheWritePrice</li>
     * </ul>
     * 缓存写入/读取价格未配置（null）的档位，该部分费用为0，不影响主计费。
     * </p>
     *
     * @param inputTokens        输入Token数量
     * @param outputTokens       输出Token数量
     * @param inputTiers         输入Token阶梯配置
     * @param outputTiers        输出Token阶梯配置
     * @param isProgressive      是否使用分段累进模式
     * @param cacheWriteTokens   缓存写入Token数（可为null/0）
     * @param cacheReadTokens    缓存读取Token数（可为null/0）
     * @return 总费用（元）
     */
    public static BigDecimal calcTextModelCost(long inputTokens, long outputTokens,
                                               List<TieredPricingTier> inputTiers,
                                               List<TieredPricingTier> outputTiers,
                                               boolean isProgressive,
                                               long cacheWriteTokens, long cacheReadTokens) {
        // 输入费用（不变）
        BigDecimal inputCost;
        long effectiveRead = Math.max(cacheReadTokens, 0L);
        if (effectiveRead > 0 && inputTokens > 0) {
            long hitTokens = Math.min(effectiveRead, inputTokens);
            long missTokens = inputTokens - hitTokens;
            BigDecimal missCost = isProgressive
                    ? calcTokenProgressive(missTokens, inputTiers)
                    : calcTokenFlat(missTokens, inputTiers);
            BigDecimal hitCost = isProgressive
                    ? calcTokenProgressive(hitTokens, inputTiers, TieredPricingTier::getCacheReadPrice)
                    : calcTokenFlat(hitTokens, inputTiers, TieredPricingTier::getCacheReadPrice);
            inputCost = missCost.add(hitCost);
        }else{
            inputCost = isProgressive
                    ? calcTokenProgressive(inputTokens, inputTiers)
                    : calcTokenFlat(inputTokens, inputTiers);
        }

        // 输出费用：缓存读取命中部分用缓存读取价，未命中部分用基础输出价
        BigDecimal outputCost;
        outputCost = isProgressive
                ? calcTokenProgressive(outputTokens, outputTiers)
                : calcTokenFlat(outputTokens, outputTiers);

        // 缓存写入费用（按 cacheWriteTokens 计算，写入价按 outputTiers 阶梯）
        BigDecimal cacheWriteCost = BigDecimal.ZERO;
        long effectiveWrite = Math.max(cacheWriteTokens, 0L);
        if (effectiveWrite > 0) {
            cacheWriteCost = isProgressive
                    ? calcTokenProgressive(effectiveWrite, outputTiers, TieredPricingTier::getCacheWritePrice)
                    : calcTokenFlat(effectiveWrite, outputTiers, TieredPricingTier::getCacheWritePrice);
        }

        return inputCost.add(outputCost).add(cacheWriteCost).setScale(SCALE, ROUNDING_MODE);
    }

    /**
     * Token分段累进计费（自定义价格提取）
     */
    public static BigDecimal calcTokenProgressive(long tokens, List<TieredPricingTier> tiers,
                                                   Function<TieredPricingTier, BigDecimal> priceExtractor) {
        return calcProgressiveTier(tokens, tiers, true, priceExtractor);
    }

    /**
     * Token全额阶梯计费（自定义价格提取）
     */
    public static BigDecimal calcTokenFlat(long tokens, List<TieredPricingTier> tiers,
                                            Function<TieredPricingTier, BigDecimal> priceExtractor) {
        return calcFlatTier(tokens, tiers, true, priceExtractor);
    }

    /**
     * 语音模型计费（TTS文字转语音）
     * <p>
     * 计算公式：总费用 = 输入Token费用 + 输出时长费用
     * 输出按秒阶梯计价（voiceOutputTiers的unitPrice单位：元/秒）
     * </p>
     *
     * @param inputTokens       输入Token数量
     * @param outputSeconds     输出音频时长（秒）
     * @param inputTiers        输入Token阶梯配置
     * @param voiceOutputTiers  语音输出时长阶梯配置（单价单位：元/秒）
     * @param isProgressive     是否使用分段累进模式
     * @return 总费用（元）
     */
    public static BigDecimal calcVoiceModelCost(long inputTokens, int outputSeconds,
                                                List<TieredPricingTier> inputTiers,
                                                List<TieredPricingTier> voiceOutputTiers,
                                                boolean isProgressive) {
        // 计算输入Token费用
        BigDecimal inputCost = isProgressive
                ? calcTokenProgressive(inputTokens, inputTiers)
                : calcTokenFlat(inputTokens, inputTiers);

        // 计算输出时长费用（按秒计价，不按Token换算）
        BigDecimal outputCost = isProgressive
                ? calcProgressiveTier(outputSeconds, voiceOutputTiers, false)
                : calcFlatTier(outputSeconds, voiceOutputTiers, false);

        return inputCost.add(outputCost).setScale(SCALE, ROUNDING_MODE);
    }

    /**
     * 图片生成模型计费（文生图、图生图）
     * <p>
     * 计算公式：总费用 = 输入Token费用 + 输出Token基础价 × 分辨率溢价系数
     * </p>
     *
     * @param inputTokens           输入Token数量
     * @param outputTokens          输出Token数量
     * @param inputTiers            输入Token阶梯配置
     * @param outputTiers           输出Token阶梯配置
     * @param resolutionMultiplier  分辨率溢价系数（null则默认1.0）
     * @param isProgressive         是否使用分段累进模式
     * @return 总费用（元）
     * @deprecated 请使用 {@link #calcImageModelCost(long, long, long, BigDecimal, List, List, BigDecimal, boolean)}
     */
    @Deprecated(forRemoval = false, since = "2026-07-31")
    public static BigDecimal calcImageModelCost(long inputTokens, long outputTokens,
                                                List<TieredPricingTier> inputTiers,
                                                List<TieredPricingTier> outputTiers,
                                                BigDecimal resolutionMultiplier,
                                                boolean isProgressive) {
        return calcImageModelCost(inputTokens, outputTokens, 0L, null,
                inputTiers, outputTiers, resolutionMultiplier, isProgressive);
    }

    /**
     * 图片生成模型计费（文生图、图生图）——支持按张价
     * <p>
     * 计算逻辑：
     * <ol>
     *   <li>计算 inputCost（按Token阶梯）</li>
     *   <li>计算 tokenBasedOutputCost（按Token阶梯 × 分辨率溢价系数）</li>
     *   <li>如果 resolutionPricePerImage != null 且 outputImageCount > 0：
     *       finalOutputCost = 按张价；否则 finalOutputCost = tokenBasedOutputCost</li>
     *   <li>返回 inputCost + finalOutputCost</li>
     * </ol>
     * </p>
     *
     * @param inputTokens           输入Token数量
     * @param outputTokens          输出Token数量
     * @param outputImageCount      输出图片张数
     * @param resolutionPricePerImage  按张计费的单张价格（元/张），为null则按Token计费
     * @param inputTiers            输入Token阶梯配置
     * @param outputTiers           输出Token阶梯配置
     * @param resolutionMultiplier  分辨率溢价系数（null则默认1.0）
     * @param isProgressive         是否使用分段累进模式
     * @return 总费用（元）
     */
    public static BigDecimal calcImageModelCost(long inputTokens, long outputTokens, long outputImageCount,
                                                BigDecimal resolutionPricePerImage,
                                                List<TieredPricingTier> inputTiers,
                                                List<TieredPricingTier> outputTiers,
                                                BigDecimal resolutionMultiplier,
                                                boolean isProgressive) {
        BigDecimal inputCost = isProgressive
                ? calcTokenProgressive(inputTokens, inputTiers)
                : calcTokenFlat(inputTokens, inputTiers);

        BigDecimal tokenBasedOutputCost = isProgressive
                ? calcTokenProgressive(outputTokens, outputTiers)
                : calcTokenFlat(outputTokens, outputTiers);
        BigDecimal multiplier = resolutionMultiplier != null ? resolutionMultiplier : BigDecimal.ONE;
        tokenBasedOutputCost = tokenBasedOutputCost.multiply(multiplier);

        BigDecimal finalOutputCost;
        if (resolutionPricePerImage != null && outputImageCount > 0) {
            finalOutputCost = calcImagePerImageCost(outputImageCount, resolutionPricePerImage);
        } else {
            finalOutputCost = tokenBasedOutputCost;
        }

        return inputCost.add(finalOutputCost).setScale(SCALE, ROUNDING_MODE);
    }

    /**
     * 视频生成模型计费（文生视频、图生视频）
     * <p>
     * 三重叠加计费公式：总费用 = 输入Token费用 + 输出Token基础价 × 时长阶梯系数 × 分辨率系数
     * </p>
     *
     * @param inputTokens           输入Token数量
     * @param outputTokens          输出Token数量
     * @param videoSeconds          视频时长（秒）
     * @param inputTiers            输入Token阶梯配置
     * @param outputTiers           输出Token阶梯配置
     * @param durationMultiplier    时长阶梯溢价系数（null则默认1.0）
     * @param resolutionMultiplier  分辨率溢价系数（null则默认1.0）
     * @param isProgressive         是否使用分段累进模式
     * @return 总费用（元）
     */
    public static BigDecimal calcVideoModelCost(long inputTokens, long outputTokens, int videoSeconds,
                                                List<TieredPricingTier> inputTiers,
                                                List<TieredPricingTier> outputTiers,
                                                BigDecimal durationMultiplier,
                                                BigDecimal resolutionMultiplier,
                                                boolean isProgressive) {
        // 计算输入Token费用
        BigDecimal inputCost = isProgressive
                ? calcTokenProgressive(inputTokens, inputTiers)
                : calcTokenFlat(inputTokens, inputTiers);

        // 计算输出Token基础价
        BigDecimal outputBaseCost = isProgressive
                ? calcTokenProgressive(outputTokens, outputTiers)
                : calcTokenFlat(outputTokens, outputTiers);

        // 叠加时长系数 × 分辨率系数（乘法叠加）
        BigDecimal durMultiplier = durationMultiplier != null ? durationMultiplier : BigDecimal.ONE;
        BigDecimal resMultiplier = resolutionMultiplier != null ? resolutionMultiplier : BigDecimal.ONE;
        BigDecimal outputCost = outputBaseCost.multiply(durMultiplier).multiply(resMultiplier);

        return inputCost.add(outputCost).setScale(SCALE, ROUNDING_MODE);
    }

    /**
     * 向量模型计费（Embedding）
     * <p>
     * 向量模型仅有输入计费，无输出计费。
     * 计算公式：总费用 = 输入Token费用
     * </p>
     *
     * @param inputTokens   输入Token数量
     * @param inputTiers    输入Token阶梯配置
     * @param isProgressive 是否使用分段累进模式
     * @return 总费用（元）
     */
    public static BigDecimal calcEmbeddingModelCost(long inputTokens,
                                                    List<TieredPricingTier> inputTiers,
                                                    boolean isProgressive) {
        return isProgressive
                ? calcTokenProgressive(inputTokens, inputTiers)
                : calcTokenFlat(inputTokens, inputTiers);
    }

    /**
     * 按张计算图片生成费用
     * <p>
     * 公式：总费用 = 图片张数 × 单张价格
     * </p>
     *
     * @param imageCount     图片张数
     * @param pricePerImage  单张图片价格（元/张）
     * @return 总费用（元），保留6位小数
     */
    public static BigDecimal calcImagePerImageCost(long imageCount, BigDecimal pricePerImage) {
        if (imageCount <= 0 || pricePerImage == null) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(imageCount)
                .multiply(pricePerImage)
                .setScale(SCALE, ROUNDING_MODE);
    }

    /**
     * 按件（张/个）分段累进计费
     * <p>
     * 便捷方法：直接按数量累进，不按Token换算。
     * </p>
     *
     * @param count 总数量（张/个）
     * @param tiers 阶梯列表（单价单位：元/件）
     * @return 总费用（元）
     */
    public static BigDecimal calcPerItemProgressive(long count, List<TieredPricingTier> tiers) {
        return calcProgressiveTier(count, tiers, false);
    }

    /**
     * 按件（张/个）全额阶梯计费
     * <p>
     * 便捷方法：直接按数量全额，不按Token换算。
     * </p>
     *
     * @param count 总数量（张/个）
     * @param tiers 阶梯列表（单价单位：元/件）
     * @return 总费用（元）
     */
    public static BigDecimal calcPerItemFlat(long count, List<TieredPricingTier> tiers) {
        return calcFlatTier(count, tiers, false);
    }

    /**
     * 计算单阶梯区间的费用（私有辅助方法）
     *
     * @param amount         数量（Token数 或 秒数）
     * @param unitPrice      单价
     * @param isTokenPricing 是否为Token计价（true=除以1000000，false=直接相乘）
     * @return 该区间的费用
     */
    private static BigDecimal calculateTierCost(long amount, BigDecimal unitPrice, boolean isTokenPricing) {
        BigDecimal amountBD = BigDecimal.valueOf(amount);
        if (isTokenPricing) {
            // Token计价：先换算成MToken，再乘以单价
            return amountBD.divide(MILLION, SCALE, ROUNDING_MODE).multiply(unitPrice);
        } else {
            // 非Token计价（如时长）：直接数量 × 单价
            return amountBD.multiply(unitPrice);
        }
    }

    // ==================== 逐行计费明细生成 ====================

    /**
     * 生成分段累进阶梯的逐行计费明细
     * <p>
     * 与 {@link #calcProgressiveTier(long, List, boolean, Function)} 分档逻辑完全一致，
     * 每个生效档位生成一行明细，amount 保持原始值不 setScale。
     * </p>
     *
     * @param totalAmount    总量
     * @param tiers          已按升序排列的阶梯列表
     * @param isTokenPricing 是否为Token计价
     * @param feeTypePrefix  费用类型前缀
     * @param unit           单位（token=Token计价；s/张=非Token计价）
     * @param priceExtractor 从 tier 中提取价格的函数
     * @return 逐行计费明细列表
     */
    public static List<BillingDetailItem> buildTierItemsProgressive(long totalAmount, List<TieredPricingTier> tiers,
                                                                    boolean isTokenPricing, String feeTypePrefix,
                                                                    String unit,
                                                                    Function<TieredPricingTier, BigDecimal> priceExtractor) {
        if (totalAmount <= 0 || tiers == null || tiers.isEmpty()) {
            return Collections.emptyList();
        }

        List<BillingDetailItem> items = new ArrayList<>();
        long remaining = totalAmount;

        for (TieredPricingTier tier : tiers) {
            if (remaining <= 0) {
                break;
            }

            long minTokens = tier.getMinTokens() != null ? tier.getMinTokens() : 0L;
            long maxTokens = tier.getMaxTokens() != null ? tier.getMaxTokens() : 0L;
            BigDecimal price = priceExtractor.apply(tier);
            if (price == null) {
                continue;
            }

            long effectiveMax = (maxTokens == -1) ? UNLIMITED_MAX : maxTokens;
            long tierAmount = Math.min(remaining, effectiveMax - minTokens);

            if (tierAmount > 0) {
                BigDecimal amount = calculateTierCost(tierAmount, price, isTokenPricing);
                items.add(buildTierItem(tier, feeTypePrefix, minTokens, maxTokens, tierAmount,
                        minTokens + tierAmount, unit, isTokenPricing, price, amount));
                remaining -= tierAmount;
            }
        }

        return items;
    }

    /**
     * 生成全额阶梯的逐行计费明细
     * <p>
     * 与 {@link #calcFlatTier(long, List, boolean, Function)} 匹配逻辑完全一致，
     * 找到总量命中的档位仅生成一行明细（amount 保持原始值不 setScale）。
     * </p>
     *
     * @param totalAmount    总量
     * @param tiers          已按升序排列的阶梯列表
     * @param isTokenPricing 是否为Token计价
     * @param feeTypePrefix  费用类型前缀
     * @param unit           单位（token=Token计价；s/张=非Token计价）
     * @param priceExtractor 从 tier 中提取价格的函数
     * @return 逐行计费明细列表
     */
    public static List<BillingDetailItem> buildTierItemsFlat(long totalAmount, List<TieredPricingTier> tiers,
                                                             boolean isTokenPricing, String feeTypePrefix,
                                                             String unit,
                                                             Function<TieredPricingTier, BigDecimal> priceExtractor) {
        if (totalAmount <= 0 || tiers == null || tiers.isEmpty()) {
            return Collections.emptyList();
        }

        for (TieredPricingTier tier : tiers) {
            long minTokens = tier.getMinTokens() != null ? tier.getMinTokens() : 0L;
            long maxTokens = tier.getMaxTokens() != null ? tier.getMaxTokens() : 0L;
            long effectiveMax = (maxTokens == -1) ? UNLIMITED_MAX : maxTokens;

            if (totalAmount >= minTokens && (maxTokens == -1 || totalAmount < effectiveMax)) {
                BigDecimal price = priceExtractor.apply(tier);
                if (price == null) {
                    return Collections.emptyList();
                }
                BigDecimal amount = calculateTierCost(totalAmount, price, isTokenPricing);
                List<BillingDetailItem> items = new ArrayList<>();
                // 全额模式统一使用该档单价，标签上限取 maxTokens
                items.add(buildTierItem(tier, feeTypePrefix, minTokens, maxTokens, totalAmount,
                        maxTokens, unit, isTokenPricing, price, amount));
                return items;
            }
        }

        return Collections.emptyList();
    }

    /**
     * 文本LLM模型逐行计费明细（带缓存命中计费）
     * <p>
     * 与 {@link #calcTextModelCost(long, long, List, List, boolean, long, long)} 语义一致，
     * 输入打"文本输入"行；输出按 缓存读取(cacheRead) 命中拆分"文本输出"/"缓存读取"行；
     * 缓存写入(cacheWrite)>0 时追加"缓存写入"行（复用 outputTiers 结构）。
     * </p>
     */
    public static List<BillingDetailItem> buildTextModelCostItems(long inputTokens, long outputTokens,
                                                                  List<TieredPricingTier> inputTiers,
                                                                  List<TieredPricingTier> outputTiers,
                                                                  boolean isProgressive,
                                                                  long cacheWriteTokens, long cacheReadTokens) {
        List<BillingDetailItem> items = new ArrayList<>();
        // 文本输入：缓存命中部分用缓存读取价，未命中部分用基础输出价
        long effectiveRead = Math.max(cacheReadTokens, 0L);
        if (effectiveRead > 0 && inputTokens > 0) {
            long hitTokens = Math.min(effectiveRead, inputTokens);
            long missTokens = inputTokens - hitTokens;
            items.addAll(isProgressive
                    ? buildTierItemsProgressive(missTokens, inputTiers, true, "文本输入", "token", TieredPricingTier::getUnitPrice)
                    : buildTierItemsFlat(missTokens, inputTiers, true, "文本输入", "token", TieredPricingTier::getUnitPrice));
            items.addAll(isProgressive
                    ? buildTierItemsProgressive(hitTokens, inputTiers, true, "缓存读取", "token", TieredPricingTier::getCacheReadPrice)
                    : buildTierItemsFlat(hitTokens, inputTiers, true, "缓存读取", "token", TieredPricingTier::getCacheReadPrice));
        } else {
            items.addAll(isProgressive
                    ? buildTierItemsProgressive(inputTokens, inputTiers, true, "文本输入", "token", TieredPricingTier::getUnitPrice)
                    : buildTierItemsFlat(inputTokens, inputTiers, true, "文本输入", "token", TieredPricingTier::getUnitPrice));
        }

        // 文本输出（基础价）
        items.addAll(isProgressive
                ? buildTierItemsProgressive(outputTokens, outputTiers, true, "文本输出", "token", TieredPricingTier::getUnitPrice)
                : buildTierItemsFlat(outputTokens, outputTiers, true, "文本输出", "token", TieredPricingTier::getUnitPrice));

        // 缓存写入（复用 outputTiers 结构，cacheWritePrice 提取）
        long effectiveWrite = Math.max(cacheWriteTokens, 0L);
        if (effectiveWrite > 0) {
            items.addAll(isProgressive
                    ? buildTierItemsProgressive(effectiveWrite, outputTiers, true, "缓存写入", "token", TieredPricingTier::getCacheWritePrice)
                    : buildTierItemsFlat(effectiveWrite, outputTiers, true, "缓存写入", "token", TieredPricingTier::getCacheWritePrice));
        }

        return items;
    }

    /**
     * 语音模型（TTS）逐行计费明细
     * <p>
     * 与 {@link #calcVoiceModelCost(long, int, List, List, boolean)} 语义一致：
     * 输入打"文本输入"行（token 计价），输出秒打"音频输出"行（按 s 计价，不按Token换算）。
     * </p>
     */
    public static List<BillingDetailItem> buildVoiceModelCostItems(long inputTokens, int outputSeconds,
                                                                   List<TieredPricingTier> inputTiers,
                                                                   List<TieredPricingTier> voiceOutputTiers,
                                                                   boolean isProgressive) {
        List<BillingDetailItem> items = new ArrayList<>();

        // 文本输入（Token计价）
        items.addAll(isProgressive
                ? buildTierItemsProgressive(inputTokens, inputTiers, true, "文本输入", "token", TieredPricingTier::getUnitPrice)
                : buildTierItemsFlat(inputTokens, inputTiers, true, "文本输入", "token", TieredPricingTier::getUnitPrice));

        // 音频输出（按秒计价，不按Token换算）
        items.addAll(isProgressive
                ? buildTierItemsProgressive(outputSeconds, voiceOutputTiers, false, "音频输出", "s", TieredPricingTier::getUnitPrice)
                : buildTierItemsFlat(outputSeconds, voiceOutputTiers, false, "音频输出", "s", TieredPricingTier::getUnitPrice));

        return items;
    }

    /**
     * 图片生成模型逐行计费明细（文生图、图生图）
     * <p>
     * 与 {@link #calcImageModelCost(long, long, long, BigDecimal, List, List, BigDecimal, boolean)} 语义一致：
     * <ul>
     *   <li>先按张打"图片输入"行（inputImageCount>0 且有 imageInputTiers 时）</li>
     *   <li>再打"文本输入"行（token 计价）</li>
     *   <li>输出部分：resolutionPricePerImage!=null 且 outputImageCount>0 时仅打一行"图片输出按张"；
     *       否则打"图片输出"base 行，resolutionMultiplier!=1 时追加"图片分辨率溢价"行</li>
     * </ul>
     * 按张模式不含 base 输出行与溢价行。
     * </p>
     */
    public static List<BillingDetailItem> buildImageModelCostItems(long inputTokens, long outputTokens,
                                                                   long inputImageCount, long outputImageCount,
                                                                   BigDecimal resolutionPricePerImage,
                                                                   Long resolutionId, String resolutionTierName,
                                                                   List<TieredPricingTier> imageInputTiers,
                                                                   List<TieredPricingTier> inputTiers,
                                                                   List<TieredPricingTier> outputTiers,
                                                                   BigDecimal resolutionMultiplier,
                                                                   boolean isProgressive) {
        List<BillingDetailItem> items = new ArrayList<>();

        // 图片输入按张计价（不按Token换算）
        if (inputImageCount > 0 && imageInputTiers != null && !imageInputTiers.isEmpty()) {
            items.addAll(isProgressive
                    ? buildTierItemsProgressive(inputImageCount, imageInputTiers, false, "图片输入", "张", TieredPricingTier::getUnitPrice)
                    : buildTierItemsFlat(inputImageCount, imageInputTiers, false, "图片输入", "张", TieredPricingTier::getUnitPrice));
        }

        // 文本输入
        items.addAll(isProgressive
                ? buildTierItemsProgressive(inputTokens, inputTiers, true, "文本输入", "token", TieredPricingTier::getUnitPrice)
                : buildTierItemsFlat(inputTokens, inputTiers, true, "文本输入", "token", TieredPricingTier::getUnitPrice));

        // 输出：按张价模式 或 Token基础价+分辨率溢价模式
        if (resolutionPricePerImage != null && outputImageCount > 0) {
            items.add(BillingDetailItem.builder()
                    .feeType("图片输出按张")
                    .sourceId("res-" + (resolutionId != null ? resolutionId : "?"))
                    .usage(outputImageCount + " 张")
                    .unitPrice(resolutionPricePerImage)
                    .coefficient(BigDecimal.ONE)
                    .amount(BigDecimal.valueOf(outputImageCount).multiply(resolutionPricePerImage))
                    .build());
        } else {
            List<BillingDetailItem> baseOutputItems = isProgressive
                    ? buildTierItemsProgressive(outputTokens, outputTiers, true, "图片输出", "token", TieredPricingTier::getUnitPrice)
                    : buildTierItemsFlat(outputTokens, outputTiers, true, "图片输出", "token", TieredPricingTier::getUnitPrice);
            items.addAll(baseOutputItems);

            // 分辨率溢价行（amount = base输出行金额之和 × (系数-1)）
            if (resolutionMultiplier != null && resolutionMultiplier.compareTo(BigDecimal.ONE) != 0) {
                BigDecimal baseOutputAmount = sumAmounts(baseOutputItems);
                items.add(BillingDetailItem.builder()
                        .feeType("图片分辨率溢价-" + (resolutionTierName != null ? resolutionTierName : ""))
                        .sourceId("res-" + (resolutionId != null ? resolutionId : "?"))
                        .usage("1 张")
                        .unitPrice(null)
                        .coefficient(resolutionMultiplier)
                        .amount(baseOutputAmount.multiply(resolutionMultiplier.subtract(BigDecimal.ONE)))
                        .build());
            }
        }

        return items;
    }

    /**
     * 视频生成模型逐行计费明细（文生视频、图生视频）
     * <p>
     * 与 {@link #calcVideoModelCost(long, long, int, List, List, BigDecimal, BigDecimal, boolean)}
     * 的 base×时长系数×分辨率系数 级联语义一致：
     * 文本输入行 + 视频输出 base 行 + 时长溢价行（系数-1）+ 分辨率溢价行（系数-1，按 base×时长 级联）。
     * </p>
     */
    public static List<BillingDetailItem> buildVideoModelCostItems(long inputTokens, long outputTokens, int videoSeconds,
                                                                   List<TieredPricingTier> inputTiers,
                                                                   List<TieredPricingTier> outputTiers,
                                                                   BigDecimal durationMultiplier, Long durationId,
                                                                   Integer durationMinSeconds, Integer durationMaxSeconds,
                                                                   BigDecimal resolutionMultiplier, Long resolutionId,
                                                                   String resolutionTierName, boolean isProgressive) {
        List<BillingDetailItem> items = new ArrayList<>();

        // 文本输入
        items.addAll(isProgressive
                ? buildTierItemsProgressive(inputTokens, inputTiers, true, "文本输入", "token", TieredPricingTier::getUnitPrice)
                : buildTierItemsFlat(inputTokens, inputTiers, true, "文本输入", "token", TieredPricingTier::getUnitPrice));

        // 视频输出 base 行（原始金额）
        List<BillingDetailItem> baseOutputItems = isProgressive
                ? buildTierItemsProgressive(outputTokens, outputTiers, true, "视频输出", "token", TieredPricingTier::getUnitPrice)
                : buildTierItemsFlat(outputTokens, outputTiers, true, "视频输出", "token", TieredPricingTier::getUnitPrice);
        items.addAll(baseOutputItems);
        BigDecimal baseOutputAmount = sumAmounts(baseOutputItems);

        // 时长溢价行（amount = base × (系数-1)）
        BigDecimal durMultiplier = durationMultiplier != null ? durationMultiplier : BigDecimal.ONE;
        if (durMultiplier.compareTo(BigDecimal.ONE) != 0) {
            int durationUpper = (durationMaxSeconds != null && durationMaxSeconds != -1)
                    ? durationMaxSeconds : videoSeconds;
            items.add(BillingDetailItem.builder()
                    .feeType("视频时长溢价 (" + (durationMinSeconds != null ? durationMinSeconds : 0)
                            + "-" + durationUpper + "s)")
                    .sourceId("duration-" + (durationId != null ? durationId : "?"))
                    .usage(null)
                    .coefficient(durMultiplier)
                    .amount(baseOutputAmount.multiply(durMultiplier.subtract(BigDecimal.ONE)))
                    .build());
        }

        // 分辨率溢价行（amount = base × 时长系数 × (系数-1)，按序级联）
        BigDecimal resMultiplier = resolutionMultiplier != null ? resolutionMultiplier : BigDecimal.ONE;
        if (resMultiplier.compareTo(BigDecimal.ONE) != 0) {
            items.add(BillingDetailItem.builder()
                    .feeType("视频分辨率溢价-" + (resolutionTierName != null ? resolutionTierName : ""))
                    .sourceId("res-" + (resolutionId != null ? resolutionId : "?"))
                    .usage(null)
                    .coefficient(resMultiplier)
                    .amount(baseOutputAmount.multiply(durMultiplier).multiply(resMultiplier.subtract(BigDecimal.ONE)))
                    .build());
        }

        return items;
    }

    /**
     * 向量模型（Embedding）逐行计费明细
     * <p>
     * 与 {@link #calcEmbeddingModelCost(long, List, boolean)} 语义一致，
     * 仅输入计费，前缀"向量输入"（token 计价）。
     * </p>
     */
    public static List<BillingDetailItem> buildEmbeddingModelCostItems(long inputTokens,
                                                                       List<TieredPricingTier> inputTiers,
                                                                       boolean isProgressive) {
        return isProgressive
                ? buildTierItemsProgressive(inputTokens, inputTiers, true, "向量输入", "token", TieredPricingTier::getUnitPrice)
                : buildTierItemsFlat(inputTokens, inputTiers, true, "向量输入", "token", TieredPricingTier::getUnitPrice);
    }

    /**
     * 构建阶梯标签
     * <p>
     * maxTokens=-1 时为 "{prefix} ({min}以上{unit})"；否则为 "{prefix} ({min}-{upperBound}{unit})"。
     * 分段累进调用方传 upperBound=min+当前档实际用量，全额调用方传 upperBound=maxTokens。
     * </p>
     */
    private static String buildTierLabel(String prefix, long min, long maxTokens, long upperBound, String unit) {
        if (maxTokens == -1) {
            return prefix + " (" + min + "以上" + unit + ")";
        }
        return prefix + " (" + min + "-" + upperBound + unit + ")";
    }

    /**
     * 构建单行阶梯明细（公共行字段组装）
     */
    private static BillingDetailItem buildTierItem(TieredPricingTier tier, String prefix, long min, long maxTokens,
                                                   long usageAmount, long labelUpper, String unit,
                                                   boolean isTokenPricing, BigDecimal unitPrice, BigDecimal amount) {
        String usage = isTokenPricing ? String.valueOf(usageAmount) : usageAmount + " " + unit;
        return BillingDetailItem.builder()
                .feeType(buildTierLabel(prefix, min, maxTokens, labelUpper, unit))
                .sourceId(tierSourceId(tier))
                .usage(usage)
                .unitPrice(unitPrice)
                .coefficient(BigDecimal.ONE)
                .amount(amount)
                .build();
    }

    /**
     * 行明细 sourceId：tier-{id}（id 为 null 使用 tier-?）
     */
    private static String tierSourceId(TieredPricingTier tier) {
        Long id = tier.getId();
        return "tier-" + (id != null ? id : "?");
    }

    /**
     * 汇总明细行金额（本地辅助，忽略 amount 为 null 的行）
     */
    private static BigDecimal sumAmounts(List<BillingDetailItem> items) {
        BigDecimal sum = BigDecimal.ZERO;
        if (items != null) {
            for (BillingDetailItem item : items) {
                if (item.getAmount() != null) {
                    sum = sum.add(item.getAmount());
                }
            }
        }
        return sum;
    }
}
