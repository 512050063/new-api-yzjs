
package com.newapi.yzjs.service;

import com.newapi.yzjs.entity.dto.PricingContext;

import java.math.BigDecimal;

public interface ITieredBillingService {

    /**
     * 计算阶梯计费总费用
     * <p>
     * 根据模型名称和计费上下文计算阶梯计费的总费用。
     * 未配置阶梯定价时返回 null，由调用方进行降级处理。
     * 异常时记录日志并返回 null。
     * </p>
     *
     * @param modelName 模型名称
     * @param context   计费上下文，封装计费所需的所有参数
     * @return 总费用（元，BigDecimal），未配置或异常返回 null
     */
    BigDecimal calculateCost(String modelName, PricingContext context);

    /**
     * 预估计费（用于预扣费）
     * <p>
     * 内部设置 context.setIsPreEstimate(true) 后调用 calculateCost 方法，
     * 用于请求前的预估扣费场景。
     * </p>
     *
     * @param modelName 模型名称
     * @param context   计费上下文，封装计费所需的所有参数
     * @return 预估费用（元，BigDecimal），未配置或异常返回 null
     */
    BigDecimal calculatePreEstimateCost(String modelName, PricingContext context);

    /**
     * 实际结算计费（用于后结算）
     * <p>
     * 内部设置 context.setIsPreEstimate(false) 后调用 calculateCost 方法，
     * 用于请求完成后的实际结算场景。
     * </p>
     *
     * @param modelName 模型名称
     * @param context   计费上下文，封装计费所需的所有参数
     * @return 实际费用（元，BigDecimal），未配置或异常返回 null
     */
    BigDecimal calculateActualCost(String modelName, PricingContext context);

    /**
     * 判断指定模型是否启用了阶梯定价
     * <p>
     * 查询指定模型是否存在启用状态的阶梯定价配置。
     * </p>
     *
     * @param modelName 模型名称
     * @return true-已启用阶梯定价，false-未启用
     */
    boolean isTieredPricingEnabled(String modelName);

}
