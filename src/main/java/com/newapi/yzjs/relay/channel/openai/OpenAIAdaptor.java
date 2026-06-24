package com.newapi.yzjs.relay.channel.openai;

import com.newapi.yzjs.dto.openai.*;


import com.newapi.util.JsonUtil;
import com.newapi.yzjs.relay.channel.BaseChannelAdaptor;
import com.newapi.yzjs.relay.common.RelayInfo;
import com.newapi.yzjs.relay.constant.ApiType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.io.BufferedReader;
import java.io.InputStream;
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
        ApiType type = ApiType.fromCode(channel.getType());
        return switch (type) {
            case UNKNOWN -> "https://api.openai.com/v1/";
            case OPENAI -> "https://api.openai.com/v1/";
            case MIDJOURNEY -> "https://api.openai.com/v1/";
            case AZURE -> "https://api.openai.com/v1/";
            case OLLAMA -> "http://localhost:11434/v1/";
            case MIDJOURNEY_PLUS -> "https://api.openai-sb.com/v1/";
            case OPENAIMAX -> "https://api.openaimax.com/v1/";
            case OHMYGPT -> "https://api.ohmygpt.com/v1/";
            case CUSTOM -> "https://api.openai.com/v1/";
            case AILS -> "https://api.caipacity.com/v1/";
            case AIPROXY -> "https://api.aiproxy.io/v1/";
            case PALM -> "https://api.openai.com/v1/";
            case API2GPT -> "https://api.api2gpt.com/v1/";
            case AIGC2D -> "https://api.aigc2d.com/v1/";
            case ANTHROPIC -> "https://api.anthropic.com/";
            case BAIDU -> "https://aip.baidubce.com/v1/";
            case ZHIPU -> "https://open.bigmodel.cn/api/paas/v4/";
            case ALI -> "https://dashscope.aliyuncs.com/compatible-mode/v1/";
            case XUNFEI -> "https://spark-api-open.xf-yun.com/v1/";
            case THREESIXTY -> "https://api.360.cn/v1/";
            case OPENROUTER -> "https://openrouter.ai/api/v1/";
            case AIPROXY_LIBRARY -> "https://api.aiproxy.io/v1/";
            case FASTGPT -> "https://fastgpt.run/api/openapi/v1/";
            case TENCENT -> "https://hunyuan.tencentcloudapi.com/v1/";
            case GEMINI -> "https://generativelanguage.googleapis.com/v1beta/";
            case MOONSHOT -> "https://api.moonshot.cn/v1/";
            case ZHIPU_V4 -> "https://open.bigmodel.cn/api/paas/v4/";
            case PERPLEXITY -> "https://api.perplexity.ai/v1/";
            case LINGYIWANWU -> "https://api.lingyiwanwu.com/v1/";
            case AWS -> "https://api.openai.com/v1/";
            case COHERE -> "https://api.cohere.ai/v1/";
            case MINIMAX -> "https://api.minimax.chat/v1/";
            case SUNOAPI -> "https://api.sunoapi.com/v1/";
            case DIFY -> "https://api.dify.ai/v1/";
            case JINA -> "https://api.jina.ai/v1/";
            case CLOUDFLARE -> "https://api.cloudflare.com/v1/";
            case SILICONFLOW -> "https://api.siliconflow.cn/v1/";
            case VERTEXAI -> "https://generativelanguage.googleapis.com/v1beta/";
            case MISTRAL -> "https://api.mistral.ai/v1/";
            case DEEPSEEK -> "https://api.deepseek.com/v1/";
            case MOKAAI -> "https://api.moka.ai/v1/";
            case VOLCENGINE -> "https://ark.cn-beijing.volces.com/api/v3/";
            case BAIDU_V2 -> "https://qianfan.baidubce.com/v1/";
            case XINFERENCE -> "https://api.openai.com/v1/";
            case XAI -> "https://api.x.ai/v1/";
            case COZE -> "https://api.coze.cn/v1/";
            case KLING -> "https://api.klingai.com/v1/";
            case JIMENG -> "https://api.jimeng.com/v1/";
            case VIDU -> "https://api.vidu.cn/v1/";
            case SUBMODEL -> "https://api.openai.com/v1/";
            case DOUBAO_VIDEO -> "https://api.openai.com/v1/";
            case SORA -> "https://api.openai.com/v1/";
            case REPLICATE -> "https://api.replicate.com/v1/";
            case CODEX -> "https://api.openai.com/v1/";
            case YOUDAO -> "https://openapi.youdao.com";
        };
    }

    @Override
    public String getRequestUrl(RelayInfo info) {
        String baseUrl = getBaseUrl();
        String path = info.getRequestPath().replace("/token-api", "");
        ApiType apiType = info.getApiType();
        
        // Custom type: use raw path directly
        if (apiType == ApiType.CUSTOM) {
            if (path.startsWith("/v1/")) {
                path = path.substring(4);
            }
            return baseUrl + path;
        }
        
        // Anthropic: use /v1/messages endpoint
        if (apiType == ApiType.ANTHROPIC) {
            if (path.contains("/chat/completions") || path.contains("/messages")) {
                return baseUrl + "v1/messages";
            }
            if (path.startsWith("/v1/")) {
                path = path.substring(4);
            }
            return baseUrl + path;
        }
        
        // Gemini: use specific endpoint
        if (apiType == ApiType.GEMINI || apiType == ApiType.VERTEXAI) {
            if (path.contains("/chat/completions")) {
                return baseUrl + "openai/v1/chat/completions";
            }
            if (path.startsWith("/v1/")) {
                path = path.substring(4);
            }
            return baseUrl + path;
        }
        
        // Azure: use /chat/completions or /completions
        if (apiType == ApiType.AZURE) {
            if (path.contains("/chat/completions")) {
                return baseUrl + "chat/completions";
            }
            if (path.contains("/completions")) {
                return baseUrl + "completions";
            }
            if (path.startsWith("/v1/")) {
                path = path.substring(4);
            }
            return baseUrl + path;
        }

        if (apiType == ApiType.OLLAMA) {
            return baseUrl + "/v1/chat/completions";
        }

        if (apiType == ApiType.YOUDAO) {
            return baseUrl + "/llmgateway/api/v1/chat/completions";
        }
        // OpenAI compatible types (most types)
        if (path.contains("/chat/completions")) {
            return baseUrl + "chat/completions";
        }
        if (path.contains("/completions")) {
            return baseUrl + "completions";
        }
        if (path.contains("/embeddings")) {
            return baseUrl + "embeddings";
        }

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
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8));

        for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
            for (String value : entry.getValue()) {
                requestBuilder.header(entry.getKey(), value);
            }
        }

        HttpRequest request = requestBuilder.build();

        HttpResponse<InputStream> httpResponse = httpClient.send(request, 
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
                new InputStreamReader(httpResponse.body(), StandardCharsets.UTF_8));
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
//        info.setResponseBody(streamResponseBuilder.toString());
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
