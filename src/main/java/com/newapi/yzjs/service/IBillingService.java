
package com.newapi.yzjs.service;

import com.newapi.yzjs.dto.TextQuotaSummary;
import com.newapi.yzjs.dto.openai.Usage;
import com.newapi.yzjs.entity.Log;
import com.newapi.yzjs.entity.Pricing;
import com.newapi.yzjs.entity.User;

import java.math.BigDecimal;
import java.util.Map;

public interface IBillingService {

    BigDecimal calculateQuotaWithPricing(Pricing pricing, int promptTokens, int completionTokens, int imageCount, int audioSeconds, boolean isCached, boolean cacheCreated);

    TextQuotaSummary calculateTextQuotaSummary(Pricing pricing, Usage usage, BigDecimal groupRatio);

    boolean consumeQuota(Long userId, BigDecimal quota, Log log);

    boolean checkQuota(Long userId, BigDecimal quota);


    boolean topUp(Long userId, BigDecimal quota, String reason);

    Pricing getPricing(String modelName);

    Map<String, Object> getBillingInfo(Long userId);



    BigDecimal preConsume(Long userId, Long tokenId, BigDecimal quota, Log log);

    BigDecimal settle(Long userId, Long tokenId, BigDecimal actualQuota, BigDecimal preConsumedQuota, Log log);

    void refund(Long userId, Long tokenId, BigDecimal quota, Log log);

    boolean checkTokenQuota(Long tokenId, BigDecimal quota);

    boolean checkUserAndTokenQuota(Long userId, Long tokenId, BigDecimal quota);
}

