package com.newapi.yzjs.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChannelModelStats {

    private String modelName;

    private Long channelId;

    private BigDecimal avgLatency;

    private Long callCount;
}
