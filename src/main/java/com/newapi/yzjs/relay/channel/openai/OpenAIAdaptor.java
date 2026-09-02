package com.newapi.yzjs.relay.channel.openai;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.newapi.yzjs.dto.openai.*;



import com.newapi.yzjs.relay.channel.BaseChannelAdaptor;
import com.newapi.yzjs.relay.common.MultipartFormData;
import com.newapi.yzjs.relay.common.RelayInfo;
import com.newapi.yzjs.relay.constant.ApiType;
import com.newapi.yzjs.util.JsonUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.io.*;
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
            case SEEDANCE -> "https://www.muxtech.cc";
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

        if (apiType == ApiType.VOLCENGINE) {
            if (path.startsWith("/v1/")) {
                path = path.substring(4);
            }
            return baseUrl +"/"+ path;
        }

        if (apiType == ApiType.OLLAMA) {
            return baseUrl + "/v1/chat/completions";
        }

        if (apiType == ApiType.YOUDAO) {
            return baseUrl + "/llmgateway/api"+path;
        }

        // OpenAI compatible types (most types)
        if (path.contains("/chat/completions")) {
            return baseUrl + path;
        }

        if (path.contains("v3/contents/generations/tasks") && apiType == ApiType.SEEDANCE) {
            return baseUrl + "/api"+path;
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
            // 对于流式请求，自动添加 stream_options.include_usage = true
            // 这样上游会在流的最后一个事件中返回 usage 信息
            if (req.isStream()) {
                if (req.getStreamOptions() == null) {
                    req.setStreamOptions(new StreamOptions());
                }
                req.getStreamOptions().setIncludeUsage(true);
                log.info("[{}] Set stream_options.include_usage=true for stream usage tracking", info.getRequestId());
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

        if (info.getMultipartFormData() != null) {
            HttpHeaders multipartHeaders = new HttpHeaders();
            setupRequestHeaders(request, multipartHeaders, info);
            multipartHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);
            MultipartFormData formData = info.getMultipartFormData();
            if (info.getUpstreamModelName() != null && !info.getUpstreamModelName().isEmpty()) {
                formData.getFields().put("model", info.getUpstreamModelName());
            }
            log.info("[{}] Relaying multipart {} request to: {}", info.getRequestId(), info.getRequestPath(), url);


            return doHttpPostMultipart(url, multipartHeaders, formData.toMultiValueMap());
        }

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
            log.info("[{}] requestBody", requestBody);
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
            jsonBody = JsonUtil.toJsonNON_NULL(body);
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

        int maxRetries = 3;
        int retryCount = 0;
        while (retryCount < maxRetries) {
            try {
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
                StringBuilder contentBuilder = new StringBuilder(); // 用于收集输出内容
                int lineCount = 0;
                Usage streamUsage = null;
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

                        // 解析 SSE 数据中的 usage 信息和内容
                        if (line.startsWith("data:") && line.contains("completion_tokens")) {
                            String data = line.substring(5);
                            if (!"[DONE]".equals(data)) {
                                try {
                                    // 使用 cn.hutool.json.JSONObject 解析
                                    JSONObject jsonData = JSONUtil.parseObj(data);
                                    
                                    // 解析 usage 信息
                                    if (jsonData.containsKey("usage")) {
                                        JSONObject usageJson = jsonData.getJSONObject("usage");
                                        if (usageJson != null) {
                                            streamUsage = new Usage();
                                            streamUsage.setPromptTokens(usageJson.getInt("prompt_tokens"));
                                            streamUsage.setCompletionTokens(usageJson.getInt("completion_tokens"));
                                            streamUsage.setTotalTokens(usageJson.getInt("total_tokens"));
                                            if (usageJson.containsKey("prompt_cache_hit_tokens")) {
                                                streamUsage.setPromptCacheHitTokens(usageJson.getInt("prompt_cache_hit_tokens"));
                                            } else {
                                                JSONObject inputDetails = usageJson.getJSONObject("input_tokens_details");
                                                if (inputDetails != null && inputDetails.containsKey("cached_tokens")) {
                                                    streamUsage.setPromptCacheHitTokens(inputDetails.getInt("cached_tokens"));
                                                } else {
                                                    JSONObject promptDetails = usageJson.getJSONObject("prompt_tokens_details");
                                                    if (promptDetails != null && promptDetails.containsKey("cached_tokens")) {
                                                        streamUsage.setPromptCacheHitTokens(promptDetails.getInt("cached_tokens"));
                                                    }
                                                }
                                            }
                                            log.info("[{}] Parsed stream usage: prompt={}, completion={}, total={}",
                                                    info.getRequestId(),
                                                    streamUsage.getPromptTokens(),
                                                    streamUsage.getCompletionTokens(),
                                                    streamUsage.getTotalTokens());
                                        }
                                    }
                                    
                                    // 收集输出内容（用于估算 completion tokens）
                                    if (jsonData.containsKey("choices")) {
                                        JSONArray choices = jsonData.getJSONArray("choices");
                                        if (choices != null && !choices.isEmpty()) {
                                            JSONObject choice = choices.getJSONObject(0);
                                            if (choice != null && choice.containsKey("delta")) {
                                                JSONObject delta = choice.getJSONObject("delta");
                                                if (delta != null && delta.containsKey("content")) {
                                                    String content = delta.getStr("content");
                                                    if (content != null) {
                                                        contentBuilder.append(content);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } catch (Exception e) {
                                    // 忽略解析错误，继续处理下一行
                                    log.debug("[{}] Failed to parse SSE data: {}", info.getRequestId(), e.getMessage());
                                }
                            }
                        }
                    }
                    log.info("[{}] Stream completed, sent {} lines to client", info.getRequestId(), lineCount);
                }

                // 设置解析后的 usage 到 RelayInfo
                if (streamUsage != null && streamUsage.getCompletionTokens() != null && streamUsage.getCompletionTokens() > 0) {
                    info.setUsage(streamUsage);
                    log.info("[{}] Set stream usage to RelayInfo", info.getRequestId());
                } else {
                    // 如果上游没有返回 usage 或 completion_tokens 为 0，从内容中估算
                    String outputContent = contentBuilder.toString();
                    int estimatedCompletionTokens = estimateTokenCount(outputContent);
                    
                    if (streamUsage != null && streamUsage.getPromptTokens() != null) {
                        // 有 prompt_tokens，只估算 completion_tokens
                        streamUsage.setCompletionTokens(estimatedCompletionTokens);
                        streamUsage.setTotalTokens(streamUsage.getPromptTokens() + estimatedCompletionTokens);
                        info.setUsage(streamUsage);
                        log.info("[{}] Estimated completion tokens from content: {} (content length: {})", 
                                info.getRequestId(), estimatedCompletionTokens, outputContent.length());
                    } else {
                        // 完全没有 usage 信息，创建一个新的 Usage 对象
                        streamUsage = new Usage();
                        streamUsage.setPromptTokens(0); // prompt tokens 需要从请求中计算，这里暂时设为 0
                        streamUsage.setCompletionTokens(estimatedCompletionTokens);
                        streamUsage.setTotalTokens(estimatedCompletionTokens);
                        info.setUsage(streamUsage);
                        log.info("[{}] Fully estimated usage from content: prompt=0, completion={}, total={}", 
                                info.getRequestId(), estimatedCompletionTokens, estimatedCompletionTokens);
                    }
                }

                // 成功完成，返回
                return;

            } catch (IOException e) {
                // 检查是否为 GOAWAY 错误
                if (e.getMessage() != null && e.getMessage().contains("GOAWAY")) {
                    retryCount++;
                    log.warn("[{}] GOAWAY received, retry {}/{}", info.getRequestId(), retryCount, maxRetries);
                    if (retryCount < maxRetries) {
                        try {
                            Thread.sleep(100L * retryCount);
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            throw new IOException("Retry interrupted", ie);
                        }
                        continue;
                    }
                }
                // 其他 IOException 或重试次数用尽，直接抛出
                throw e;
            }
        }
        // 理论上不会到达，但以防万一
        throw new IOException("Failed after " + maxRetries + " retries");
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

    /**
     * 估算文本的 token 数量
     * 使用简单的启发式方法：英文约 4 字符/token，中文约 2 字符/token
     */
    private int estimateTokenCount(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        
        int chineseChars = 0;
        int otherChars = 0;
        
        for (char c : text.toCharArray()) {
            if (Character.UnicodeScript.of(c) == Character.UnicodeScript.HAN) {
                chineseChars++;
            } else if (!Character.isWhitespace(c)) {
                otherChars++;
            }
        }
        
        // 中文：约 2 字符/token，英文：约 4 字符/token
        int estimatedTokens = (chineseChars / 2) + (otherChars / 4);
        
        // 至少返回 1 个 token（如果有内容）
        return Math.max(1, estimatedTokens);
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
