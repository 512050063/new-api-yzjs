package com.newapi.yzjs.relay.channel;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
public class ChannelRuntimeState {

    public enum CircuitState {
        CLOSED, OPEN, HALF_OPEN
    }

    private final Long channelId;

    private volatile CircuitState state = CircuitState.CLOSED;
    private final AtomicInteger consecutiveFailures = new AtomicInteger(0);
    private final AtomicLong openUntilTimestamp = new AtomicLong(0);

    private final AtomicInteger qpsCount = new AtomicInteger(0);
    private final AtomicLong qpsWindowStart = new AtomicLong(0);

    private static final int DEFAULT_FAILURE_THRESHOLD = 5;
    private static final long DEFAULT_COOLDOWN_MS = 60_000L;
    private static final long QPS_WINDOW_MS = 1000L;

    public ChannelRuntimeState(Long channelId) {
        this.channelId = channelId;
    }

    /**
     * 检查渠道是否可用（非熔断状态）
     */
    public boolean isAvailable() {
        checkStateTransition();
        return state != CircuitState.OPEN;
    }

    /**
     * 尝试获取QPS许可
     * @param qpsLimit 渠道QPS限制
     * @return true-获取成功，false-被限流
     */
    public boolean tryAcquireQps(int qpsLimit) {
        long now = System.currentTimeMillis();
        long windowStart = qpsWindowStart.get();

        if (now - windowStart >= QPS_WINDOW_MS) {
            // 窗口过期，重置
            qpsCount.set(0);
            qpsWindowStart.set(now);
        }

        int current = qpsCount.incrementAndGet();
        if (current > qpsLimit) {
            qpsCount.decrementAndGet();
            return false;
        }
        return true;
    }

    /**
     * 记录成功请求
     */
    public void onSuccess() {
        consecutiveFailures.set(0);
        if (state == CircuitState.HALF_OPEN) {
            state = CircuitState.CLOSED;
            log.info("Channel {} circuit breaker CLOSED after successful probe", channelId);
        }
    }

    /**
     * 记录失败请求
     * @param isConfigError 是否为配置错误（401/403等），配置错误不计入熔断
     */
    public void onFailure(boolean isConfigError) {
        if (isConfigError) {
            return;
        }
        int failures = consecutiveFailures.incrementAndGet();
        if (failures >= DEFAULT_FAILURE_THRESHOLD && state == CircuitState.CLOSED) {
            state = CircuitState.OPEN;
            openUntilTimestamp.set(System.currentTimeMillis() + DEFAULT_COOLDOWN_MS);
            log.warn("Channel {} circuit breaker OPEN after {} consecutive failures, cooldown for {}ms",
                    channelId, failures, DEFAULT_COOLDOWN_MS);
        }
        if (state == CircuitState.HALF_OPEN) {
            // 半开状态探测失败，重新打开
            state = CircuitState.OPEN;
            openUntilTimestamp.set(System.currentTimeMillis() + DEFAULT_COOLDOWN_MS);
            log.warn("Channel {} circuit breaker HALF_OPEN probe failed, back to OPEN", channelId);
        }
    }

    private void checkStateTransition() {
        if (state == CircuitState.OPEN) {
            long now = System.currentTimeMillis();
            if (now >= openUntilTimestamp.get()) {
                state = CircuitState.HALF_OPEN;
                log.info("Channel {} circuit breaker HALF_OPEN, allowing probe request", channelId);
            }
        }
    }

    public CircuitState getState() {
        checkStateTransition();
        return state;
    }
}
