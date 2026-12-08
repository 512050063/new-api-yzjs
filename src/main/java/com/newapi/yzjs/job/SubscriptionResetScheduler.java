package com.newapi.yzjs.job;

import com.newapi.yzjs.service.ISubscriptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 订阅额度周期重置：每 10 分钟检查一次 */
@Slf4j
@Component
public class SubscriptionResetScheduler {

    private final ISubscriptionService subscriptionService;

    public SubscriptionResetScheduler(ISubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @Scheduled(fixedRate = 600000, initialDelay = 60000)
    public void resetQuotas() {
        try {
            int count = subscriptionService.resetExpiredQuotas();
            if (count > 0) log.info("订阅额度重置完成，共 {} 条", count);
        } catch (Exception e) {
            log.error("订阅额度重置失败", e);
        }
    }
}
