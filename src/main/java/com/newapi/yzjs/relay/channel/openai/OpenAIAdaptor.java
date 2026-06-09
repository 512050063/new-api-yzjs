package com.newapi.yzjs.relay.channel.openai;

import com.newapi.yzjs.dto.openai.*;


import com.newapi.util.JsonUtil;
import com.newapi.yzjs.relay.channel.BaseChannelAdaptor;
import com.newapi.yzjs.relay.common.RelayInfo;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Slf4j
public class OpenAIAdaptor extends BaseChannelAdaptor {

    @Override
    protected String getDefaultBaseUrl() {
        if (channel == null || channel.getType() == null) {
            return "https://api.openai.com/v1/";
        }
        switch (channel.getType()) {
            case 1: return "https://api.openai.com/v1/"; // OpenAI
            case 4: return "http://localhost:11434/v1/"; // Ollama
            case 5: return "https://api.openai-sb.com/v1/"; // MidjourneyPlus
            case 6: return "https://api.openaimax.com/v1/"; // OpenAIMax
            case 7: return "https://api.ohmygpt.com/v1/"; // OhMyGPT
            case 9: return "https://api.caipacity.com/v1/"; // AILS
            case 10: return "https://api.aiproxy.io/v1/"; // AIProxy
            case 12: return "https://api.api2gpt.com/v1/"; // API2GPT
            case 13: return "https://api.aigc2d.com/v1/"; // AIGC2D
            case 15: return "https://aip.baidubce.com/v1/"; // Baidu
            case 16: return "https://open.bigmodel.cn/api/paas/v4/"; // Zhipu
            case 17: return "https://dashscope.aliyuncs.com/compatible-mode/v1/"; // Ali
            case 19: return "https://api.360.cn/v1/"; // 360
            case 20: return "https://openrouter.ai/api/v1/"; // OpenRouter
            case 21: return "https://api.aiproxy.io/v1/"; // AIProxyLibrary
            case 22: return "https://fastgpt.run/api/openapi/v1/"; // FastGPT
            case 23: return "https://hunyuan.tencentcloudapi.com/v1/"; // Tencent
            case 24: return "https://generativelanguage.googleapis.com/v1beta/"; // Gemini
            case 25: return "https://api.moonshot.cn/v1/"; // Moonshot
            case 26: return "https://open.bigmodel.cn/api/paas/v4/"; // ZhipuV4
            case 27: return "https://api.perplexity.ai/v1/"; // Perplexity
            case 31: return "https://api.lingyiwanwu.com/v1/"; // LingYiWanWu
            case 34: return "https://api.cohere.ai/v1/"; // Cohere
            case 35: return "https://api.minimax.chat/v1/"; // MiniMax
            case 37: return "https://api.dify.ai/v1/"; // Dify
            case 38: return "https://api.jina.ai/v1/"; // Jina
            case 39: return "https://api.cloudflare.com/v1/"; // Cloudflare
            case 40: return "https://api.siliconflow.cn/v1/"; // SiliconFlow
            case 42: return "https://api.mistral.ai/v1/"; // Mistral
            case 43: return "https://api.deepseek.com/v1/"; // DeepSeek
            case 44: return "https://api.moka.ai/v1/"; // MokaAI
            case 45: return "https://ark.cn-beijing.volces.com/api/v3/"; // VolcEngine
            case 46: return "https://qianfan.baidubce.com/v1/"; // BaiduV2
            case 48: return "https://api.x.ai/v1/"; // xAI
            case 49: return "https://api.coze.cn/v1/"; // Coze
            case 56: return "https://api.replicate.com/v1/"; // Replicate
            default: return "https://api.openai.com/v1/";
        }
    }

    @Override
    public String getRequestUrl(RelayInfo info) {
        String baseUrl = getBaseUrl();
        String path = info.getRequestPath();
        
        // 处理路径，提取正确的 API 端点部分
        // 如果是 chat completions 请求，不管原始路径是什么，都使用 /chat/completions
        if (path.contains("/chat/completions")) {
            return baseUrl + "chat/completions";
        }
        // 如果是 completions 请求
        else if (path.contains("/completions")) {
            return baseUrl + "completions";
        }
        // 如果是 embeddings 请求
        else if (path.contains("/embeddings")) {
            return baseUrl + "embeddings";
        }
        // 其他 OpenAI 标准路径处理
        else if (path.startsWith("/v1/")) {
            path = path.substring(4);
            return baseUrl + path;
        }
        // 默认情况，直接使用 baseUrl + path（不建议）
        return baseUrl + path;
    }

    @Override
    public void setupRequestHeaders(HttpServletRequest request, HttpHeaders headers, RelayInfo info) {
        headers.setContentType(MediaType.APPLICATION_JSON);
        String apiKey = getApiKey();
        if (apiKey != null && !apiKey.isEmpty()) {
            headers.set("Authorization", "Bearer " + apiKey);
        }
        String orgId = channel.getOpenAiOrganization();
        if (orgId != null && !orgId.isEmpty()) {
            headers.set("OpenAI-Organization", orgId);
        }
    }

    @Override
    public Object convertOpenAIRequest(HttpServletRequest request, RelayInfo info, Object openAIRequest) {
        if (openAIRequest instanceof GeneralOpenAIRequest) {
            GeneralOpenAIRequest req = (GeneralOpenAIRequest) openAIRequest;
            if (req.getModel() != null && info.getUpstreamModelName() != null) {
                req.setModel(info.getUpstreamModelName());
            }
            return req;
        }
        return openAIRequest;
    }

    @Override
    public Object doRequest(HttpServletRequest request, HttpServletResponse response, RelayInfo info, Object requestBody) throws Exception {
        String url = getRequestUrl(info);
        HttpHeaders headers = new HttpHeaders();
        setupRequestHeaders(request, headers, info);

        log.info("[{}] Relaying {} request to: {}", info.getRequestId(), info.getRequestPath(), url);

        boolean isStream = false;
        if (requestBody instanceof GeneralOpenAIRequest) {
            isStream = ((GeneralOpenAIRequest) requestBody).isStream();
        } else if (info.isStream()) {
            isStream = true;
        }

        if (isStream) {
            log.info("[{}] Handling streaming request", info.getRequestId());
            doStreamRequest(url, headers, requestBody, response, info);
            return null;
        }

        try {
            ResponseEntity<String> resp = doHttpPost(url, headers, requestBody);
            return resp;
        } catch (HttpClientErrorException e) {
            log.warn("[{}] HTTP client error: {} - {}", info.getRequestId(), e.getStatusCode(), e.getMessage());
            throw e;
        } catch (HttpServerErrorException e) {
            log.warn("[{}] HTTP server error: {} - {}", info.getRequestId(), e.getStatusCode(), e.getMessage());
            throw e;
        } catch (ResourceAccessException e) {
            log.warn("[{}] Resource access error: {}", info.getRequestId(), e.getMessage());
            throw e;
        }
    }

    protected void doStreamRequest(String url, HttpHeaders headers, Object body, 
                                 HttpServletResponse response, RelayInfo info) throws Exception {
        log.info("[{}] Starting stream request to: {}", info.getRequestId(), url);
        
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

        HttpResponse<java.io.InputStream> httpResponse = httpClient.send(request, 
                HttpResponse.BodyHandlers.ofInputStream());

        log.info("[{}] Received response from upstream with status: {}", info.getRequestId(), httpResponse.statusCode());
        
        response.setStatus(httpResponse.statusCode());
        
        // 先设置我们自己需要的头
        response.setContentType("text/event-stream");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-cache");
        response.setHeader("Connection", "keep-alive");
        
        // 然后设置上游的头（除了我们已经设置的），过滤无效头
        for (Map.Entry<String, List<String>> header : httpResponse.headers().map().entrySet()) {
            String headerName = header.getKey();
            // Skip invalid headers that might cause "Invalid header token" errors
            if (headerName == null || headerName.trim().isEmpty()) continue;
            // Only allow valid header characters (letters, numbers, -, _)
            if (!headerName.matches("^[a-zA-Z0-9-_]+$")) continue;
            
            if (!"Content-Length".equalsIgnoreCase(headerName) && 
                !"Transfer-Encoding".equalsIgnoreCase(headerName) &&
                !"Content-Type".equalsIgnoreCase(headerName)) {
                for (String value : header.getValue()) {
                    if (value != null) {
                        response.addHeader(headerName, value);
                    }
                }
            }
        }

        info.setFirstResponseTime();

        StringBuilder streamResponseBuilder = new StringBuilder();
        int lineCount = 0;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(httpResponse.body(), java.nio.charset.StandardCharsets.UTF_8));
             PrintWriter writer = response.getWriter()) {
            String line;
            while ((line = reader.readLine()) != null) {
                writer.println(line);
                log.info("[{}] Line: {}", info.getRequestId(), line);
                writer.flush();
                lineCount++;
                info.incrementReceivedResponseCount();
                // 收集流式响应
                if (streamResponseBuilder.length() > 0) {
                    streamResponseBuilder.append("\n");
                }
                streamResponseBuilder.append(line);
            }
            log.info("[{}] Stream completed, sent {} lines to client", info.getRequestId(), lineCount);
        }
        
        // 保存流式响应到 RelayInfo
        info.setResponseBody(streamResponseBuilder.toString());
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
            log.debug("[{}] Response body: {}", info.getRequestId(), body);
            
            // 保存响应到 RelayInfo
            info.setResponseBody(body);
            
            // 解析响应获取 usage 信息
            try {
                OpenAITextResponse openaiResp = JsonUtil.toObject(body, OpenAITextResponse.class);
                if (openaiResp != null && openaiResp.getUsage() != null) {
                    info.setUsage(openaiResp.getUsage());
                }
            } catch (Exception e) {
                log.warn("[{}] Failed to parse usage from response: {}", info.getRequestId(), e.getMessage());
            }
        }

        return body;
    }

    @Override
    public String getChannelName() {
        return "OpenAI";
    }

    public String getApiKey() {
        if (channel == null) {
            return null;
        }
        String key = channel.getKey();
        if (key != null && key.contains("\n")) {
            String[] keys = key.split("\n");
            for (String k : keys) {
                if (k != null && !k.trim().isEmpty()) {
                    return k.trim();
                }
            }
        }
        return key;
    }
}
