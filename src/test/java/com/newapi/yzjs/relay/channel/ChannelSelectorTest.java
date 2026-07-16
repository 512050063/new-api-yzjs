package com.newapi.yzjs.relay.channel;

import com.newapi.yzjs.entity.Channel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChannelSelectorTest {

    private final ChannelSelector selector = new ChannelSelector();

    @Test
    void resolvesCurrentEqualsDelimitedMapping() {
        Channel channel = new Channel();
        channel.setModelMapping("gpt-4=gpt-4o,gpt-3.5=gpt-3.5-turbo");

        assertEquals("gpt-4o", selector.getUpstreamModelName(channel, "gpt-4"));
        assertEquals("gpt-3.5-turbo", selector.getUpstreamModelName(channel, "gpt-3.5"));
    }

    @Test
    void resolvesLegacyArrowAndLineDelimitedMapping() {
        Channel channel = new Channel();
        channel.setModelMapping("gpt-4->gpt-4o\ngpt-3.5->gpt-3.5-turbo");

        assertEquals("gpt-4o", selector.getUpstreamModelName(channel, "gpt-4"));
        assertEquals("gpt-3.5-turbo", selector.getUpstreamModelName(channel, "gpt-3.5"));
    }

    @Test
    void keepsRequestedModelWhenNoMappingMatches() {
        Channel channel = new Channel();
        channel.setModelMapping("gpt-4=gpt-4o");

        assertEquals("gpt-4.1", selector.getUpstreamModelName(channel, "gpt-4.1"));
    }
}
