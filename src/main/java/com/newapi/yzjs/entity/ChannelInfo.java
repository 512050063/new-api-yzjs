package com.newapi.yzjs.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

@Data
@Schema(description = "渠道信息")
public class ChannelInfo {
    @Schema(description = "是否为多密钥")
    private Boolean isMultiKey;
    @Schema(description = "多密钥数量")
    private Integer multiKeySize;
    @Schema(description = "多密钥状态列表")
    private Map<Integer, Integer> multiKeyStatusList;
    @Schema(description = "多密钥禁用原因")
    private Map<Integer, String> multiKeyDisabledReason;
    @Schema(description = "多密钥禁用时间")
    private Map<Integer, Long> multiKeyDisabledTime;
    @Schema(description = "多密钥轮询索引")
    private Integer multiKeyPollingIndex;
    @Schema(description = "多密钥模式")
    private String multiKeyMode;
}
