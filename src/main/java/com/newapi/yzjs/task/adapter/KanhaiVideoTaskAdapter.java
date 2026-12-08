package com.newapi.yzjs.task.adapter;

import com.alibaba.fastjson2.JSONObject;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.entity.Channel;
import com.newapi.yzjs.entity.TaskPlugin;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 看海视频任务适配器。
 * 创建：POST /videos（渠道 base_url 需填 https://yioapp.top/openapi/v1）
 * 查询：GET /videos/{id}，状态 queued/running/completed/failed
 */
@Slf4j
@Component
public class KanhaiVideoTaskAdapter implements TaskPluginAdapter {

    public static final String TYPE = "kanhai_video";
    private static final String DEFAULT_CREATE_ENDPOINT = "/videos";
    private static final String DEFAULT_STATUS_ENDPOINT = "/videos/{id}";

    private final TaskUpstreamClient client;
    private final MediaParamsNormalizer mediaParamsNormalizer;

    public KanhaiVideoTaskAdapter(TaskUpstreamClient client, MediaParamsNormalizer mediaParamsNormalizer) {
        this.client = client;
        this.mediaParamsNormalizer = mediaParamsNormalizer;
    }

    @Override
    public String adapterType() {
        return TYPE;
    }

    @Override
    public TaskCreateResult create(TaskPlugin plugin, Map<String, Object> request) {
        if (request == null) request = new LinkedHashMap<>();
        Channel channel = client.resolveChannel(plugin.getChannelId());
        String url = client.resolveUrl(channel,
                StringUtils.hasText(plugin.getCreateEndpoint()) ? plugin.getCreateEndpoint() : DEFAULT_CREATE_ENDPOINT);

        String model = stringValue(request.get("model"));
        String prompt = stringValue(request.get("prompt"));
        if (!StringUtils.hasText(model)) throw new BusinessException("看海视频任务缺少 model");
        if (!StringUtils.hasText(prompt)) throw new BusinessException("看海视频任务缺少 prompt");

        JSONObject body = new JSONObject();
        body.putAll(request);
        mediaParamsNormalizer.normalizeForKanhai(body);
        String idempotencyKey = stringValue(request.get("idempotency_key"));
        if (!StringUtils.hasText(idempotencyKey)) idempotencyKey = stringValue(request.get("Idempotency-Key"));
        body.remove("idempotency_key");
        body.remove("Idempotency-Key");

        Map<String, String> headers = new HashMap<>();
        if (StringUtils.hasText(idempotencyKey)) headers.put("Idempotency-Key", idempotencyKey);

        UpstreamResponse resp = client.post(channel, url, body.toJSONString(), headers);
        JSONObject json = resp.json();
        if (!resp.isSuccess() || json == null) {
            throw new BusinessException("看海提交任务失败: " + resp.summary());
        }

        String taskId = json.getString("id");
        if (!StringUtils.hasText(taskId)) taskId = json.getString("task_id");
        if (!StringUtils.hasText(taskId) && json.get("data") instanceof JSONObject) {
            JSONObject data = json.getJSONObject("data");
            taskId = data.getString("id");
            if (!StringUtils.hasText(taskId)) taskId = data.getString("task_id");
        }
        if (!StringUtils.hasText(taskId)) throw new BusinessException("看海提交任务失败: 响应缺少任务 id");

        List<String> ids = new ArrayList<>();
        ids.add(taskId);
        return TaskCreateResult.builder().taskId(taskId).taskIds(ids).raw(json).build();
    }

    @Override
    public Map<String, Object> status(TaskPlugin plugin, String taskId) {
        if (!StringUtils.hasText(taskId)) throw new BusinessException("task_id 不能为空");
        Channel channel = client.resolveChannel(plugin.getChannelId());
        String endpoint = StringUtils.hasText(plugin.getStatusEndpoint())
                ? plugin.getStatusEndpoint() : DEFAULT_STATUS_ENDPOINT;
        String encoded = URLEncoder.encode(taskId, StandardCharsets.UTF_8);
        String finalEndpoint;
        if (endpoint.contains("{id}")) {
            finalEndpoint = endpoint.replace("{id}", encoded);
        } else if (endpoint.contains("{task_id}")) {
            finalEndpoint = endpoint.replace("{task_id}", encoded);
        } else {
            finalEndpoint = endpoint.endsWith("/") ? endpoint + encoded : endpoint + "/" + encoded;
        }

        UpstreamResponse resp = client.get(channel, client.resolveUrl(channel, finalEndpoint));
        if (resp.getStatusCode() == 404) throw new BusinessException("看海任务不存在: " + taskId);
        JSONObject json = resp.json();
        if (!resp.isSuccess() || json == null) {
            throw new BusinessException("看海查询任务失败: " + resp.summary());
        }

        String upstreamStatus = json.getString("status");
        boolean isFinal = "completed".equals(upstreamStatus) || "failed".equals(upstreamStatus);
        String state;
        if ("completed".equals(upstreamStatus)) state = "success";
        else if ("failed".equals(upstreamStatus)) state = "failed";
        else if ("running".equals(upstreamStatus)) state = "running";
        else state = "pending";

        List<String> urls = new ArrayList<>();
        String videoUrl = json.getString("video_url");
        if (StringUtils.hasText(videoUrl)) urls.add(videoUrl);

        Map<String, Object> result = new LinkedHashMap<>(json);
        result.put("platform", TYPE);
        result.put("task_id", json.getString("id") != null ? json.getString("id") : taskId);
        result.put("platform_status", upstreamStatus);
        result.put("state", state);
        result.put("is_final", isFinal);
        result.put("result_urls", urls);
        result.put("result_url", urls.isEmpty() ? null : urls.get(0));
        result.put("error", json.getString("failure_reason"));
        result.put("raw", new LinkedHashMap<>(json));
        return result;
    }

    private String stringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }
}
