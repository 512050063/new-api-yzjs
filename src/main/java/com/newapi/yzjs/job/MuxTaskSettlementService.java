package com.newapi.yzjs.job;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.newapi.yzjs.entity.Channel;
import com.newapi.yzjs.entity.Log;
import com.newapi.yzjs.entity.Pricing;
import com.newapi.yzjs.service.IBillingService;
import com.newapi.yzjs.service.IChannelService;
import com.newapi.yzjs.service.ILogService;
import com.newapi.yzjs.relay.common.MuxApiUrl;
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
     * 计算实际 quota
     * 根据 Pricing 配置的计费模式计算
     *
     * @param logEntry 日志记录
     * @param totalTokens 总 token 数（从 MUX API 响应中提取）
     * @return 实际 quota
     */
    private BigDecimal calculateActualQuota(Log logEntry, Integer totalTokens) {
        String other = logEntry.getOther();

        if (other == null || other.isEmpty()) {
            log.warn("[MuxSettlement] other 字段为空，使用默认 quota=0, logId={}", logEntry.getId());
            return BigDecimal.ZERO;
        }

        try {
            // 解析 other 字段为 Pricing 对象
            Pricing pricing = JSONUtil.toBean(other, Pricing.class);

            if (pricing == null) {
                log.warn("[MuxSettlement] Pricing 解析失败，使用默认 quota=0, logId={}", logEntry.getId());
                return BigDecimal.ZERO;
            }

            String billingMode = pricing.getBillingMode();
            log.info("[MuxSettlement] 计费模式：{}, logId={}", billingMode, logEntry.getId());

            if ("per_usage".equals(billingMode)) {
                // 按量计费：totalTokens * completionRatio / 1000000
                if (totalTokens == null) {
                    log.warn("[MuxSettlement] totalTokens 为空，无法按量计费，使用默认 quota=0, logId={}", logEntry.getId());
                    return BigDecimal.ZERO;
                }

                BigDecimal completionRatio = pricing.getCompletionRatio();
                if (completionRatio == null) {
                    log.warn("[MuxSettlement] completionRatio 为空，使用默认 quota=0, logId={}", logEntry.getId());
                    return BigDecimal.ZERO;
                }

                // quota = totalTokens * completionRatio / 1000000
                BigDecimal quota = BigDecimal.valueOf(totalTokens)
                        .multiply(completionRatio)
                        .divide(BigDecimal.valueOf(1000000), 6, BigDecimal.ROUND_HALF_UP);

                log.info("[MuxSettlement] 按量计费，totalTokens={}, completionRatio={}, quota={}",
                        totalTokens, completionRatio, quota);
                return quota;

            } else if ("per_request".equals(billingMode)) {
                // 按次计费：modelPrice
                BigDecimal modelPrice = pricing.getModelPrice();
                if (modelPrice == null) {
                    log.warn("[MuxSettlement] modelPrice 为空，使用默认 quota=0, logId={}", logEntry.getId());
                    return BigDecimal.ZERO;
                }

                log.info("[MuxSettlement] 按次计费，modelPrice={}, quota={}", modelPrice, modelPrice);
                return modelPrice;

            } else {
                log.warn("[MuxSettlement] 未知计费模式：{}, 使用默认 quota=0, logId={}", billingMode, logEntry.getId());
                return BigDecimal.ZERO;
            }

        } catch (Exception e) {
            log.error("[MuxSettlement] Pricing 解析异常，使用默认 quota=0, logId={}: {}",
                    logEntry.getId(), e.getMessage(), e);
            return BigDecimal.ZERO;
        }
    }
}
