
package com.newapi.entity;

import lombok.Data;

import java.util.Map;

@Data
public class ChannelInfo {
    private Boolean isMultiKey;
    private Integer multiKeySize;
    private Map<Integer, Integer> multiKeyStatusList;
    private Map<Integer, String> multiKeyDisabledReason;
    private Map<Integer, Long> multiKeyDisabledTime;
    private Integer multiKeyPollingIndex;
    private String multiKeyMode;
}

