package com.newapi.yzjs.service.impl;

import com.newapi.yzjs.entity.TieredPricing;
import com.newapi.yzjs.entity.TieredPricingRateRule;
import com.newapi.yzjs.entity.dto.PricingContext;
import com.newapi.yzjs.entity.dto.TieredPricingFullDto;
import com.newapi.yzjs.enums.ModelCategoryEnum;
import com.newapi.yzjs.enums.PricingModeEnum;
import com.newapi.yzjs.service.ITieredBillingService;
import com.newapi.yzjs.service.ITieredPricingQueryService;
import com.newapi.yzjs.strategy.PricingStrategy;
import com.newapi.yzjs.strategy.PricingStrategyFactory;
import com.newapi.yzjs.util.RateRuleCalculator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class TieredBillingServiceImpl implements ITieredBillingService {

    @Autowired
    private ITieredPricingQueryService tieredPricingQueryService;

    @Autowired
    private PricingStrategyFactory pricingStrategyFactory;

    @Override
    public boolean isTieredPricingEnabled(String modelName) {
        return tieredPricingQueryService.hasTieredPricing(modelName);
    }

    @Override
    public BigDecimal calculateCost(String modelName, PricingContext context) {
        return calculateCost(modelName, null, context);
    }

    @Override
    public BigDecimal calculateCost(String modelName, Long channelId, PricingContext context) {
        try {
            if (!StringUtils.hasText(modelName) || context == null) {
                log.warn("计算费用参数不合法，modelName: {}, channelId: {}, context: {}", modelName, channelId, context);
                return null;
            }

            TieredPricingFullDto pricingConfig = tieredPricingQueryService.getFullPricingByModelNameAndChannel(modelName, channelId);
            if (pricingConfig == null || pricingConfig.getPricing() == null) {
                log.info("模型[{}]渠道[{}]未配置阶梯定价，返回null由调用方降级", modelName, channelId);
                return null;
            }

            TieredPricing pricing = pricingConfig.getPricing();
            PricingModeEnum pricingMode = PricingModeEnum.getByCode(pricing.getPricingMode());

            // 计算费率系数（对所有计费模式生效）
            List<TieredPricingRateRule> rateRules = pricingConfig.getRateRules();
            Date settleTime = context != null ? context.getRequestTime() : null;
            BigDecimal rateMultiplier = RateRuleCalculator.calcTotalMultiplier(rateRules, settleTime);

            if (pricingMode == PricingModeEnum.PER_CALL) {
                BigDecimal perCallPrice = pricing.getPerCallPrice();
                if (perCallPrice == null) perCallPrice = BigDecimal.ZERO;
                BigDecimal finalCost = perCallPrice.multiply(rateMultiplier).setScale(6, RoundingMode.HALF_UP);
                log.debug("模型[{}]渠道[{}]按次收费，单价: {}, 费率系数: {}, 最终费用: {}", modelName, channelId, perCallPrice, rateMultiplier, finalCost);
                return finalCost;
            }

            ModelCategoryEnum modelCategory = resolveModelCategory(pricing, context);
            PricingStrategy strategy = pricingStrategyFactory.getStrategy(modelCategory);
            BigDecimal cost = strategy.calculateCost(pricingConfig, context);

            // 应用费率系数
            cost = cost.multiply(rateMultiplier).setScale(6, RoundingMode.HALF_UP);

            log.debug("模型[{}]渠道[{}]阶梯计费计算完成，费用: {}, 费率系数: {}, 模型分类: {}", modelName, channelId, cost, rateMultiplier, modelCategory);
            return cost;

        } catch (Exception e) {
            log.error("计算模型[{}]渠道[{}]阶梯计费费用异常", modelName, channelId, e);
            return null;
        }
    }

    @Override
    public BigDecimal calculatePreEstimateCost(String modelName, PricingContext context) {
        return calculatePreEstimateCost(modelName, null, context);
    }

    @Override
    public BigDecimal calculatePreEstimateCost(String modelName, Long channelId, PricingContext context) {
        if (context != null) {
            context.setPreEstimate(true);
        }
        return calculateCost(modelName, channelId, context);
    }

    @Override
    public BigDecimal calculateActualCost(String modelName, PricingContext context) {
        return calculateActualCost(modelName, null, context);
    }

    @Override
    public BigDecimal calculateActualCost(String modelName, Long channelId, PricingContext context) {
        if (context != null) {
            context.setPreEstimate(false);
        }
        return calculateCost(modelName, channelId, context);
    }

    private ModelCategoryEnum resolveModelCategory(TieredPricing pricing, PricingContext context) {
        String categoryCode = pricing.getModelCategory();
        ModelCategoryEnum configCategory = ModelCategoryEnum.getByCode(categoryCode);

        if (configCategory != null && !"vision".equals(categoryCode)) {
            return configCategory;
        }

        ModelCategoryEnum contextCategory = context.getModelCategory();
        if (contextCategory != null) {
            return contextCategory;
        }

        log.warn("上下文中模型分类为空，默认使用 TEXT 分类");
        return ModelCategoryEnum.TEXT;
    }

}
