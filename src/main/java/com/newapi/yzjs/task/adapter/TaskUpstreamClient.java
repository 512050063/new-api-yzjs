package com.newapi.yzjs.task.adapter;

import com.newapi.exception.BusinessException;
import com.newapi.yzjs.entity.Channel;
import com.newapi.yzjs.mapper.ChannelMapper;
import com.newapi.yzjs.util.SsrfGuard;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

/**
 * 任务插件访问上游的公共客户端。
 * base_url 与密钥统一取自插件绑定的渠道，不在插件配置中重复维护。
 */
@Slf4j
@Component
public class TaskUpstreamClient {

    private final ChannelMapper channelMapper;
    private final SsrfGuard ssrfGuard;

    @Value("${price-source.timeout-seconds:10}")
    private int timeoutSeconds;

    public TaskUpstreamClient(ChannelMapper channelMapper, SsrfGuard ssrfGuard) {
        this.channelMapper = channelMapper;
        this.ssrfGuard = ssrfGuard;
    }

    public Channel resolveChannel(Long channelId) {
        if (channelId == null) throw new BusinessException("任务插件未绑定渠道，请先配置 channel_id");
        Channel channel = channelMapper.selectById(channelId);
        if (channel == null) throw new BusinessException("任务插件绑定的渠道不存在: " + channelId);
        if (!StringUtils.hasText(channel.getBaseUrl())) throw new BusinessException("渠道缺少 base_url: " + channelId);
        if (!StringUtils.hasText(channel.getKey())) throw new BusinessException("渠道缺少 key: " + channelId);
        return channel;
    }

    public String resolveUrl(Channel channel, String endpoint) {
        if (!StringUtils.hasText(endpoint)) throw new BusinessException("任务接口路径不能为空");
        String url;
        if (endpoint.startsWith("http://") || endpoint.startsWith("https://")) {
            url = endpoint;
        } else {
            String base = channel.getBaseUrl().replaceAll("/+$", "");
            url = endpoint.startsWith("/") ? base + endpoint : base + "/" + endpoint;
        }
        ssrfGuard.validate(url);
        return url;
    }

    public UpstreamResponse get(Channel channel, String url) {
        return send(channel, url, "GET", null, null);
    }

    public UpstreamResponse post(Channel channel, String url, String body, Map<String, String> headers) {
        return send(channel, url, "POST", body, headers);
    }

    private UpstreamResponse send(Channel channel, String url, String method, String body, Map<String, String> headers) {
        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(timeoutSeconds)).build();
            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .header("Authorization", "Bearer " + channel.getKey());
            if ("POST".equals(method)) {
                builder.header("Content-Type", "application/json; charset=utf-8")
                        .POST(HttpRequest.BodyPublishers.ofString(
                                body == null ? "{}" : body, StandardCharsets.UTF_8));
            } else {
                builder.GET();
            }
            if (headers != null) {
                headers.forEach(builder::header);
            }
            HttpResponse<String> resp = client.send(builder.build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            return UpstreamResponse.builder().statusCode(resp.statusCode()).body(resp.body()).build();
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.warn("调用上游任务接口失败 url={} error={}", url, e.getMessage());
            throw new BusinessException("调用上游任务接口失败: " + e.getMessage());
        }
    }
}
