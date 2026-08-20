
package com.newapi.yzjs.service;

import com.newapi.yzjs.entity.dto.BillingBreakdown;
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
     * 计算实际结算计费明细（支持渠道专属定价）
     * <p>
     * 实际结算计费明细，未配置阶梯定价时返回 null。与 {@link #calculateActualCost} 使用完全相同的
     * 实际结算语义（内部将 context.setPreEstimate(false)），返回明细中的 totalCost 与
     * {@link #calculateCost} 对同一输入的计算结果严格一致，且明细各行 amount 之和等于 totalCost。
     * </p>
     *
     * @param modelName 模型名称
     * @param channelId 渠道ID，为null时使用全局定价
     * @param context   计费上下文
     * @return 实际结算计费明细（BillingBreakdown）；未配置阶梯定价时返回 null
     */
    BillingBreakdown calculateActualCostDetail(String modelName, Long channelId, PricingContext context);

    /**
     * 判断指定模型是否启用了阶梯定价
     */
    boolean isTieredPricingEnabled(String modelName);

}
