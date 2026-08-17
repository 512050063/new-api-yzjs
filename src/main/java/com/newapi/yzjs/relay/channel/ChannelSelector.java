package com.newapi.yzjs.relay.channel;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newapi.yzjs.entity.Channel;
import com.newapi.yzjs.entity.StrategyStatistics;
import com.newapi.yzjs.entity.TieredPricing;
import com.newapi.yzjs.mapper.TieredPricingMapper;
import com.newapi.yzjs.service.IChannelService;
import com.newapi.yzjs.service.IStrategyStatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.*;

@Slf4j
@Component
public class ChannelSelector {

    @Autowired
    private IChannelService channelService;

    @Autowired
    private IStrategyStatisticsService strategyStatisticsService;

    @Autowired
    private ChannelRuntimeStateManager runtimeStateManager;

    @Autowired
    private TieredPricingMapper tieredPricingMapper;

    private final Random random = new Random();

    private static final String DEFAULT_STRATEGY = "smart";

    /**
     * 获取指定模型配置的转发策略
     */
    private String getModelStrategy(String modelName) {
        try {
            LambdaQueryWrapper<TieredPricing> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(TieredPricing::getPricingStatus, 1)
                    .eq(TieredPricing::getPricingScope, 0)
                    .and(w -> w.eq(TieredPricing::getModelName, modelName)
                            .or().eq(TieredPricing::getModelId, modelName))
                    .last("LIMIT 1");
            TieredPricing pricing = tieredPricingMapper.selectOne(wrapper);
            if (pricing != null && StringUtils.hasText(pricing.getForwardStrategy())) {
                return pricing.getForwardStrategy();
            }
        } catch (Exception e) {
            log.warn("查询模型[{}]转发策略失败，使用默认策略: {}", modelName, e.getMessage());
        }
        return DEFAULT_STRATEGY;
    }

    /**
     * 兼容旧接口
     */
    public Channel selectChannel(String modelName, String group) {
        List<Channel> candidates = selectCandidateChannels(modelName, group);
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(0);
    }

    /**
     * 获取按优先级排序的候选渠道列表
     */
    public List<Channel> selectCandidateChannels(String modelName, String group) {
        try {
            // 1. 获取模型配置的策略
            String strategy = getModelStrategy(modelName);
            log.debug("Model [{}] using forwarding strategy: [{}]", modelName, strategy);

            // 2. 尝试使用strategy_statistics表
            List<Channel> smartCandidates = selectByStatistics(modelName, strategy, group);
            if (!smartCandidates.isEmpty()) {
                return smartCandidates;
            }
            log.debug("No channels from statistics for model: {} with strategy: {}, fallback to legacy", modelName, strategy);
        } catch (Exception e) {
            log.warn("Error selecting channel from statistics, fallback to legacy: {}", e.getMessage());
        }

        // 3. 降级到原有逻辑
        return selectByLegacyLogic(modelName, group);
    }

    private List<Channel> selectByStatistics(String modelName, String strategy, String group) {
        List<StrategyStatistics> stats = strategyStatisticsService.listByModelAndStrategy(modelName, strategy);
        if (stats == null || stats.isEmpty()) {
            return Collections.emptyList();
        }

        List<Channel> candidates = new ArrayList<>();
        Map<Long, Channel> channelMap = new HashMap<>();

        // 批量获取渠道
        List<Long> channelIds = new ArrayList<>();
        for (StrategyStatistics stat : stats) {
            channelIds.add(stat.getChannelId());
        }
        if (!channelIds.isEmpty()) {
            Collection<Channel> channels = channelService.listByIds(channelIds);
            for (Channel ch : channels) {
                channelMap.put(ch.getId(), ch);
            }
        }

        for (StrategyStatistics stat : stats) {
            Channel channel = channelMap.get(stat.getChannelId());
            if (channel == null) {
                continue;
            }
            if (isChannelHealthy(channel, modelName)) {
                // 验证group匹配
                if (isGroupMatched(channel, group)) {
                    candidates.add(channel);
                }
            }
        }

        return candidates;
    }

    private boolean isGroupMatched(Channel channel, String group) {
        if (!StringUtils.hasText(group) || "auto".equals(group) || !StringUtils.hasText(channel.getGroup())) {
            return true;
        }
        String[] channelGroups = channel.getGroup().split(",");
        for (String g : channelGroups) {
            if (g.trim().equals(group)) {
                return true;
            }
        }
        return false;
    }

    private boolean isChannelHealthy(Channel channel, String modelName) {
        if (channel == null || channel.getStatus() == null || channel.getStatus() != 1) {
            return false;
        }
        if (channel.getBalance() != null && channel.getBalance() <= 0) {
            // 余额不足暂时先不严格过滤，保持原有行为
        }
        if (!channelSupportsModel(channel, modelName)) {
            return false;
        }
        ChannelRuntimeState state = runtimeStateManager.getOrCreate(channel.getId());
        if (state != null && !state.isAvailable()) {
            return false;
        }
        return true;
    }

    private boolean channelSupportsModel(Channel channel, String modelName) {
        if (!StringUtils.hasText(modelName) || !StringUtils.hasText(channel.getModels())) {
            return true;
        }
        String[] channelModels = channel.getModels().split(",");
        for (String m : channelModels) {
            if (m.trim().equals(modelName) || m.trim().equals("*")) {
                return true;
            }
        }
        return false;
    }

    private List<Channel> selectByLegacyLogic(String modelName, String group) {
        List<Channel> allChannels = channelService.getEnabledChannels();
        List<Channel> suitable = new ArrayList<>();

        for (Channel channel : allChannels) {
            if (isChannelSuitable(channel, modelName, group)) {
                suitable.add(channel);
            }
        }

        if (suitable.isEmpty()) {
            log.warn("No suitable channel found for model: {}, group: {}", modelName, group);
            return Collections.emptyList();
        }

        // 按原有优先级排序后返回
        return sortByPriorityAndWeight(suitable);
    }

    private List<Channel> sortByPriorityAndWeight(List<Channel> candidates) {
        if (candidates.size() <= 1) {
            return candidates;
        }

        // 先按优先级选出最高优先级的渠道
        long maxPriority = Long.MIN_VALUE;
        List<Channel> priorityCandidates = new ArrayList<>();

        for (Channel channel : candidates) {
            long priority = channel.getPriority() != null ? channel.getPriority() : 0;
            if (priority > maxPriority) {
                maxPriority = priority;
                priorityCandidates.clear();
                priorityCandidates.add(channel);
            } else if (priority == maxPriority) {
                priorityCandidates.add(channel);
            }
        }

        // 单一最高优先级直接返回
        if (priorityCandidates.size() == 1) {
            return priorityCandidates;
        }

        // 多个同优先级按权重随机第一个，其他按顺序追加用于重试
        Channel first = selectByWeight(priorityCandidates);
        List<Channel> result = new ArrayList<>();
        result.add(first);
        for (Channel ch : priorityCandidates) {
            if (ch.getId() != null && !ch.getId().equals(first.getId())) {
                result.add(ch);
            }
        }
        return result;
    }

    private boolean isChannelSuitable(Channel channel, String modelName, String group) {
        if (channel == null || channel.getStatus() == null || channel.getStatus() != 1) {
            return false;
        }

        if (StringUtils.hasText(group) && !"auto".equals(group) && StringUtils.hasText(channel.getGroup())) {
            String[] channelGroups = channel.getGroup().split(",");
            boolean groupMatch = false;
            for (String g : channelGroups) {
                if (g.trim().equals(group)) {
                    groupMatch = true;
                    break;
                }
            }
            if (!groupMatch) {
                return false;
            }
        }

        return channelSupportsModel(channel, modelName);
    }

    private Channel selectByWeight(List<Channel> candidates) {
        int totalWeight = 0;
        for (Channel channel : candidates) {
            int weight = channel.getWeight() != null ? channel.getWeight() : 1;
            totalWeight += Math.max(weight, 1);
        }

        if (totalWeight <= 0) {
            return candidates.get(random.nextInt(candidates.size()));
        }

        int randomWeight = random.nextInt(totalWeight);
        int currentWeight = 0;

        for (Channel channel : candidates) {
            int weight = channel.getWeight() != null ? channel.getWeight() : 1;
            currentWeight += Math.max(weight, 1);
            if (randomWeight < currentWeight) {
                return channel;
            }
        }

        return candidates.get(candidates.size() - 1);
    }

    /**
     * 获取渠道实际请求时使用的QPS限制
     */
    public int getChannelQpsLimit(Channel channel) {
        return runtimeStateManager.getDefaultQpsLimit();
    }

    public String getUpstreamModelName(Channel channel, String modelName) {
        if (channel == null || !StringUtils.hasText(channel.getModelMapping())) {
            return modelName;
        }

        String[] mappings = channel.getModelMapping().split("[,\\r\\n]+");
        for (String mapping : mappings) {
            String normalizedMapping = mapping.trim();
            if (normalizedMapping.isEmpty()) {
                continue;
            }

            int separatorIndex = normalizedMapping.indexOf('=');
            int separatorLength = 1;
            if (separatorIndex < 0) {
                separatorIndex = normalizedMapping.indexOf("->");
                separatorLength = 2;
            }

            if (separatorIndex <= 0) {
                continue;
            }

            String publicModelName = normalizedMapping.substring(0, separatorIndex).trim();
            String upstreamModelName = normalizedMapping.substring(separatorIndex + separatorLength).trim();
            if (publicModelName.equals(modelName) && StringUtils.hasText(upstreamModelName)) {
                return upstreamModelName;
            }
        }

        return modelName;
    }
}
