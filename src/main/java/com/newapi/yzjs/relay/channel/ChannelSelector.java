package com.newapi.yzjs.relay.channel;

import com.newapi.yzjs.entity.Channel;
import com.newapi.yzjs.service.IChannelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Slf4j
@Component
public class ChannelSelector {

    @Autowired
    private IChannelService channelService;

    private final Random random = new Random();

    public Channel selectChannel(String modelName, String group) {
        List<Channel> candidates = findSuitableChannels(modelName, group);
        
        if (candidates.isEmpty()) {
            log.warn("No suitable channel found for model: {}, group: {}", modelName, group);
            return null;
        }

        return selectByPriority(candidates);
    }

    private List<Channel> findSuitableChannels(String modelName, String group) {
        List<Channel> allChannels = channelService.getEnabledChannels();
        List<Channel> suitable = new ArrayList<>();

        for (Channel channel : allChannels) {
            if (isChannelSuitable(channel, modelName, group)) {
                suitable.add(channel);
            }
        }

        return suitable;
    }

    private boolean isChannelSuitable(Channel channel, String modelName, String group) {
        if (channel == null || channel.getStatus() == null || channel.getStatus() != 1) {
            return false;
        }

        // If group is 'auto', don't filter by group at all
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

        if (StringUtils.hasText(modelName) && StringUtils.hasText(channel.getModels())) {
            String[] channelModels = channel.getModels().split(",");
            boolean modelMatch = false;
            for (String m : channelModels) {
                if (m.trim().equals(modelName) || m.trim().equals("*")) {
                    modelMatch = true;
                    break;
                }
            }
            return modelMatch;
        }

        return true;
    }

    private Channel selectByPriority(List<Channel> candidates) {
        if (candidates.size() == 1) {
            return candidates.get(0);
        }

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

        if (priorityCandidates.size() == 1) {
            return priorityCandidates.get(0);
        }

        return selectByWeight(priorityCandidates);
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
