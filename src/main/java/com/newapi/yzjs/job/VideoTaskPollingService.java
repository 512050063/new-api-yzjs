package com.newapi.yzjs.job;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.newapi.yzjs.entity.Channel;
import com.newapi.yzjs.entity.Log;
import com.newapi.yzjs.entity.Pricing;
import com.newapi.yzjs.entity.User;
import com.newapi.yzjs.service.IChannelService;
import com.newapi.yzjs.service.ILogService;
import com.newapi.yzjs.service.IUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 视频任务轮询定时任务服务
 * 每5分钟执行一次，获取视频任务状态并计算quota
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VideoTaskPollingService {

    private final ILogService logService;
    private final IChannelService channelService;
    private final IUserService userService;

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build();

    /**
     * 定时任务：每5分钟执行一次
     * 查询logs中taskId不为空且task_status为'0'的记录
     * 远程调用获取任务状态，计算quota并更新
     */
    @Scheduled(fixedRate = 300000) // 5分钟 = 300000毫秒
    public void pollVideoTasks() {
        log.info("[VideoTaskPolling] 开始轮询视频任务");
        long start = System.currentTimeMillis();

        try {
            // 1. 查询待处理的视频任务
            List<Log> pendingLogs = logService.selectPendingVideoTasks();
            if (pendingLogs == null || pendingLogs.isEmpty()) {
                log.info("[VideoTaskPolling] 没有待处理的视频任务");
                return;
            }

            log.info("[VideoTaskPolling] 找到 {} 条待处理任务", pendingLogs.size());

            int processedCount = 0;
            int successCount = 0;
            int failedCount = 0;
            int skippedCount = 0;

            // 2. 逐条处理
            for (Log logEntry : pendingLogs) {
                try {
                    boolean result = processLogEntry(logEntry);
                    processedCount++;
                    if (result) {
                        successCount++;
                    } else {
                        failedCount++;
                    }
                } catch (Exception e) {
                    log.error("[VideoTaskPolling] 处理任务失败，taskId={}: {}", logEntry.getTaskId(), e.getMessage(), e);
                    failedCount++;
                }
            }

            long elapsed = System.currentTimeMillis() - start;
            log.info("[VideoTaskPolling] 轮询完成，共处理 {} 条，成功 {} 条，失败 {} 条，跳过 {} 条，耗时: {}ms",
                    processedCount, successCount, failedCount, skippedCount, elapsed);

        } catch (Exception e) {
            log.error("[VideoTaskPolling] 轮询任务执行失败", e);
        }
    }

    /**
     * 处理单条日志记录
     * @param logEntry 日志记录
     * @return true=处理成功，false=处理失败
     */
    private boolean processLogEntry(Log logEntry) {
        String taskId = logEntry.getTaskId();
        Long channelId = logEntry.getChannelId();

        log.info("[VideoTaskPolling] 处理任务，taskId={}, channelId={}", taskId, channelId);

        // 1. 获取渠道信息
        Channel channel = channelService.getById(channelId);
        if (channel == null) {
            log.error("[VideoTaskPolling] 渠道不存在，channelId={}", channelId);
            return false;
        }

        String baseUrl = channel.getBaseUrl();
        String key = channel.getKey();

        if (baseUrl == null || baseUrl.isEmpty()) {
            log.error("[VideoTaskPolling] 渠道baseUrl为空，channelId={}", channelId);
            return false;
        }

        if (key == null || key.isEmpty()) {
            log.error("[VideoTaskPolling] 渠道key为空，channelId={}", channelId);
            return false;
        }

        // 2. 构造请求URL
        String url = baseUrl + "/v1/video/generations/" + taskId;

        // 3. 发送GET请求
        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + key)
                .get()
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                log.error("[VideoTaskPolling] 请求失败，taskId={}, code={}", taskId, response.code());
                return false;
            }

            String responseBody = response.body() != null ? response.body().string() : "";
            if (responseBody.isEmpty()) {
                log.error("[VideoTaskPolling] 响应为空，taskId={}", taskId);
                return false;
            }

            // 4. 解析响应JSON
            JSONObject jsonResponse = JSONUtil.parseObj(responseBody);

            // 检查code是否为success
            String code = jsonResponse.getStr("code");
            if (!"success".equals(code)) {
                log.error("[VideoTaskPolling] 响应code不是success，taskId={}, code={}", taskId, code);
                return false;
            }

            JSONObject data = jsonResponse.getJSONObject("data");
            if (data == null) {
                log.error("[VideoTaskPolling] 响应data为空，taskId={}", taskId);
                return false;
            }

            // 5. 获取任务状态
            String status = data.getStr("status");
            log.info("[VideoTaskPolling] 任务状态，taskId={}, status={}", taskId, status);

            // 6. 根据状态处理
            if ("SUCCESS".equals(status)) {
                return handleSuccessStatus(logEntry, data);
            } else if ("FAILED".equals(status)) {
                return handleFailedStatus(logEntry, data);
            } else if ("PENDING".equals(status) || "RUNNING".equals(status)) {
                // 任务进行中，跳过等待下次轮询
                log.info("[VideoTaskPolling] 任务进行中，跳过等待下次轮询，taskId={}, status={}", taskId, status);
                return true; // 不算失败
            } else {
                log.warn("[VideoTaskPolling] 未知任务状态，taskId={}, status={}", taskId, status);
                return false;
            }

        } catch (Exception e) {
            log.error("[VideoTaskPolling] 请求异常，taskId={}: {}", taskId, e.getMessage(), e);
            return false;
        }
    }

    /**
     * 处理任务成功状态
     */
    private boolean handleSuccessStatus(Log logEntry, JSONObject data) {
        String taskId = logEntry.getTaskId();

        try {
            // 提取视频URL和时长
            JSONObject dataData = data.getJSONObject("data");
            if (dataData == null) {
                log.error("[VideoTaskPolling] data.data为空，taskId={}", taskId);
                return false;
            }
            Integer totalTokens = null;
            String videoUrl = dataData.getStr("url");

            JSONObject usage = dataData.getJSONObject("usage");
            if (usage != null) {
                totalTokens = usage.getInt("total_tokens");
            }



            log.info("[VideoTaskPolling] 任务成功，taskId={}, videoUrl={}, quota={}",
                    taskId, videoUrl, totalTokens);

            // 计算quota
            BigDecimal quota = calculateQuota(logEntry, totalTokens);

            // 扣减用户账户余额
            boolean quotaDeducted = deductUserQuota(logEntry.getUserId(), quota);

            // 更新日志记录
            logEntry.setCompletionTokens(totalTokens);
            logEntry.setQuota(quota);
            logEntry.setTask_status("1"); // 已执行
            logEntry.setContent("视频生成成功，URL: " + videoUrl);

            boolean updated = logService.updateById(logEntry);
            if (updated) {
                log.info("[VideoTaskPolling] 更新成功，taskId={}, quota={}, 用户扣减={}", taskId, quota, quotaDeducted);
                return true;
            } else {
                log.error("[VideoTaskPolling] 更新失败，taskId={}", taskId);
                return false;
            }

        } catch (Exception e) {
            log.error("[VideoTaskPolling] 处理成功状态异常，taskId={}: {}", taskId, e.getMessage(), e);
            return false;
        }
    }

    /**
     * 扣减用户账户余额
     * @param userId 用户ID
     * @param quota 需要扣减的quota值
     * @return true=扣减成功，false=扣减失败
     */
    private boolean deductUserQuota(Integer userId, BigDecimal quota) {
        if (userId == null) {
            log.warn("[VideoTaskPolling] userId为空，跳过用户余额扣减");
            return false;
        }

        if (quota == null || quota.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("[VideoTaskPolling] quota无效，跳过用户余额扣减，userId={}, quota={}", userId, quota);
            return false;
        }

        try {
            // 获取用户信息
            User user = userService.getById(userId);
            if (user == null) {
                log.error("[VideoTaskPolling] 用户不存在，跳过余额扣减，userId={}", userId);
                return false;
            }

            // 扣减quota（减少余额）
            BigDecimal currentQuota = user.getQuota() != null ? user.getQuota() : BigDecimal.ZERO;
            BigDecimal newQuota = currentQuota.subtract(quota);
            user.setQuota(newQuota);

            // 增加usedQuota（增加已用配额）
            BigDecimal currentUsedQuota = user.getUsedQuota() != null ? user.getUsedQuota() : BigDecimal.ZERO;
            BigDecimal newUsedQuota = currentUsedQuota.add(quota);
            user.setUsedQuota(newUsedQuota);

            // 更新用户信息
            boolean updated = userService.updateById(user);
            if (updated) {
                log.info("[VideoTaskPolling] 用户余额扣减成功，userId={}, 扣减quota={}, 原quota={}, 新quota={}, 原usedQuota={}, 新usedQuota={}",
                        userId, quota, currentQuota, newQuota, currentUsedQuota, newUsedQuota);
                return true;
            } else {
                log.error("[VideoTaskPolling] 用户余额扣减失败，userId={}", userId);
                return false;
            }

        } catch (Exception e) {
            log.error("[VideoTaskPolling] 用户余额扣减异常，userId={}: {}", userId, e.getMessage(), e);
            return false;
        }
    }

    /**
     * 处理任务失败状态
     */
    private boolean handleFailedStatus(Log logEntry, JSONObject data) {
        String taskId = logEntry.getTaskId();

        try {
            // 获取失败原因
            String failReason = data.getStr("fail_reason");
            log.warn("[VideoTaskPolling] 任务失败，taskId={}, reason={}", taskId, failReason);

            // 更新日志记录：quota为0，task_status为1，记录失败原因
            logEntry.setQuota(BigDecimal.ZERO);
            logEntry.setTask_status("1"); // 已执行
            logEntry.setContent("视频生成失败: " + (failReason != null ? failReason : "未知原因"));

            boolean updated = logService.updateById(logEntry);
            if (updated) {
                log.info("[VideoTaskPolling] 失败任务更新成功，taskId={}", taskId);
                return true;
            } else {
                log.error("[VideoTaskPolling] 失败任务更新失败，taskId={}", taskId);
                return false;
            }

        } catch (Exception e) {
            log.error("[VideoTaskPolling] 处理失败状态异常，taskId={}: {}", taskId, e.getMessage(), e);
            return false;
        }
    }

    /**
     * 计算quota
     * 从log.other字段解析Pricing对象，根据计费模式计算quota
     *
     * @param logEntry 日志记录
     * @param outToken 输出日志
     * @return 计算后的quota
     */
    private BigDecimal calculateQuota(Log logEntry, Integer outToken) {
        String other = logEntry.getOther();

        if (other == null || other.isEmpty()) {
            log.warn("[VideoTaskPolling] other字段为空，使用默认quota=0，logId={}", logEntry.getId());
            return BigDecimal.ZERO;
        }

        try {
            // 解析other字段为Pricing对象
            Pricing pricing = JSONUtil.toBean(other, Pricing.class);

            if (pricing == null) {
                log.warn("[VideoTaskPolling] Pricing解析失败，使用默认quota=0，logId={}", logEntry.getId());
                return BigDecimal.ZERO;
            }

            String billingMode = pricing.getBillingMode();
            log.info("[VideoTaskPolling] 计费模式: {}, logId={}", billingMode, logEntry.getId());

            if ("per_usage".equals(billingMode)) {
                // 按量计费：duration * modelRatio * 1000
                if (outToken == null) {
                    log.warn("[VideoTaskPolling] 时长为空，无法按量计费，使用默认quota=0，logId={}", logEntry.getId());
                    return BigDecimal.ZERO;
                }

                BigDecimal completionRatio = pricing.getCompletionRatio().divide(BigDecimal.valueOf(1000*1000));
                if (completionRatio == null) {
                    log.warn("[VideoTaskPolling] modelRatio为空，使用默认quota=0，logId={}", logEntry.getId());
                    return BigDecimal.ZERO;
                }

                // quota = duration * modelRatio * 1000
                BigDecimal quota = BigDecimal.valueOf(outToken).multiply(completionRatio);

                log.info("[VideoTaskPolling] 按量计费，outToken={}s, modelRatio={}, quota={}",
                        outToken, completionRatio, quota);
                return quota;

            } else if ("per_request".equals(billingMode)) {
                // 按次计费：modelPrice * 1000
                BigDecimal modelPrice = pricing.getModelPrice();
                if (modelPrice == null) {
                    log.warn("[VideoTaskPolling] modelPrice为空，使用默认quota=0，logId={}", logEntry.getId());
                    return BigDecimal.ZERO;
                }

                // quota = modelPrice * 1000
                BigDecimal quota = modelPrice;

                log.info("[VideoTaskPolling] 按次计费，modelPrice={}, quota={}", modelPrice, quota);
                return quota;

            } else {
                log.warn("[VideoTaskPolling] 未知计费模式: {}，使用默认quota=0，logId={}", billingMode, logEntry.getId());
                return BigDecimal.ZERO;
            }

        } catch (Exception e) {
            log.error("[VideoTaskPolling] Pricing解析异常，使用默认quota=0，logId={}: {}",
                    logEntry.getId(), e.getMessage(), e);
            return BigDecimal.ZERO;
        }
    }
}
