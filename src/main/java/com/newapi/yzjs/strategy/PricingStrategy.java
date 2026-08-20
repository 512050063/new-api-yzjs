package com.newapi.yzjs.strategy;

import com.newapi.yzjs.entity.dto.PricingContext;
import com.newapi.yzjs.entity.dto.StrategyCostDetail;
import com.newapi.yzjs.entity.dto.TieredPricingFullDto;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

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

    /**
     * 计算费用明细
     * <p>
     * 默认实现仅返回 totalCost（复用 {@link #calculateCost}），items 为空列表。
     * 各具体策略可按业务覆盖并生成逐行计费明细。
     * </p>
     *
     * @param pricingConfig 完整定价配置
     * @param context       计费上下文，封装计费所需的所有参数
     * @return 策略层计算结果（totalCost + 逐行计费明细）
     */
    default StrategyCostDetail calculateCostDetail(TieredPricingFullDto pricingConfig, PricingContext context) {
        return StrategyCostDetail.builder()
                .totalCost(calculateCost(pricingConfig, context))
                .items(Collections.emptyList())
                .build();
    }

}
