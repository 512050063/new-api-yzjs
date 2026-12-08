package com.newapi.yzjs.controller;

import com.alibaba.fastjson2.JSON;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.entity.TaskInstance;
import com.newapi.yzjs.entity.TaskPlugin;
import com.newapi.yzjs.enums.ModelCategoryEnum;
import com.newapi.yzjs.service.ITaskInstanceService;
import com.newapi.yzjs.service.ITaskPluginService;
import com.newapi.yzjs.service.TaskBillingService;
import com.newapi.yzjs.task.adapter.TaskCreateResult;
import com.newapi.yzjs.task.adapter.TaskPluginAdapter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 对外任务插件接口（/v1/tasks/*）。
 * 创建任务时复用渠道密钥、预扣额度并落库；状态查询校验归属。
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/v1/tasks")
@Tag(name = "任务插件（公开）", description = "通用任务插件对外接口")
public class TaskPluginPublicController {

    private final ITaskPluginService pluginService;
    private final ITaskInstanceService taskInstanceService;
    private final TaskBillingService taskBillingService;
    private final List<TaskPluginAdapter> adapters;

    @Operation(summary = "查询插件信息")
    @GetMapping("/{pluginKey}")
    public Map<String, Object> info(@PathVariable String pluginKey) {
        TaskPlugin plugin = requirePlugin(pluginKey);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("plugin_key", plugin.getPluginKey());
        result.put("name", plugin.getName());
        result.put("description", plugin.getDescription());
        result.put("models", plugin.getModels());
        result.put("usage_fields", plugin.getUsageFields());
        result.put("billing_expr", plugin.getBillingExpr());
        result.put("adapter_type", plugin.getAdapterType());
        result.put("channel_id", plugin.getChannelId());
        result.put("create_endpoint", plugin.getCreateEndpoint());
        result.put("status_endpoint", plugin.getStatusEndpoint());
        result.put("version", plugin.getVersion());
        return result;
    }

    @Operation(summary = "创建任务")
    @PostMapping("/{pluginKey}")
    public Map<String, Object> create(@PathVariable String pluginKey,
                                      @RequestBody(required = false) Map<String, Object> request,
                                      HttpServletRequest httpRequest) {
        TaskPlugin plugin = requirePlugin(pluginKey);
        Long userId = attributeLong(httpRequest, "user_id");
        Long tokenId = attributeLong(httpRequest, "token_id");
        if (userId == null) throw new BusinessException("请先使用有效的 API Token 调用任务接口");

        Map<String, Object> body = request == null ? new LinkedHashMap<>() : new LinkedHashMap<>(request);
        String modelName = stringValue(body.get("model"));
        if (modelName == null) modelName = stringValue(body.get("upstream_model"));

        // 预扣费：按阶梯定价估算；未配置定价时预扣 0
        ModelCategoryEnum category = categoryOf(body);
        Long imageCount = numberValue(body.get("n")) != null ? numberValue(body.get("n")).longValue() : 1L;
        Long videoSeconds = numberValue(body.get("duration")) != null ? numberValue(body.get("duration")).longValue() : null;
        String resolution = stringValue(body.get("resolution"));
        BigDecimal preQuota = taskBillingService.preEstimate(
                modelName, plugin.getChannelId(), category, imageCount, videoSeconds, resolution);
        taskBillingService.checkAndPreConsume(userId, tokenId, preQuota);

        String upstreamModel = resolveUpstreamModel(body, modelName, plugin, userId);
        body.put("model", upstreamModel);

        TaskCreateResult created;
        try {
            created = adapterFor(plugin).create(plugin, body);
        } catch (RuntimeException e) {
            taskBillingService.refund(userId, tokenId, preQuota);
            throw e;
        }

        // 落库：每个 task_id 一条记录
        List<String> taskIds = created.safeTaskIds();
        for (String taskId : taskIds) {
            TaskInstance instance = new TaskInstance();
            instance.setTaskId(taskId);
            instance.setPluginKey(plugin.getPluginKey());
            instance.setAdapterType(plugin.getAdapterType());
            instance.setUserId(userId);
            instance.setTokenId(tokenId);
            instance.setModelName(modelName);
            instance.setUpstreamModel(upstreamModel);
            instance.setChannelId(plugin.getChannelId());
            instance.setStatus("pending");
            instance.setIsFinal(false);
            instance.setPreQuota(preQuota);
            instance.setActualQuota(BigDecimal.ZERO);
            instance.setSettled(false);
            instance.setRequestBody(JSON.toJSONString(body));
            taskInstanceService.create(instance);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("task_id", created.getTaskId());
        result.put("task_ids", taskIds);
        result.put("model", modelName);
        result.put("pre_quota", preQuota);
        result.put("raw", created.getRaw());
        return result;
    }

    @Operation(summary = "查询任务状态")
    @GetMapping("/{pluginKey}/{taskId}")
    public Map<String, Object> taskStatus(@PathVariable String pluginKey,
                                          @PathVariable String taskId,
                                          HttpServletRequest httpRequest) {
        TaskPlugin plugin = requirePlugin(pluginKey);
        Long userId = attributeLong(httpRequest, "user_id");
        TaskInstance instance = taskInstanceService.getByPluginAndTask(pluginKey, taskId);
        if (instance != null && userId != null && !userId.equals(instance.getUserId())) {
            throw new BusinessException("无权查询该任务");
        }
        Map<String, Object> status = adapterFor(plugin).status(plugin, taskId);
        if (instance != null && userId != null) {
            String state = stringValue(status.get("state"));
            boolean isFinal = Boolean.TRUE.equals(status.get("is_final"));
            instance.setStatus(state != null ? state : "pending");
            instance.setIsFinal(isFinal);
            instance.setRawStatus(JSON.toJSONString(status));
            Object urls = status.get("result_urls");
            if (urls != null) instance.setResultUrls(JSON.toJSONString(urls));
            taskInstanceService.updateById(instance);
        }
        return status;
    }

    private TaskPlugin requirePlugin(String pluginKey) {
        TaskPlugin plugin = pluginService.getByKey(pluginKey);
        if (plugin == null) throw new BusinessException("任务插件不存在或未启用: " + pluginKey);
        return plugin;
    }

    private TaskPluginAdapter adapterFor(TaskPlugin plugin) {
        if (plugin.getAdapterType() == null || plugin.getAdapterType().isBlank()) {
            throw new BusinessException("任务插件未配置适配器: " + plugin.getPluginKey());
        }
        return adapters.stream()
                .filter(adapter -> plugin.getAdapterType().equalsIgnoreCase(adapter.adapterType()))
                .findFirst()
                .orElseThrow(() -> new BusinessException("不支持的任务插件适配器: " + plugin.getAdapterType()));
    }

    private String resolveUpstreamModel(Map<String, Object> body, String modelName, TaskPlugin plugin, Long userId) {
        String upstream = stringValue(body.get("upstream_model"));
        if (upstream == null && modelName != null) {
            // 模型映射：优先按插件 models 字段中 "public=upstream" 解析
            String models = plugin.getModels();
            if (models != null) {
                for (String mapping : models.split("[,\\r\\n]+")) {
                    String m = mapping.trim();
                    int sep = m.indexOf('=');
                    if (sep > 0 && m.substring(0, sep).trim().equals(modelName)) {
                        upstream = m.substring(sep + 1).trim();
                        break;
                    }
                }
            }
        }
        return upstream != null ? upstream : modelName;
    }

    private ModelCategoryEnum categoryOf(Map<String, Object> body) {
        String category = stringValue(body.get("category"));
        if ("image".equalsIgnoreCase(category)) return ModelCategoryEnum.VISION_IMAGE;
        if ("video".equalsIgnoreCase(category)) return ModelCategoryEnum.VISION_VIDEO;
        // 从模型名/参数推断
        String model = stringValue(body.get("model"));
        if (model != null) {
            String m = model.toLowerCase();
            if (m.contains("image") || m.contains("图片") || m.contains("draw")) return ModelCategoryEnum.VISION_IMAGE;
            if (m.contains("video") || m.contains("视频") || m.contains("seedance") || m.contains("wan")) return ModelCategoryEnum.VISION_VIDEO;
            if (m.contains("tts") || m.contains("speech") || m.contains("music") || m.contains("audio")) return ModelCategoryEnum.VOICE;
        }
        return ModelCategoryEnum.VISION_VIDEO;
    }

    private Long attributeLong(HttpServletRequest request, String name) {
        Object v = request.getAttribute(name);
        if (v == null) return null;
        if (v instanceof Number) return ((Number) v).longValue();
        try { return Long.valueOf(String.valueOf(v)); } catch (Exception e) { return null; }
    }

    private String stringValue(Object v) { return v == null ? null : String.valueOf(v); }

    private Number numberValue(Object v) {
        if (v instanceof Number) return (Number) v;
        if (v == null) return null;
        try { return new BigDecimal(String.valueOf(v)); } catch (Exception e) { return null; }
    }
}
