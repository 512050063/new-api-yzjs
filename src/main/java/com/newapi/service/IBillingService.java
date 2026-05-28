
package com.newapi.service;

import com.newapi.entity.Log;
import com.newapi.entity.Pricing;
import com.newapi.entity.User;

import java.util.Map;

public interface IBillingService {

    int calculateQuota(String modelName, int promptTokens, int completionTokens, int imageCount, int audioSeconds, boolean isCached, boolean cacheCreated);

    int calculateQuotaWithPricing(Pricing pricing, int promptTokens, int completionTokens, int imageCount, int audioSeconds, boolean isCached, boolean cacheCreated);

    boolean consumeQuota(Long userId, int quota, Log log);

    boolean checkQuota(Long userId, int quota);

    boolean checkAndConsumeQuota(Long userId, int quota, Log log);

    void refundQuota(Long userId, int quota, Log log);

    boolean topUp(Long userId, int quota, String reason);

    int getUserQuota(Long userId);

    int getUserUsedQuota(Long userId);

    void createLog(Log log);

    Pricing getPricing(String modelName);

    Map<String, Object> getBillingInfo(Long userId);

    double quotaToCurrency(int quota);

    int currencyToQuota(double amount);
}

