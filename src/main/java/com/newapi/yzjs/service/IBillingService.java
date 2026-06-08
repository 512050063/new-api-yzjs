
package com.newapi.yzjs.service;

import com.newapi.yzjs.dto.TextQuotaSummary;
import com.newapi.yzjs.dto.openai.Usage;
import com.newapi.yzjs.entity.Log;
import com.newapi.yzjs.entity.Pricing;
import com.newapi.yzjs.entity.User;

import java.math.BigDecimal;
import java.util.Map;

public interface IBillingService {

    int calculateQuotaWithPricing(Pricing pricing, int promptTokens, int completionTokens, int imageCount, int audioSeconds, boolean isCached, boolean cacheCreated);

    TextQuotaSummary calculateTextQuotaSummary(Pricing pricing, Usage usage, BigDecimal groupRatio);

    boolean consumeQuota(Long userId, int quota, Log log);

    boolean checkQuota(Long userId, int quota);


    boolean topUp(Long userId, int quota, String reason);

    Pricing getPricing(String modelName);

    Map<String, Object> getBillingInfo(Long userId);

    double quotaToCurrency(int quota);

    int currencyToQuota(double amount);

    int preConsume(Long userId, Long tokenId, int quota, Log log);

    int settle(Long userId, Long tokenId, int actualQuota, int preConsumedQuota, Log log);

    void refund(Long userId, Long tokenId, int quota, Log log);

    boolean checkTokenQuota(Long tokenId, int quota);

    boolean checkUserAndTokenQuota(Long userId, Long tokenId, int quota);
}

