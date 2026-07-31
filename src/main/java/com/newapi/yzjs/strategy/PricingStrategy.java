package com.newapi.yzjs.strategy;

import com.newapi.yzjs.entity.dto.PricingContext;
import com.newapi.yzjs.entity.dto.TieredPricingFullDto;

import java.math.BigDecimal;

public interface PricingStrategy {

    /**
     * 计算费用
     * <p>
     * 根据定价配置和计费上下文计算总费用
     * </p>
     *
     * @param pricingConfig 完整定价配置
     * @param context       计费上下文，封装计费所需的所有参数
     * @return 总费用（元，BigDecimal）
     */
    BigDecimal calculateCost(TieredPricingFullDto pricingConfig, PricingContext context);

}
