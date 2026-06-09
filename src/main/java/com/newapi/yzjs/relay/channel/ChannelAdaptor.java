package com.newapi.yzjs.relay.channel;


import com.newapi.yzjs.relay.common.RelayInfo;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;

public interface ChannelAdaptor {
    void init(RelayInfo info);

    String getRequestUrl(RelayInfo info);

    void setupRequestHeaders(HttpServletRequest request, HttpHeaders headers, RelayInfo info);

    Object convertOpenAIRequest(HttpServletRequest request, RelayInfo info, Object openAIRequest);

    Object doRequest(HttpServletRequest request, HttpServletResponse response, RelayInfo info, Object requestBody) throws Exception;

    Object doResponse(HttpServletRequest request, HttpServletResponse response, RelayInfo info, Object upstreamResponse) throws Exception;

    String getChannelName();

    default Object convertClaudeRequest(HttpServletRequest request, RelayInfo info, Object claudeRequest) {
        return claudeRequest;
    }

    default Object convertGeminiRequest(HttpServletRequest request, RelayInfo info, Object geminiRequest) {
        return geminiRequest;
    }
}
