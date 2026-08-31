package com.newapi.yzjs.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newapi.yzjs.entity.Channel;
import com.newapi.yzjs.entity.StrategyStatistics;
import com.newapi.yzjs.entity.TieredPricing;
import com.newapi.yzjs.entity.dto.ChannelModelStats;
import com.newapi.yzjs.enums.ModelCategoryEnum;
import com.newapi.yzjs.mapper.LogMapper;
import com.newapi.yzjs.mapper.TieredPricingMapper;
import com.newapi.yzjs.service.IChannelService;
import com.newapi.yzjs.service.IStrategyStatisticsService;
import com.newapi.yzjs.util.ChannelCostCalculator;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class StrategyStatisticsScheduler {

    private final IChannelService channelService;
    private final LogMapper logMapper;
    private final TieredPricingMapper tieredPricingMapper;
    private final ChannelCostCalculator channelCostCalculator;
    private final IStrategyStatisticsService strategyStatisticsService;

    public static final String STRATEGY_COST_FIRST = "cost_first";
    public static final String STRATEGY_LATENCY_FIRST = "latency_first";
    public static final String STRATEGY_SMART = "smart";
    public static final String DEFAULT_STRATEGY = STRATEGY_SMART;

    private static final long STATS_WINDOW_HOURS = 72;
    private static final BigDecimal DEFAULT_AVG_LATENCY = BigDecimal.ZERO;
    private static final BigDecimal DEFAULT_COST_SCORE = new BigDecimal("0.5");
    private static final BigDecimal COST_WEIGHT = new BigDecimal("0.4");
    private static final BigDecimal LATENCY_WEIGHT = new BigDecimal("0.4");
    private static final BigDecimal BASE_SCORE = new BigDecimal("0.2");
    /** 无日志数据渠道的延迟中性分 */
    private static final BigDecimal NO_LOG_LATENCY_SCORE = new BigDecimal("0.5");

    /**
     * 定时统计任务：启动后30秒首次执行，之后每30分钟执行一次
     */
    @Scheduled(initialDelay = 30000, fixedRate = 180000)
    public void scheduleStatistics() {
        long taskStartTime = System.currentTimeMillis();
        log.info("");
        log.info("╔══════════════════════════════════════════════════════════════════════════════╗");
        log.info("║              [渠道转发策略统计任务] 开始执行                                  ║");
        log.info("╚══════════════════════════════════════════════════════════════════════════════╝");

        try {
            // ========== Step 1: 获取启用渠道 ==========
            log.info("【Step 1/6】获取所有启用状态的渠道...");
            List<Channel> enabledChannels = channelService.getEnabledChannels();

            if (enabledChannels.isEmpty()) {
                log.warn("  ✗ 未找到启用状态的渠道，跳过本次统计");
                log.info("【任务结束】总耗时: {}ms", System.currentTimeMillis() - taskStartTime);
                return;
            }
            Map<Long, Channel> channelMap = enabledChannels.stream()
                    .collect(Collectors.toMap(Channel::getId, c -> c));
            List<Long> channelIds = new ArrayList<>(channelMap.keySet());
            log.info("  ✓ 共找到 {} 个启用渠道，IDs: {}", enabledChannels.size(), channelIds);
            for (Channel ch : enabledChannels) {
                log.debug("    - 渠道[{}]: {}, 权重: {}, 优先级: {}", ch.getId(), ch.getName(), ch.getWeight(), ch.getPriority());
            }

            // ========== Step 2: 读取全局阶梯定价配置，获取每个模型的转发策略 ==========
            log.info("【Step 2/6】读取全局阶梯定价配置(pricing_scope=0)获取模型转发策略...");
            LambdaQueryWrapper<TieredPricing> pricingWrapper = new LambdaQueryWrapper<>();
            pricingWrapper.eq(TieredPricing::getPricingStatus, 1)
                    .eq(TieredPricing::getModelId,"deepseek-v4-pro")
                    .eq(TieredPricing::getPricingScope, 0);
            List<TieredPricing> globalPricings = tieredPricingMapper.selectList(pricingWrapper);

            // modelId -> forwardStrategy 配置映射
            Map<String, String> modelStrategyMap = new HashMap<>();
            Map<String, ModelCategoryEnum> modelCategoryMap = new HashMap<>();
            Set<TieredPricing> modelsNeedingStats = new LinkedHashSet<>();

            for (TieredPricing p : globalPricings) {
                String modelName = p.getModelName() ;
                if (!StringUtils.hasText(modelName)) {
                    continue;
                }
                String strategy = p.getForwardStrategy();
                if (!StringUtils.hasText(strategy)) {
                    strategy = DEFAULT_STRATEGY;
                }
                // 验证策略合法性
                if (!isValidStrategy(strategy)) {
                    log.warn("  ⚠ 模型[{}]配置了未知策略[{}]，使用默认策略[{}]", modelName, strategy, DEFAULT_STRATEGY);
                    strategy = DEFAULT_STRATEGY;
                }
                modelStrategyMap.put(modelName, strategy);
                modelCategoryMap.put(modelName, ModelCategoryEnum.getByCode(p.getModelCategory()));
                modelsNeedingStats.add(p);
                log.info("  ✓ 模型[{}] 配置策略: [{}], 品类: [{}]", modelName, strategy, p.getModelCategory());
            }

            if (modelsNeedingStats.isEmpty()) {
                log.warn("  ✗ 未找到配置了全局阶梯定价的模型，跳过本次统计");
                log.info("【任务结束】总耗时: {}ms", System.currentTimeMillis() - taskStartTime);
                return;
            }
            log.info("  ✓ 共 {} 个模型需要生成转发策略统计", modelsNeedingStats.size());

            // ========== Step 3: 从渠道支持的模型中补充收集模型（确保配置模型与渠道支持的交集正确） ==========
            log.info("【Step 3/6】查询近 {} 小时日志统计渠道+模型调用数据...", STATS_WINDOW_HOURS);
            Date windowStart = new Date(System.currentTimeMillis() - STATS_WINDOW_HOURS * 3600 * 1000);
            log.info("  统计时间窗口: {} ~ now", windowStart);
            List<ChannelModelStats> logStats = logMapper.selectChannelModelStats(windowStart, channelIds);
            log.info("  ✓ 日志分组统计完成，共 {} 条(模型+渠道)统计记录", logStats.size());
            for (ChannelModelStats stat : logStats) {
                log.debug("    - 模型[{}] 渠道[{}]: 平均耗时={}ms, 调用次数={}",
                        stat.getModelName(), stat.getChannelId(), stat.getAvgLatency(), stat.getCallCount());
            }

            // 建立 (modelId, channelId) -> stats 的映射
            Map<String, ChannelModelStats> statsMap = new HashMap<>();
            for (ChannelModelStats stat : logStats) {
                String key = buildKey(stat.getModelName(), stat.getChannelId());
                statsMap.put(key, stat);
            }

            // ========== Step 4: 从日志统计迭代，确保有实际调用数据的模型+渠道被正确统计 ==========
            log.info("【Step 4/6】计算各渠道成本分、延迟分、综合分...");
            List<StrategyStatistics> allResults = new ArrayList<>();
            Set<String> processedModelChannels = new HashSet<>();
            Map<String, List<ChannelModelEntry>> modelEntriesMap = new LinkedHashMap<>();

            // --- 4a: 从日志统计迭代（有真实调用数据的模型+渠道） ---
            for (ChannelModelStats stat : logStats) {
                String logModelName = stat.getModelName();
                Long statChannelId = stat.getChannelId();

                if (!StringUtils.hasText(logModelName) || statChannelId == null) {
                    continue;
                }

                // 获取该模型的配置策略和品类（无配置则使用默认策略）
                String strategy = modelStrategyMap.getOrDefault(logModelName, DEFAULT_STRATEGY);
                ModelCategoryEnum category = modelCategoryMap.getOrDefault(logModelName, ModelCategoryEnum.TEXT);

                // 验证渠道存在且支持该模型
                Channel channel = channelMap.get(statChannelId);
                if (channel == null || !channelSupportsModel(channel, logModelName)) {
                    log.debug("    ✗ 渠道[{}]不存在或不支持模型[{}]，跳过", statChannelId, logModelName);
                    continue;
                }

                String pcKey = logModelName + ":" + statChannelId;
                if (processedModelChannels.contains(pcKey)) {
                    continue;
                }
                processedModelChannels.add(pcKey);

                BigDecimal avgLatency = stat.getAvgLatency() != null ? stat.getAvgLatency() : BigDecimal.ZERO;
                long callCount = stat.getCallCount() != null ? stat.getCallCount() : 0L;

                // 多点采样加权成本计算
                BigDecimal rawCost = channelCostCalculator.calculateWeightedCost(statChannelId, logModelName, category);
                log.info("    ○ 渠道[{}]({}) 模型[{}]: 加权成本={}元, 平均耗时={}ms, 调用次数={}",
                        statChannelId, channel.getName(), logModelName,
                        rawCost != null ? rawCost.toPlainString() : "N/A",
                        avgLatency.toPlainString(), callCount);

                // 按模型分组进行归一化：收集同一模型的所有渠道条目
                // 先临时存储，后续统一归一化
                ChannelModelEntry entry = new ChannelModelEntry(logModelName, statChannelId, avgLatency,
                        callCount, rawCost, channel.getName(), true);
                // 暂存到按模型分组的map中
                modelEntriesMap.computeIfAbsent(logModelName, k -> new ArrayList<>()).add(entry);
            }

            // --- 4b: 补充无日志数据的配置模型（确保所有配置模型都有统计条目） ---
            for (TieredPricing model : modelsNeedingStats) {
                String modelName = model.getModelName();
                String modelId = model.getModelId();
                List<ChannelModelEntry> modelEntries = modelEntriesMap.get(modelName);
                if (modelEntries == null) {
                    modelEntries = new ArrayList<>();
                    modelEntriesMap.put(modelName, modelEntries);
                }
                // 该模型完全没有日志数据，为所有支持的渠道生成默认条目
                for (Channel channel : enabledChannels) {
                    if (!channelSupportsModel(channel, modelId)) continue;
                    long count =  modelEntries.stream().filter(x->x.channelId.equals(channel.getId())).count();
                    if (count > 0L) continue;
                    BigDecimal defaultLatency = BigDecimal.ZERO;
                    ChannelModelEntry entry = new ChannelModelEntry(modelName, channel.getId(), defaultLatency,
                            0L, null, channel.getName(), false);
                    modelEntries.add(entry);
                }
            }

            // --- 4c: 对每个模型的渠道条目进行归一化计算 ---
            for (Map.Entry<String, List<ChannelModelEntry>> modelEntry : modelEntriesMap.entrySet()) {
                String modelId = modelEntry.getKey();
                List<ChannelModelEntry> modelEntries = modelEntry.getValue();
                String configuredStrategy = modelStrategyMap.getOrDefault(modelId, DEFAULT_STRATEGY);

                if (modelEntries.isEmpty()) continue;

                log.info("");
                log.info("┌──────────────────────────────────────────────────────────────────────────────┐");
                log.info("│  处理模型: [{}], 渠道数: {}, 配置策略: [{}]", modelId, modelEntries.size(), configuredStrategy);
                log.info("└──────────────────────────────────────────────────────────────────────────────┘");

                // ========== 归一化成本分(成本越低分越高) ==========
                List<BigDecimal> costs = modelEntries.stream()
                        .map(e -> e.getRawCost() != null ? e.getRawCost() : BigDecimal.ZERO)
                        .collect(Collectors.toList());
                BigDecimal[] costScores = ChannelCostCalculator.normalizeCosts(costs);
                for (int i = 0; i < modelEntries.size(); i++) {
                    modelEntries.get(i).setCostScore(costScores[i] != null ? costScores[i] : DEFAULT_COST_SCORE);
                }

                // ========== 归一化延迟分(置信度加权) ==========
                BigDecimal maxLogLatency = modelEntries.stream()
                        .filter(ChannelModelEntry::isHasLogData)
                        .map(ChannelModelEntry::getAvgLatency)
                        .max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
                BigDecimal minLogLatency = modelEntries.stream()
                        .filter(ChannelModelEntry::isHasLogData)
                        .map(ChannelModelEntry::getAvgLatency)
                        .min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
                BigDecimal logLatencyRange = maxLogLatency.subtract(minLogLatency);
                long maxCallCount = modelEntries.stream()
                        .filter(ChannelModelEntry::isHasLogData)
                        .mapToLong(ChannelModelEntry::getCallCount)
                        .max().orElse(0L);

                for (ChannelModelEntry entry : modelEntries) {
                    BigDecimal latencyScore;
                    if (!entry.isHasLogData()) {
                        latencyScore = NO_LOG_LATENCY_SCORE;
                    } else if (logLatencyRange.compareTo(BigDecimal.ZERO) == 0) {
                        latencyScore = new BigDecimal("0.5");
                    } else {
                        // 基础归一化: 延迟越低分越高
                        BigDecimal inverted = maxLogLatency.subtract(entry.getAvgLatency());
                        BigDecimal baseLatencyScore = inverted.divide(logLatencyRange, 4, RoundingMode.HALF_UP);

                        // 置信度因子
                        BigDecimal confidence = BigDecimal.valueOf(entry.getCallCount())
                                .divide(BigDecimal.valueOf(maxCallCount), 4, RoundingMode.HALF_UP);

                        latencyScore = confidence.multiply(baseLatencyScore)
                                .add(BigDecimal.ONE.subtract(confidence).multiply(NO_LOG_LATENCY_SCORE))
                                .setScale(4, RoundingMode.HALF_UP);
                    }
                    entry.setLatencyScore(latencyScore);

                    BigDecimal smartScore = COST_WEIGHT.multiply(entry.getCostScore())
                            .add(LATENCY_WEIGHT.multiply(entry.getLatencyScore()))
                            .add(BASE_SCORE);
                    entry.setSmartScore(smartScore.setScale(4, RoundingMode.HALF_UP));

                    log.info("      → 渠道[{}]({}): 成本分={}, 延迟分={}{}, smart综合分={}",
                            entry.getChannelId(), entry.getChannelName(),
                            entry.getCostScore().toPlainString(),
                            entry.getLatencyScore().toPlainString(),
                            entry.isHasLogData() ? "" : "(无日志,中性分)",
                            entry.getSmartScore().toPlainString());
                }

                // ========== 根据配置策略排序 ==========
                List<ChannelModelEntry> sortedEntries = new ArrayList<>(modelEntries);
                switch (configuredStrategy) {
                    case STRATEGY_COST_FIRST:
                        sortedEntries.sort((a, b) -> {
                            int cmp = b.getCostScore().compareTo(a.getCostScore());
                            if (cmp != 0) return cmp;
                            return a.getAvgLatency().compareTo(b.getAvgLatency());
                        });
                        log.info("    ▶ 按[成本优先]策略排序");
                        break;
                    case STRATEGY_LATENCY_FIRST:
                        sortedEntries.sort(Comparator.comparing(ChannelModelEntry::getAvgLatency));
                        log.info("    ▶ 按[延迟优先]策略排序");
                        break;
                    case STRATEGY_SMART:
                    default:
                        sortedEntries.sort((a, b) -> b.getSmartScore().compareTo(a.getSmartScore()));
                        log.info("    ▶ 按[智能加权]策略排序");
                        break;
                }

                // 输出排序结果并写入结果集
                int priority = 1;
                for (ChannelModelEntry entry : sortedEntries) {
                    String scoreDesc;
                    switch (configuredStrategy) {
                        case STRATEGY_COST_FIRST:
                            scoreDesc = "成本分=" + entry.getCostScore().toPlainString();
                            break;
                        case STRATEGY_LATENCY_FIRST:
                            scoreDesc = "耗时=" + entry.getAvgLatency().toPlainString() + "ms";
                            break;
                        case STRATEGY_SMART:
                        default:
                            scoreDesc = "综合分=" + entry.getSmartScore().toPlainString();
                            break;
                    }
                    log.info("      #{}. 渠道[{}]({}), {}", priority, entry.getChannelId(), entry.getChannelName(), scoreDesc);

                    StrategyStatistics stat = new StrategyStatistics();
                    stat.setModelId(modelId);
                    stat.setStrategyEnum(configuredStrategy);
                    stat.setPriorityOrder(priority);
                    stat.setChannelId(entry.getChannelId());
                    stat.setAvgLatency(entry.getAvgLatency());
                    stat.setChannelCost(entry.getRawCost());
                    stat.setCallCount(entry.getCallCount());
                    allResults.add(stat);
                    priority++;
                }
            }

            // ========== Step 5: 全量替换统计表数据 ==========
            log.info("");
            log.info("【Step 5/6】全量刷新strategy_statistics表...");
            strategyStatisticsService.replaceAll(allResults);
            log.info("  ✓ 统计表刷新完成，共写入 {} 条记录", allResults.size());

            // ========== Step 6: 输出汇总信息 ==========
            long totalCostTime = System.currentTimeMillis() - taskStartTime;
            long modelCount = allResults.stream().map(StrategyStatistics::getModelId).distinct().count();
            log.info("");
            log.info("【Step 6/6】任务汇总");
            log.info("  ├─ 启用渠道数: {}", enabledChannels.size());
            log.info("  ├─ 处理模型数: {}", modelCount);
            log.info("  ├─ 总记录数: {}", allResults.size());
            log.info("  └─ 总耗时: {}ms", totalCostTime);
            log.info("╔══════════════════════════════════════════════════════════════════════════════╗");
            log.info("║              [渠道转发策略统计任务] 执行完成 ✓                                ║");
            log.info("╚══════════════════════════════════════════════════════════════════════════════╝");
            log.info("");

        } catch (Exception e) {
            log.error("╔══════════════════════════════════════════════════════════════════════════════╗");
            log.error("║              [渠道转发策略统计任务] 执行失败 ✗                                ║");
            log.error("╚══════════════════════════════════════════════════════════════════════════════╝");
            log.error("异常详情:", e);
        }
    }

    private boolean isValidStrategy(String strategy) {
        return STRATEGY_COST_FIRST.equals(strategy)
                || STRATEGY_LATENCY_FIRST.equals(strategy)
                || STRATEGY_SMART.equals(strategy);
    }

    private boolean channelSupportsModel(Channel channel, String modelId) {
        if (!StringUtils.hasText(channel.getModels())) {
            return false;
        }
        String[] models = channel.getModels().split(",");
        for (String m : models) {
            String trimmed = m.trim();
            if (trimmed.equals(modelId) || "*".equals(trimmed)) {
                return true;
            }
        }
        return false;
    }

    private String buildKey(String modelId, Long channelId) {
        return modelId + ":" + channelId;
    }

    @Data
    private static class ChannelModelEntry {
        private String modelId;
        private Long channelId;
        private String channelName;
        private BigDecimal avgLatency;
        private Long callCount;
        private BigDecimal rawCost;
        private BigDecimal costScore;
        private BigDecimal latencyScore;
        private BigDecimal smartScore;
        /** 是否有真实日志调用数据（用于置信度加权） */
        private boolean hasLogData;

        public ChannelModelEntry(String modelId, Long channelId, BigDecimal avgLatency,
                                 Long callCount, BigDecimal rawCost, String channelName,
                                 boolean hasLogData) {
            this.modelId = modelId;
            this.channelId = channelId;
            this.channelName = channelName;
            this.avgLatency = avgLatency;
            this.callCount = callCount;
            this.rawCost = rawCost;
            this.hasLogData = hasLogData;
        }
    }
}
