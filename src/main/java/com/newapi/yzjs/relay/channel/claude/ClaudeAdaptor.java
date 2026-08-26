package com.newapi.yzjs.relay.channel.claude;

import com.newapi.yzjs.dto.claude.*;
import com.newapi.yzjs.dto.openai.*;



import com.newapi.yzjs.relay.channel.BaseChannelAdaptor;
import com.newapi.yzjs.relay.common.RelayInfo;
import com.newapi.yzjs.util.JsonUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Slf4j
public class ClaudeAdaptor extends BaseChannelAdaptor {

    @Override
    protected String getDefaultBaseUrl() {
        return "https://api.anthropic.com/v1/";
    }

    @Override
    public String getRequestUrl(RelayInfo info) {
        String baseUrl = getBaseUrl();
        String path = info.getRequestPath();
        if (path.startsWith("/v1/")) {
            path = path.substring(4);
        }
        return baseUrl + "messages";
    }

    @Override
    public void setupRequestHeaders(HttpServletRequest request, HttpHeaders headers, RelayInfo info) {
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);
        headers.set("x-api-key", getApiKey());
        headers.set("anthropic-version", "2023-06-01");
        headers.set("User-Agent", "NewAPI-Java/1.0");
    }

    @Override
    public Object convertOpenAIRequest(HttpServletRequest request, RelayInfo info, Object openAIRequest) {
        if (!(openAIRequest instanceof GeneralOpenAIRequest)) {
            return openAIRequest;
        }

        GeneralOpenAIRequest oaiReq = (GeneralOpenAIRequest) openAIRequest;
        ClaudeRequest claudeReq = new ClaudeRequest();

        String model = info.getUpstreamModelName();
        if (model == null || model.isEmpty()) {
            model = oaiReq.getModel();
        }
        if (model == null || model.isEmpty()) {
            model = "claude-3-sonnet-20240229";
        }
        claudeReq.setModel(model);

        if (oaiReq.getMaxCompletionTokens() != null) {
            claudeReq.setMaxTokens(oaiReq.getMaxCompletionTokens());
        } else if (oaiReq.getMaxTokens() != null) {
            claudeReq.setMaxTokens(oaiReq.getMaxTokens());
        } else {
            claudeReq.setMaxTokens(4096);
        }

        if (oaiReq.getTemperature() != null) {
            claudeReq.setTemperature(oaiReq.getTemperature());
        }
        if (oaiReq.getTopP() != null) {
            claudeReq.setTopP(oaiReq.getTopP());
        }
        if (oaiReq.getTopK() != null) {
            claudeReq.setTopK(oaiReq.getTopK());
        }

        if (oaiReq.isStream()) {
            claudeReq.setStream(true);
        }

        // Convert messages
        List<Message> oaiMessages = oaiReq.getMessages();
        if (oaiMessages != null && !oaiMessages.isEmpty()) {
            List<ClaudeMessage> claudeMessages = new ArrayList<>();
            String systemMessage = null;

            for (Message oaiMsg : oaiMessages) {
                if ("system".equals(oaiMsg.getRole())) {
                    if (oaiMsg.isStringContent()) {
                        systemMessage = oaiMsg.getStringContent();
                    }
                } else {
                    ClaudeMessage claudeMsg = new ClaudeMessage();
                    claudeMsg.setRole(oaiMsg.getRole());
                    claudeMsg.setContent(oaiMsg.getContent());
                    claudeMessages.add(claudeMsg);
                }
            }

            if (systemMessage != null) {
                claudeReq.setSystem(systemMessage);
            }
            claudeReq.setMessages(claudeMessages);
        }

        return claudeReq;
    }

    public OpenAITextResponse convertClaudeResponseToOpenAI(ClaudeResponse claudeResp, GeneralOpenAIRequest oaiReq) {
        OpenAITextResponse oaiResp = new OpenAITextResponse();
        
        oaiResp.setId(claudeResp.getId() != null ? claudeResp.getId() : "chatcmpl-" + System.currentTimeMillis());
        oaiResp.setObject("chat.completion");
        oaiResp.setCreated(new Date());
        oaiResp.setModel(claudeResp.getModel() != null ? claudeResp.getModel() : oaiReq.getModel());

        OpenAITextResponseChoice choice = new OpenAITextResponseChoice();
        choice.setIndex(0);
        choice.setFinishReason(claudeResp.getStopReason());

        Message message = new Message();
        message.setRole("assistant");
        
        if (claudeResp.getContent() != null && !claudeResp.getContent().isEmpty()) {
            StringBuilder content = new StringBuilder();
            for (ClaudeMediaMessage media : claudeResp.getContent()) {
                if ("text".equals(media.getType()) && media.getText() != null) {
                    content.append(media.getText());
                }
            }
            message.setContent(content.toString());
        }
        choice.setMessage(message);

        oaiResp.setChoices(List.of(choice));

        // Build usage
        Usage usage = new Usage();
        if (claudeResp.getUsage() != null) {
            usage.setPromptTokens(claudeResp.getUsage().getInputTokens());
            usage.setCompletionTokens(claudeResp.getUsage().getOutputTokens());
            usage.setTotalTokens((claudeResp.getUsage().getInputTokens() != null ? claudeResp.getUsage().getInputTokens() : 0) + 
                                 (claudeResp.getUsage().getOutputTokens() != null ? claudeResp.getUsage().getOutputTokens() : 0));
        }
        oaiResp.setUsage(usage);

        return oaiResp;
    }

    @Override
    public Object doRequest(HttpServletRequest request, HttpServletResponse response, RelayInfo info, Object requestBody) throws Exception {
        String url = getRequestUrl(info);
        HttpHeaders headers = new HttpHeaders();
        setupRequestHeaders(request, headers, info);

        log.info("[{}] Relaying Claude request to: {}", info.getRequestId(), url);

        boolean isStream = false;
        if (requestBody instanceof ClaudeRequest) {
            isStream = ((ClaudeRequest) requestBody).isStream();
        } else if (info.isStream()) {
            isStream = true;
        }

        if (isStream) {
            log.info("[{}] Handling Claude streaming request", info.getRequestId());
            doStreamRequest(url, headers, requestBody, response, info);
            return null;
        }

        return doHttpPost(url, headers, requestBody);
    }

    @Override
    public Object doResponse(HttpServletRequest request, HttpServletResponse response, RelayInfo info, Object upstreamResponse) throws Exception {
        if (upstreamResponse == null) {
            return null;
        }

        if (!(upstreamResponse instanceof ResponseEntity)) {
            throw new IllegalArgumentException("upstreamResponse must be a ResponseEntity");
        }

        ResponseEntity<String> responseEntity = (ResponseEntity<String>) upstreamResponse;
        response.setStatus(responseEntity.getStatusCodeValue());

        HttpHeaders responseHeaders = responseEntity.getHeaders();
        for (String headerName : responseHeaders.keySet()) {
            if (!"Content-Length".equalsIgnoreCase(headerName) && !"Transfer-Encoding".equalsIgnoreCase(headerName)) {
                List<String> headerValues = responseHeaders.get(headerName);
                if (headerValues != null) {
                    for (String value : headerValues) {
                        response.addHeader(headerName, value);
                    }
                }
            }
        }

        String body = responseEntity.getBody();
        if (body != null) {
            response.setContentType("application/json; charset=UTF-8");
            response.getWriter().write(body);
            log.debug("[{}] Claude response body: {}", info.getRequestId(), body);
            
            // 保存响应到 RelayInfo
            info.setResponseBody(body);
            
            // 解析响应获取 usage 信息
            try {
                ClaudeResponse claudeResp = JsonUtil.toObject(body, ClaudeResponse.class);
                if (claudeResp != null && claudeResp.getUsage() != null) {
                    Usage usage = new Usage();
                    usage.setPromptTokens(claudeResp.getUsage().getInputTokens());
                    usage.setCompletionTokens(claudeResp.getUsage().getOutputTokens());
                    usage.setTotalTokens((claudeResp.getUsage().getInputTokens() != null ? claudeResp.getUsage().getInputTokens() : 0) + 
                                         (claudeResp.getUsage().getOutputTokens() != null ? claudeResp.getUsage().getOutputTokens() : 0));
                    usage.setPromptCacheHitTokens(claudeResp.getUsage().getCacheReadInputTokens());
                    info.setUsage(usage);
                }
            } catch (Exception e) {
                log.warn("[{}] Failed to parse usage from Claude response: {}", info.getRequestId(), e.getMessage());
            }
        }

        return body;
    }

    @Override
    public String getChannelName() {
        return "Claude";
    }

    @Override
    protected void doStreamRequest(String url, HttpHeaders headers, Object body,
                                   HttpServletResponse response, RelayInfo info) throws Exception {
        String jsonBody;
        if (body instanceof String) {
            jsonBody = (String) body;
        } else {
            jsonBody = JsonUtil.toJson(body);
        }

        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody, java.nio.charset.StandardCharsets.UTF_8));

        for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
            for (String value : entry.getValue()) {
                requestBuilder.header(entry.getKey(), value);
            }
        }

        HttpRequest request = requestBuilder.build();

        HttpResponse<InputStream> httpResponse = httpClient.send(request,
                HttpResponse.BodyHandlers.ofInputStream());

        response.setStatus(httpResponse.statusCode());

        for (Map.Entry<String, List<String>> header : httpResponse.headers().map().entrySet()) {
            String headerName = header.getKey();
            if (!"Content-Length".equalsIgnoreCase(headerName) &&
                !"Transfer-Encoding".equalsIgnoreCase(headerName)) {
                for (String value : header.getValue()) {
                    if (value != null) {
                        response.addHeader(headerName, value);
                    }
                }
            }
        }

        response.setContentType("text/event-stream");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-cache");
        response.setHeader("Connection", "keep-alive");

        info.setFirstResponseTime();

        StringBuilder streamResponseBuilder = new StringBuilder();
        int lineCount = 0;
        Integer inputTokens = null;
        Integer outputTokens = null;
        Integer cacheReadTokens = null;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(httpResponse.body(), java.nio.charset.StandardCharsets.UTF_8));
             PrintWriter writer = response.getWriter()) {
            String line;
            while ((line = reader.readLine()) != null) {
                writer.println(line);
                writer.flush();
                lineCount++;
                info.incrementReceivedResponseCount();

                if (streamResponseBuilder.length() > 0) {
                    streamResponseBuilder.append("\n");
                }
                streamResponseBuilder.append(line);

                // 解析 Claude SSE 数据中的 usage 信息
                if (line.startsWith("data:") && line.contains("input_tokens")) {
                    String data = line.substring(5);
                    try {
                        cn.hutool.json.JSONObject jsonData = cn.hutool.json.JSONUtil.parseObj(data);
                        String type = jsonData.getStr("type");

                        // 从 message_start 提取 input_tokens
                        if ("message_start".equals(type)) {
                            cn.hutool.json.JSONObject message = jsonData.getJSONObject("message");
                            if (message != null && message.containsKey("usage")) {
                                cn.hutool.json.JSONObject usageJson = message.getJSONObject("usage");
                                if (usageJson != null) {
                                    inputTokens = usageJson.getInt("input_tokens");
                                    if (usageJson.containsKey("cache_read_input_tokens")) {
                                        cacheReadTokens = usageJson.getInt("cache_read_input_tokens");
                                    }
                                    log.info("[{}] Parsed Claude input_tokens: {}", info.getRequestId(), inputTokens);
                                }
                            }
                        }

                        // 从 message_delta 提取 output_tokens
                        if ("message_delta".equals(type)) {
                            cn.hutool.json.JSONObject usageJson = jsonData.getJSONObject("usage");
                            if (usageJson != null) {
                                outputTokens = usageJson.getInt("output_tokens");
                                log.info("[{}] Parsed Claude output_tokens: {}", info.getRequestId(), outputTokens);
                            }
                        }
                    } catch (Exception e) {
                        log.debug("[{}] Failed to parse Claude SSE data: {}", info.getRequestId(), e.getMessage());
                    }
                }
            }
            log.info("[{}] Claude stream completed, sent {} lines to client", info.getRequestId(), lineCount);
        }

        // 组合成完整的 Usage 对象
        if (inputTokens != null || outputTokens != null) {
            Usage streamUsage = new Usage();
            streamUsage.setPromptTokens(inputTokens != null ? inputTokens : 0);
            streamUsage.setCompletionTokens(outputTokens != null ? outputTokens : 0);
            streamUsage.setTotalTokens((inputTokens != null ? inputTokens : 0) + (outputTokens != null ? outputTokens : 0));
            streamUsage.setPromptCacheHitTokens(cacheReadTokens != null ? cacheReadTokens : 0);
            info.setUsage(streamUsage);
            log.info("[{}] Set Claude stream usage to RelayInfo: prompt={}, completion={}, total={}",
                    info.getRequestId(), streamUsage.getPromptTokens(),
                    streamUsage.getCompletionTokens(), streamUsage.getTotalTokens());
        } else {
            log.warn("[{}] No usage found in Claude stream response, will use estimated usage", info.getRequestId());
        }
    }
}
