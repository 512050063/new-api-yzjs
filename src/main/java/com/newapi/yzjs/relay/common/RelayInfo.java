package com.newapi.yzjs.relay.common;

import com.newapi.yzjs.dto.openai.Usage;
import com.newapi.yzjs.entity.Channel;

import com.newapi.yzjs.relay.constant.ApiType;
import com.newapi.yzjs.relay.constant.RelayMode;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class RelayInfo {
    private ApiType apiType;
    private RelayMode relayMode;
    private Channel channel;
    private String modelName;
    private String upstreamModelName;
    private String requestId;
    private String requestUrl;
    private String requestPath;
    private Map<String, String> requestHeaders;
    private String requestBody;
    private String responseBody;
    private Map<String, Object> context;
    private boolean isStream;
    private int retryIndex;
    private Object lastError;
    private Long firstResponseTime;
    private Integer receivedResponseCount;
    private Object streamStatus;
    private Usage usage;
    private MultipartFormData multipartFormData;

    public RelayInfo() {
        this.context = new HashMap<>();
        this.receivedResponseCount = 0;
    }

    public void setFirstResponseTime() {
        if (this.firstResponseTime == null) {
            this.firstResponseTime = System.currentTimeMillis();
        }
    }

    public void incrementReceivedResponseCount() {
        this.receivedResponseCount = (this.receivedResponseCount == null ? 0 : this.receivedResponseCount) + 1;
    }

    public void putContext(String key, Object value) {
        this.context.put(key, value);
    }

    public Object getContext(String key) {
        return this.context.get(key);
    }
}
