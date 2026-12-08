package com.newapi.yzjs.service;

import com.newapi.yzjs.entity.dto.PricingContext;
import com.newapi.yzjs.enums.ModelCategoryEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 任务插件计费封装：复用对话链路的额度校验、预扣费、结算、退款。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TaskBillingService {

    private final IBillingService billingService;
    private final ITieredBillingService tieredBillingService;

    public BigDecimal preEstimate(String modelName, Long channelId, ModelCategoryEnum category,
                                  Long imageCount, Long videoSeconds, String resolution) {
        PricingContext context = new PricingContext()
                .setModelCategory(category)
                .setPreEstimate(true)
                .setOutputImageCount(imageCount)
                .setVideoSeconds(videoSeconds)
                .setResolution(resolution);
        BigDecimal cost = tieredBillingService.calculatePreEstimateCost(modelName, channelId, context);
        return cost == null ? BigDecimal.ZERO : cost;
    }

    public void checkAndPreConsume(Long userId, Long tokenId, BigDecimal quota) {
        if (quota == null || quota.compareTo(BigDecimal.ZERO) <= 0) return;
        if (!billingService.checkUserAndTokenQuota(userId, tokenId, quota)) {
            throw new com.newapi.exception.BusinessException("额度不足，无法创建任务");
        }
        billingService.preConsume(userId, tokenId, quota, null);
    }

    public BigDecimal settle(Long userId, Long tokenId, String modelName, Long channelId,
                             ModelCategoryEnum category, Long imageCount, Long videoSeconds,
                             String resolution, BigDecimal preQuota) {
        PricingContext context = new PricingContext()
                .setModelCategory(category)
                .setPreEstimate(false)
                .setOutputImageCount(imageCount)
                .setVideoSeconds(videoSeconds)
                .setResolution(resolution);
        BigDecimal actual = tieredBillingService.calculateActualCost(modelName, channelId, context);
        if (actual == null) actual = preQuota == null ? BigDecimal.ZERO : preQuota;
        BigDecimal pre = preQuota == null ? BigDecimal.ZERO : preQuota;
        billingService.settle(userId, tokenId, actual, pre, null);
        return actual;
    }

    public void refund(Long userId, Long tokenId, BigDecimal quota) {
        if (quota == null || quota.compareTo(BigDecimal.ZERO) <= 0) return;
        billingService.refund(userId, tokenId, quota, null);
    }
}
