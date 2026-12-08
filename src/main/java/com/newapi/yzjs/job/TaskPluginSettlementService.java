package com.newapi.yzjs.job;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.newapi.yzjs.entity.TaskInstance;
import com.newapi.yzjs.entity.TaskPlugin;
import com.newapi.yzjs.enums.ModelCategoryEnum;
import com.newapi.yzjs.service.ITaskInstanceService;
import com.newapi.yzjs.service.ITaskPluginService;
import com.newapi.yzjs.service.TaskBillingService;
import com.newapi.yzjs.task.adapter.TaskPluginAdapter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 任务插件结算服务：轮询终态任务，成功结算、失败退款。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TaskPluginSettlementService {

    private final ITaskInstanceService taskInstanceService;
    private final ITaskPluginService pluginService;
    private final TaskBillingService taskBillingService;
    private final List<TaskPluginAdapter> adapters;

    @Scheduled(fixedRate = 60000, initialDelay = 30000)
    public void settleFinalTasks() {
        List<TaskInstance> pending = taskInstanceService.listPendingSettlement();
        if (pending == null || pending.isEmpty()) return;
        for (TaskInstance instance : pending) {
            try {
                process(instance);
            } catch (Exception e) {
                log.error("[TaskSettlement] 处理任务失败 taskId={}: {}", instance.getTaskId(), e.getMessage());
            }
        }
    }

    private void process(TaskInstance instance) {
        TaskPlugin plugin = pluginService.getByKey(instance.getPluginKey());
        if (plugin == null) {
            log.warn("[TaskSettlement] 插件不存在 plugin={}", instance.getPluginKey());
            return;
        }
        TaskPluginAdapter adapter = adapters.stream()
                .filter(a -> plugin.getAdapterType() != null
                        && plugin.getAdapterType().equalsIgnoreCase(a.adapterType()))
                .findFirst().orElse(null);
        if (adapter == null) return;

        Map<String, Object> status = adapter.status(plugin, instance.getTaskId());
        if (!Boolean.TRUE.equals(status.get("is_final"))) return;

        String state = String.valueOf(status.get("state"));
        boolean success = "success".equalsIgnoreCase(state) || "completed".equalsIgnoreCase(state);
        BigDecimal pre = instance.getPreQuota() == null ? BigDecimal.ZERO : instance.getPreQuota();

        if (success) {
            Long imageCount = null;
            Long videoSeconds = null;
            String resolution = null;
            if (instance.getRequestBody() != null) {
                try {
                    JSONObject req = JSON.parseObject(instance.getRequestBody());
                    if (req.get("n") != null) imageCount = req.getLong("n");
                    if (req.get("duration") != null) videoSeconds = req.getLong("duration");
                    resolution = req.getString("resolution");
                } catch (Exception ignore) { }
            }
            ModelCategoryEnum category = categoryOf(instance);
            BigDecimal actual = taskBillingService.settle(
                    instance.getUserId(), instance.getTokenId(),
                    instance.getUpstreamModel() != null ? instance.getUpstreamModel() : instance.getModelName(),
                    instance.getChannelId(), category, imageCount, videoSeconds, resolution, pre);
            instance.setActualQuota(actual);
            instance.setStatus("success");
        } else {
            taskBillingService.refund(instance.getUserId(), instance.getTokenId(), pre);
            instance.setActualQuota(BigDecimal.ZERO);
            instance.setStatus("failed");
            Object error = status.get("error");
            instance.setFailReason(error == null ? "上游任务失败" : String.valueOf(error));
        }
        instance.setSettled(true);
        instance.setRawStatus(JSON.toJSONString(status));
        Object urls = status.get("result_urls");
        if (urls instanceof JSONArray || urls instanceof List) {
            instance.setResultUrls(JSON.toJSONString(urls));
        }
        taskInstanceService.updateById(instance);
        log.info("[TaskSettlement] 任务结算完成 taskId={}, state={}, actual={}",
                instance.getTaskId(), state, instance.getActualQuota());
    }

    private ModelCategoryEnum categoryOf(TaskInstance instance) {
        String name = instance.getModelName() != null ? instance.getModelName() : instance.getUpstreamModel();
        if (name == null) return ModelCategoryEnum.VISION_VIDEO;
        String n = name.toLowerCase();
        if (n.contains("image") || n.contains("图片") || n.contains("draw")) return ModelCategoryEnum.VISION_IMAGE;
        if (n.contains("tts") || n.contains("speech") || n.contains("music") || n.contains("audio")) return ModelCategoryEnum.VOICE;
        return ModelCategoryEnum.VISION_VIDEO;
    }
}
