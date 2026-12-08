package com.newapi.yzjs.task.adapter;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 元启媒体生成适配器。
 * 创建：POST /v1/media/generate（信封为 code == 200）
 * 查询：GET /v1/skills/task-status?task_id=...（裸对象，is_final 判定终态）
 */
@Slf4j
@Component
public class YuanqiMediaTaskAdapter implements TaskPluginAdapter {

    public static final String TYPE = "yuanqi_media";
    private static final String DEFAULT_CREATE_ENDPOINT = "/v1/media/generate";
    private static final String DEFAULT_STATUS_ENDPOINT = "/v1/skills/task-status";

    private final TaskUpstreamClient client;
    private final MediaParamsNormalizer mediaParamsNormalizer;

    public YuanqiMediaTaskAdapter(TaskUpstreamClient client, MediaParamsNormalizer mediaParamsNormalizer) {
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
        if (!StringUtils.hasText(model)) throw new BusinessException("元启媒体生成缺少 model");
        if (!StringUtils.hasText(prompt)) throw new BusinessException("元启媒体生成缺少 prompt");

        JSONObject params = toParams(request.get("params"));
        for (Map.Entry<String, Object> entry : request.entrySet()) {
            String key = entry.getKey();
            if ("model".equals(key) || "prompt".equals(key) || "params".equals(key) || "notify_url".equals(key)) continue;
            if (MediaParamsNormalizer.isCommonMediaKey(key)) continue;
            params.put(key, entry.getValue());
        }
        mediaParamsNormalizer.normalizeForYuanqi(params, model, request, channel, client);

        JSONObject body = new JSONObject();
        body.put("model", model);
        body.put("prompt", prompt);
        body.put("params", params);
        String notifyUrl = stringValue(request.get("notify_url"));
        if (!StringUtils.hasText(notifyUrl)) notifyUrl = extraString(plugin, "notify_url");
        if (StringUtils.hasText(notifyUrl)) body.put("notify_url", notifyUrl);

        UpstreamResponse resp = client.post(channel, url, body.toJSONString(), null);
        JSONObject json = resp.json();
        if (json == null || json.getIntValue("code") != 200) {
            throw new BusinessException("元启提交任务失败: " + (json == null ? resp.summary() : errorMessage(json)));
        }

        JSONObject data = json.getJSONObject("data");
        if (data == null) throw new BusinessException("元启提交任务失败: 响应缺少 data");
        String taskId = data.getString("task_id");
        List<String> taskIds = new ArrayList<>();
        JSONArray arr = data.getJSONArray("task_ids");
        if (arr != null) {
            for (int i = 0; i < arr.size(); i++) {
                String id = arr.getString(i);
                if (StringUtils.hasText(id)) taskIds.add(id);
            }
        }
        if (!StringUtils.hasText(taskId) && !taskIds.isEmpty()) taskId = taskIds.get(0);
        if (!StringUtils.hasText(taskId)) throw new BusinessException("元启提交任务失败: 响应缺少 task_id");

        return TaskCreateResult.builder().taskId(taskId).taskIds(taskIds).raw(json).build();
    }

    @Override
    public Map<String, Object> status(TaskPlugin plugin, String taskId) {
        if (!StringUtils.hasText(taskId)) throw new BusinessException("task_id 不能为空");
        Channel channel = client.resolveChannel(plugin.getChannelId());
        String endpoint = StringUtils.hasText(plugin.getStatusEndpoint())
                ? plugin.getStatusEndpoint() : DEFAULT_STATUS_ENDPOINT;
        String encoded = URLEncoder.encode(taskId, StandardCharsets.UTF_8);
        String finalEndpoint;
        if (endpoint.contains("{task_id}")) {
            finalEndpoint = endpoint.replace("{task_id}", encoded);
        } else if (endpoint.contains("{id}")) {
            finalEndpoint = endpoint.replace("{id}", encoded);
        } else if (endpoint.contains("?")) {
            finalEndpoint = endpoint + "&task_id=" + encoded;
        } else {
            finalEndpoint = endpoint + "?task_id=" + encoded;
        }
        UpstreamResponse resp = client.get(channel, client.resolveUrl(channel, finalEndpoint));
        if (resp.getStatusCode() == 404) throw new BusinessException("元启任务不存在: " + taskId);
        JSONObject json = resp.json();
        if (!resp.isSuccess() || json == null) {
            throw new BusinessException("元启查询任务失败: " + resp.summary());
        }
        if (json.containsKey("error") && json.get("error") != null) {
            throw new BusinessException("元启查询任务失败: " + errorMessage(json));
        }

        Map<String, Object> result = new LinkedHashMap<>(json);
        result.put("platform", TYPE);
        result.put("task_id", stringValue(json.get("task_id")) != null ? json.getString("task_id") : taskId);
        result.put("state", json.getString("state"));
        result.put("is_final", json.getBooleanValue("is_final"));
        if (json.get("result_urls") == null) {
            List<String> urls = new ArrayList<>();
            String first = json.getString("result_url");
            if (StringUtils.hasText(first)) urls.add(first);
            result.put("result_urls", urls);
        }
        result.put("raw", new LinkedHashMap<>(json));
        return result;
    }

    private JSONObject toParams(Object value) {
        if (value instanceof JSONObject) return (JSONObject) value;
        if (value instanceof Map) return new JSONObject((Map<String, Object>) value);
        if (value instanceof String) {
            try {
                return JSON.parseObject((String) value);
            } catch (Exception e) {
                throw new BusinessException("元启 params 不是合法 JSON");
            }
        }
        return new JSONObject();
    }

    private String extraString(TaskPlugin plugin, String key) {
        if (!StringUtils.hasText(plugin.getExtraConfig())) return null;
        try {
            JSONObject extra = JSON.parseObject(plugin.getExtraConfig());
            return extra == null ? null : extra.getString(key);
        } catch (Exception e) {
            log.warn("任务插件 extra_config 解析失败 plugin={}", plugin.getPluginKey());
            return null;
        }
    }

    private String stringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private String errorMessage(JSONObject json) {
        Object error = json.get("error");
        if (error != null) return String.valueOf(error);
        String msg = json.getString("msg");
        if (StringUtils.hasText(msg)) return msg;
        msg = json.getString("message");
        return StringUtils.hasText(msg) ? msg : json.toJSONString();
    }
}
