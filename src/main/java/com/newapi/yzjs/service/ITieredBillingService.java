
package com.newapi.yzjs.service;

import com.newapi.yzjs.entity.dto.PricingContext;

import java.math.BigDecimal;

public interface ITieredBillingService {

    /**
     * 计算阶梯计费总费用（使用全局定价）
     */
    BigDecimal calculateCost(String modelName, PricingContext context);

    /**
     * 计算阶梯计费总费用（支持渠道专属定价）
     * @param channelId 渠道ID，为null时使用全局定价
     */
    BigDecimal calculateCost(String modelName, Long channelId, PricingContext context);

    /**
     * 预估计费（使用全局定价）
     */
    BigDecimal calculatePreEstimateCost(String modelName, PricingContext context);

    /**
     * 预估计费（支持渠道专属定价）
     */
    BigDecimal calculatePreEstimateCost(String modelName, Long channelId, PricingContext context);

    /**
     * 实际结算计费（使用全局定价）
     */
    BigDecimal calculateActualCost(String modelName, PricingContext context);

    /**
     * 实际结算计费（支持渠道专属定价）
     */
    BigDecimal calculateActualCost(String modelName, Long channelId, PricingContext context);

    /**
     * 判断指定模型是否启用了阶梯定价
     */
    boolean isTieredPricingEnabled(String modelName);

}
