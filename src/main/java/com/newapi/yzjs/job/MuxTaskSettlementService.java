package com.newapi.yzjs.job;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.newapi.yzjs.entity.Channel;
import com.newapi.yzjs.entity.Log;
import com.newapi.yzjs.entity.dto.PricingContext;
import com.newapi.yzjs.enums.ModelCategoryEnum;
import com.newapi.yzjs.service.IBillingService;
import com.newapi.yzjs.service.IChannelService;
import com.newapi.yzjs.service.ILogService;
import com.newapi.yzjs.relay.common.MuxApiUrl;
import com.newapi.yzjs.service.ITieredBillingService;
import com.newapi.yzjs.util.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * MUX 视频任务结算服务
 * 定时轮询待结算的 MUX 任务，根据任务状态进行结算或退款
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MuxTaskSettlementService {

    private final ILogService logService;
    private final IChannelService channelService;
    private final ITieredBillingService tieredBillingService;
    private final IBillingService billingService;

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build();

    /**
     * 定时任务：每 5 分钟执行一次
     * 查询 logs 表中 task_status='0' 且 model_name 为 MUX 模型的任务
     * 调用 MUX API 查询任务状态，根据状态进行结算
     */
    @Scheduled(fixedRate = 300000) // 5 分钟 = 300000 毫秒
    public void settleMuxTasks() {
        log.info("[MuxSettlement] 开始轮询 MUX 待结算任务");
        long start = System.currentTimeMillis();

        try {
            List<Log> pendingLogs = logService.selectPendingMuxTasks();
            if (pendingLogs == null || pendingLogs.isEmpty()) {
                log.info("[MuxSettlement] 没有待结算的 MUX 任务");
                return;
            }

            log.info("[MuxSettlement] 找到 {} 条待结算任务", pendingLogs.size());

            int processedCount = 0;
            int successCount = 0;
            int failedCount = 0;

            for (Log logEntry : pendingLogs) {
                try {
                    boolean result = processMuxTask(logEntry);
                    processedCount++;
                    if (result) {
                        successCount++;
                    } else {
                        failedCount++;
                    }
                } catch (Exception e) {
                    log.error("[MuxSettlement] 处理任务失败，taskId={}: {}", logEntry.getTaskId(), e.getMessage(), e);
                    failedCount++;
                }
            }

            long elapsed = System.currentTimeMillis() - start;
            log.info("[MuxSettlement] 轮询完成，共处理 {} 条，成功 {} 条，失败 {} 条，耗时：{}ms",
                    processedCount, successCount, failedCount, elapsed);

        } catch (Exception e) {
            log.error("[MuxSettlement] 轮询任务执行失败", e);
        }
    }

    /**
     * 处理单个 MUX 任务
     * @param logEntry 日志记录
     * @return true=处理成功，false=处理失败
     */
    private boolean processMuxTask(Log logEntry) {
        String taskId = logEntry.getTaskId();
        Long channelId = logEntry.getChannelId();

        log.info("[MuxSettlement] 处理任务，taskId={}, channelId={}", taskId, channelId);

        // 1. 获取渠道信息（需要 key，所以用 getChannelByIdWithKey）
        Channel channel = channelService.getChannelByIdWithKey(channelId);
        if (channel == null) {
            log.error("[MuxSettlement] 渠道不存在，channelId={}", channelId);
            return false;
        }

        String baseUrl = channel.getBaseUrl();
        String key = channel.getKey();

        if (baseUrl == null || baseUrl.isEmpty()) {
            log.error("[MuxSettlement] 渠道 baseUrl 为空，channelId={}", channelId);
            return false;
        }

        if (key == null || key.isEmpty()) {
            log.error("[MuxSettlement] 渠道 key 为空，channelId={}", channelId);
            return false;
        }

        // 2. 构造请求 URL - 使用 MUX API 路径
        String url = MuxApiUrl.build(baseUrl, "/v3/contents/generations/tasks/" + taskId);

        // 3. 发送 GET 请求查询任务状态
        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + key)
                .get()
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                log.error("[MuxSettlement] 请求失败，taskId={}, code={}", taskId, response.code());
                return false;
            }

            String responseBody = response.body() != null ? response.body().string() : "";
            if (responseBody.isEmpty()) {
                log.error("[MuxSettlement] 响应为空，taskId={}", taskId);
                return false;
            }

            // 4. 解析响应 JSON
            JSONObject jsonResponse = JSONUtil.parseObj(responseBody);

            // MUX API 响应格式：{ "code": "success", "data": { "status": "SUCCESS", "data": { "metadata": { "usage": { "total_tokens": 40435 } } } } }
            String code = jsonResponse.getStr("code");
            if (!"success".equals(code)) {
                log.error("[MuxSettlement] 响应 code 不是 success，taskId={}, code={}", taskId, code);
                return false;
            }

            JSONObject data = jsonResponse.getJSONObject("data");
            if (data == null) {
                log.error("[MuxSettlement] 响应 data 为空，taskId={}", taskId);
                return false;
            }

            // 5. 获取任务状态
            String status = data.getStr("status");
            log.info("[MuxSettlement] 任务状态，taskId={}, status={}", taskId, status);

            // 6. 根据状态处理
            if ("SUCCESS".equals(status) || "completed".equals(status) || "succeeded".equals(status)) {
                return handleSuccessStatus(logEntry, data);
            } else if ("failed".equals(status) || "expired".equals(status) || "cancelled".equals(status)) {
                return handleFailedStatus(logEntry, data);
            } else if ("queued".equals(status) || "running".equals(status)) {
                // 任务进行中，跳过等待下次轮询
                log.info("[MuxSettlement] 任务进行中，跳过等待下次轮询，taskId={}, status={}", taskId, status);
                return true;
            } else {
                log.warn("[MuxSettlement] 未知任务状态，taskId={}, status={}", taskId, status);
                return false;
            }

        } catch (Exception e) {
            log.error("[MuxSettlement] 请求异常，taskId={}: {}", taskId, e.getMessage(), e);
            return false;
        }
    }

    /**
     * 处理任务成功状态 - 根据实际 usage 结算
     */
    private boolean handleSuccessStatus(Log logEntry, JSONObject data) {
        String taskId = logEntry.getTaskId();

        try {
            // 提取 usage 信息
            JSONObject dataData = data.getJSONObject("data");
            Integer totalTokens = null;

            if (dataData != null) {
                JSONObject metadata = dataData.getJSONObject("metadata");
                if (metadata != null) {
                    JSONObject usage = metadata.getJSONObject("usage");
                    if (usage != null) {
                        totalTokens = usage.getInt("total_tokens");
                    }
                }
            }

            log.info("[MuxSettlement] 任务成功，taskId={}, totalTokens={}", taskId, totalTokens);

            // 计算实际 quota
            BigDecimal actualQuota = calculateActualQuota(logEntry, totalTokens);

            // 获取预扣费 quota
            BigDecimal preConsumedQuota = logEntry.getQuota() != null ? logEntry.getQuota() : BigDecimal.ZERO;
            // 使用 billingService.settle 进行结算（多退少补）
            BigDecimal delta = billingService.settle(
                    logEntry.getUserId().longValue(),
                    logEntry.getTokenId(),
                    actualQuota,
                    preConsumedQuota,
                    null
            );

            // 更新日志记录
            logEntry.setCompletionTokens(totalTokens);
            logEntry.setQuota(actualQuota);
            logEntry.setTask_status("1"); // 已执行
            logEntry.setContent("MUX 视频生成成功，实际 quota: " + actualQuota + ", 差额：" + delta);

            boolean updated = logService.updateById(logEntry);
            if (updated) {
                log.info("[MuxSettlement] 结算成功，taskId={}, 实际 quota={}, 预扣费 quota={}, 差额={}",
                        taskId, actualQuota, preConsumedQuota, delta);
                return true;
            } else {
                log.error("[MuxSettlement] 更新日志失败，taskId={}", taskId);
                return false;
            }

        } catch (Exception e) {
            log.error("[MuxSettlement] 处理成功状态异常，taskId={}: {}", taskId, e.getMessage(), e);
            return false;
        }
    }

    /**
     * 处理任务失败状态 - 全额退款
     */
    private boolean handleFailedStatus(Log logEntry, JSONObject data) {
        String taskId = logEntry.getTaskId();

        try {
            // 获取失败原因
            String failReason = data.getStr("fail_reason");
            if (failReason == null || failReason.isEmpty()) {
                failReason = data.getStr("message");
            }
            log.warn("[MuxSettlement] 任务失败，taskId={}, reason={}", taskId, failReason);

            // 获取预扣费 quota
            BigDecimal preConsumedQuota = logEntry.getQuota() != null ? logEntry.getQuota() : BigDecimal.ZERO;

            // 全额退款
            if (preConsumedQuota.compareTo(BigDecimal.ZERO) > 0) {
                billingService.refund(
                        logEntry.getUserId().longValue(),
                        logEntry.getTokenId(),
                        preConsumedQuota,
                        null
                );
            }

            // 更新日志记录
            logEntry.setQuota(BigDecimal.ZERO);
            logEntry.setTask_status("1"); // 已执行
            logEntry.setContent("MUX 视频生成失败：" + (failReason != null ? failReason : "未知原因") + ", 已退款：" + preConsumedQuota);

            boolean updated = logService.updateById(logEntry);
            if (updated) {
                log.info("[MuxSettlement] 失败任务处理成功，taskId={}, 退款金额={}", taskId, preConsumedQuota);
                return true;
            } else {
                log.error("[MuxSettlement] 更新日志失败，taskId={}", taskId);
                return false;
            }

        } catch (Exception e) {
            log.error("[MuxSettlement] 处理失败状态异常，taskId={}: {}", taskId, e.getMessage(), e);
            return false;
        }
    }


    /**
     * 计算quota
     * 从log.other字段解析Pricing对象，根据计费模式计算quota
     *
     * @param logEntry 日志记录
     * @param outToken 输出Token
     * @return 计算后的quota
     */
    private BigDecimal calculateActualQuota(Log logEntry, Integer outToken) {
        String other = logEntry.getOther();

        if (other == null || other.isEmpty()) {
            log.warn("[VideoTaskPolling] other字段为空，使用默认quota=0，logId={}", logEntry.getId());
            return BigDecimal.ZERO;
        }
        // 与 RelayNewController 写入时使用的 Jackson JsonUtil.toJson(actualContext) 保持一致：
        // 优先用 Jackson 反序列化，确保枚举 modelCategory 按 name() 解析（VISION_VIDEO 等），
        // 避免 Hutool JSONUtil.toBean 的 EnumConverter 走 getByCode 时因历史 code=vision 重名或拼写差异抛 ConvertException。
        PricingContext actualContext;
        try {
            actualContext = JsonUtil.toObject(other, PricingContext.class);
            actualContext.setOutputTokens(outToken);
            logEntry.setOther(JsonUtil.toJson(actualContext));
        } catch (Exception e) {
            log.warn("[VideoTaskPolling] PricingContext JSON 解析失败，降级 Hutool + 手动兜底，logId={}, err={}",
                    logEntry.getId(), e.getMessage());
            PricingContext fallback = null;
            try {
                fallback = JSONUtil.toBean(other, PricingContext.class);
            } catch (Exception ex2) {
                log.error("[VideoTaskPolling] Hutool 解析也失败，使用默认 quota=0，logId={}: {}",
                        logEntry.getId(), ex2.getMessage());
                return BigDecimal.ZERO;
            }
            actualContext = fallback;
        }
        if (actualContext == null) {
            log.warn("[VideoTaskPolling] PricingContext 解析为空，使用默认quota=0，logId={}", logEntry.getId());
            return BigDecimal.ZERO;
        }
        // 额外兜底：若 Jackson/Hutool 解析完 modelCategory 仍然为 null（历史脏数据 or 未知枚举字符串），
        // 走枚举的 ModelCategoryEnum.of 重新根据 name/code/别名解析一次，命中不了就按 VISION_VIDEO 默认（当前是视频轮询任务）。
        if (actualContext.getModelCategory() == null) {
            String extractedName = rawExtractModelCategory(other);
            ModelCategoryEnum repaired = ModelCategoryEnum.of(extractedName);
            if (repaired == null) {
                repaired = ModelCategoryEnum.VISION_VIDEO;
            }
            log.warn("[VideoTaskPolling] modelCategory 缺失，修复为 {}，logId={}", repaired, logEntry.getId());
            actualContext.setModelCategory(repaired);
        }
        BigDecimal tieredActualCost = tieredBillingService.calculateActualCost(logEntry.getModelName(), actualContext);
        return tieredActualCost != null ? tieredActualCost : BigDecimal.ZERO;
    }

    /**
     * 从 JSON 字符串中用字符串级别抠出 modelCategory 的原始值。
     * 仅当 Jackson/Hutool 都没正确识别出 modelCategory 时兜底使用（避免整个 calculateActualQuota 被打断）。
     */
    private static String rawExtractModelCategory(String other) {
        if (other == null) return null;
        try {
            int idx = other.indexOf("\"modelCategory\"");
            if (idx < 0) return null;
            int colon = other.indexOf(':', idx);
            if (colon < 0) return null;
            int start = other.indexOf('"', colon);
            if (start < 0) return null;
            int end = other.indexOf('"', start + 1);
            if (end < 0) return null;
            return other.substring(start + 1, end);
        } catch (Exception ignore) {
            return null;
        }
    }


}
