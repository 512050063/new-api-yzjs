
package com.newapi.yzjs.relay.channel;

import com.newapi.yzjs.entity.Channel;


import com.newapi.yzjs.relay.common.RelayInfo;

import com.newapi.yzjs.util.JsonUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;


import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public abstract class BaseChannelAdaptor implements ChannelAdaptor {
    protected  static RestTemplate restTemplate;
    protected static final HttpClient httpClient = HttpClient.newBuilder().build();

    protected RelayInfo relayInfo;
    protected Channel channel;


    static {

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(600*1000); // 连接超时（毫秒）
        factory.setReadTimeout(500*1000);
        restTemplate = new RestTemplate(factory);
    }

    @Override
    public void init(RelayInfo info) {
        this.relayInfo = info;
        this.channel = info.getChannel();
    }

    protected String getBaseUrl() {
        String baseUrl = channel.getBaseUrl();

        if (baseUrl == null || baseUrl.isEmpty()) {
            return getDefaultBaseUrl();
        }
        return baseUrl;
    }

    protected abstract String getDefaultBaseUrl();

    protected String getApiKey() {
        return channel.getKey();
    }

    @Override
    public void setupRequestHeaders(HttpServletRequest request, HttpHeaders headers, RelayInfo info) {
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + getApiKey());
        headers.set("User-Agent", "NewAPI-Java/1.0");
    }

    @Override
    public Object convertOpenAIRequest(HttpServletRequest request, RelayInfo info, Object openAIRequest) {
        return openAIRequest;
    }

    @Override
    public Object doRequest(HttpServletRequest request, HttpServletResponse response, RelayInfo info, Object requestBody) throws Exception {
        String url = getRequestUrl(info);
        HttpHeaders headers = new HttpHeaders();
        setupRequestHeaders(request, headers, info);

        log.info("[{}] Relaying request to: {}", info.getRequestId(), url);

        boolean isStream = info.isStream();

        if (isStream) {
            log.info("[{}] Handling streaming request", info.getRequestId());
            doStreamRequest(url, headers, requestBody, response);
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

        ResponseEntity responseEntity = (ResponseEntity) upstreamResponse;
        response.setStatus(responseEntity.getStatusCodeValue());

        HttpHeaders responseHeaders = responseEntity.getHeaders();
        for (String headerName : responseHeaders.keySet()) {
            if (!"Content-Length".equalsIgnoreCase(headerName) && !"Transfer-Encoding".equalsIgnoreCase(headerName)) {
                List headerValues = responseHeaders.get(headerName);
                if (headerValues != null) {
                    for (Object value : headerValues) {
                        response.addHeader(headerName, value.toString());
                    }
                }
            }
        }

        String body = (String) responseEntity.getBody();
        if (body != null) {
            response.setContentType("application/json; charset=UTF-8");
            response.getWriter().write(body);
            log.debug("[{}] Response body: {}", info.getRequestId(), body);
            
            // 保存响应到 RelayInfo
            info.setResponseBody(body);
        }

        return body;
    }

    protected ResponseEntity doHttpPost(String url, HttpHeaders headers, Object body) throws Exception {
        HttpEntity requestEntity;
        if (body instanceof String) {
            requestEntity = new HttpEntity((String) body, headers);
        } else {
            requestEntity = new HttpEntity(JsonUtil.toJsonNON_NULL(body), headers);
        }

        return restTemplate.exchange(url, org.springframework.http.HttpMethod.POST, requestEntity, String.class);
    }

    protected ResponseEntity doHttpPostMultipart(String url, HttpHeaders headers, org.springframework.util.MultiValueMap<String, Object> parts) throws Exception {
        headers.setContentType(org.springframework.http.MediaType.MULTIPART_FORM_DATA);
        HttpEntity<org.springframework.util.MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(parts, headers);
        return restTemplate.exchange(url, org.springframework.http.HttpMethod.POST, requestEntity, String.class);
    }

    protected void doStreamRequest(String url, HttpHeaders headers, Object body, 
                                   HttpServletResponse response) throws Exception {
        // 保持向后兼容，调用新方法时使用 relayInfo
        doStreamRequest(url, headers, body, response, this.relayInfo);
    }
    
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

        for (Map.Entry entry : headers.entrySet()) {
            String key = entry.getKey().toString();
            List values = (List) entry.getValue();
            for (Object value : values) {
                requestBuilder.header(key, value.toString());
            }
        }

        HttpRequest request = requestBuilder.build();

        HttpResponse httpResponse = httpClient.send(request, 
                HttpResponse.BodyHandlers.ofInputStream());

        response.setStatus(httpResponse.statusCode());

        for (Map.Entry entry : httpResponse.headers().map().entrySet()) {
            String headerName = entry.getKey().toString();
            if (!"Content-Length".equalsIgnoreCase(headerName) && 
                !"Transfer-Encoding".equalsIgnoreCase(headerName)) {
                List values = (List) entry.getValue();
                for (Object value : values) {
                    response.addHeader(headerName, value.toString());
                }
            }
        }

        response.setContentType("text/event-stream");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-cache");
        response.setHeader("Connection", "keep-alive");

        StringBuilder streamResponseBuilder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader((java.io.InputStream) httpResponse.body(), java.nio.charset.StandardCharsets.UTF_8));
             PrintWriter writer = response.getWriter()) {
            
            String line;
            while ((line = reader.readLine()) != null) {
                writer.println(line);
                writer.flush();
                // 收集流式响应
                if (streamResponseBuilder.length() > 0) {
                    streamResponseBuilder.append("\n");
                }
                streamResponseBuilder.append(line);
            }
        }
        
        // 保存流式响应到 RelayInfo
        if (info != null) {
            info.setResponseBody(streamResponseBuilder.toString());
        }
    }

    protected Map buildHeadersMap() {
        Map headers = new HashMap();
        headers.put("Content-Type", "application/json");
        headers.put("Authorization", "Bearer " + getApiKey());
        return headers;
    }

    @Override
    public String getRequestUrl(RelayInfo info) {
        String baseUrl = getBaseUrl();
        String path = info.getRequestPath();
        if (path.startsWith("/v1/")) {
            path = path.substring(4);
        }
        return baseUrl + path;
    }
}
