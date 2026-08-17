package com.newapi.yzjs.relay.channel;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChannelRuntimeStateManager {

    private final ConcurrentHashMap<Long, ChannelRuntimeState> states = new ConcurrentHashMap<>();

    private static final int DEFAULT_QPS_LIMIT = 10;

    public ChannelRuntimeState getOrCreate(Long channelId) {
        if (channelId == null) {
            return null;
        }
        return states.computeIfAbsent(channelId, ChannelRuntimeState::new);
    }

    public void remove(Long channelId) {
        if (channelId != null) {
            states.remove(channelId);
        }
    }

    public int getDefaultQpsLimit() {
        return DEFAULT_QPS_LIMIT;
    }
}
