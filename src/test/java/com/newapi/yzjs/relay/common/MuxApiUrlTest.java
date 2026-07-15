package com.newapi.yzjs.relay.common;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MuxApiUrlTest {

    @Test
    void buildsMuxPathWhenChannelBaseDoesNotContainApiSegment() {
        assertThat(MuxApiUrl.build("https://www.muxtech.cc", "/v3/contents/generations/tasks"))
                .isEqualTo("https://www.muxtech.cc/api/v3/contents/generations/tasks");
    }

    @Test
    void doesNotDuplicateApiWhenChannelBaseAlreadyContainsApiSegment() {
        assertThat(MuxApiUrl.build("https://www.muxtech.cc/api/", "/v3/contents/generations/tasks"))
                .isEqualTo("https://www.muxtech.cc/api/v3/contents/generations/tasks");
    }
}
