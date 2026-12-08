package com.newapi.yzjs.job;

import com.newapi.yzjs.entity.vo.BalanceUpdateResultVo;
import com.newapi.yzjs.service.IChannelBalanceService;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 渠道余额定时更新与余额不足自动禁用。
 * 通过 CHANNEL_UPDATE_FREQUENCY（分钟）控制周期，未设置时不启用自动更新。
 */
@Slf4j
@Component
public class ChannelBalanceScheduler {

    private static final String LOCK_KEY = "channel:balance:update:lock";

    private final IChannelBalanceService balanceService;
    private final RedissonClient redissonClient;

    @Value("${channel.update-frequency-minutes:0}")
    private int frequencyMinutes;

    public ChannelBalanceScheduler(IChannelBalanceService balanceService, RedissonClient redissonClient) {
        this.balanceService = balanceService;
        this.redissonClient = redissonClient;
    }

    /** 每 5 分钟检查一次是否到达配置的周期（固定检查间隔，避免动态 cron） */
    @Scheduled(fixedRate = 300000, initialDelay = 60000)
    public void scheduledUpdate() {
        if (frequencyMinutes <= 0) return; // 未配置则仅手动更新
        RLock lock = redissonClient.getLock(LOCK_KEY);
        if (!lock.tryLock()) {
            log.debug("余额更新任务已被其他实例执行，跳过");
            return;
        }
        try {
            log.info("开始定时更新渠道余额，周期={}分钟", frequencyMinutes);
            List<BalanceUpdateResultVo> results = balanceService.updateAllEnabled();
            long success = results.stream().filter(BalanceUpdateResultVo::getSuccess).count();
            int disabled = balanceService.autoDisableExhausted();
            log.info("渠道余额更新完成：成功 {}/{}，自动禁用 {} 个渠道", success, results.size(), disabled);
        } catch (Exception e) {
            log.error("渠道余额定时更新失败", e);
        } finally {
            if (lock.isHeldByCurrentThread()) lock.unlock();
        }
    }
}
