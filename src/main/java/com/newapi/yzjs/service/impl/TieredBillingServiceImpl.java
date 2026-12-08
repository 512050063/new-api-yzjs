package com.newapi.yzjs.service.impl;

import com.newapi.yzjs.billing.BillingExpressionEngine;
import com.newapi.yzjs.entity.Pricing;
import com.newapi.yzjs.entity.TieredPricing;
import com.newapi.yzjs.entity.TieredPricingRateRule;
import com.newapi.yzjs.mapper.PricingMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newapi.yzjs.entity.dto.BillingBreakdown;
import com.newapi.yzjs.entity.dto.BillingDetailItem;
import com.newapi.yzjs.entity.dto.PricingContext;
import com.newapi.yzjs.entity.dto.RateRuleMultiplierDetail;
import com.newapi.yzjs.entity.dto.StrategyCostDetail;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class TieredBillingServiceImpl implements ITieredBillingService {

    @Autowired
    private ITieredPricingQueryService tieredPricingQueryService;

    @Autowired
    private PricingStrategyFactory pricingStrategyFactory;

    @Autowired
    private PricingMapper pricingMapper;

    @Autowired
    private BillingExpressionEngine expressionEngine;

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

            // F4 表达式定价：若 pricing 表配置了 billing_expr，优先使用表达式计费
            Pricing pricingRow = pricingMapper.selectOne(new LambdaQueryWrapper<Pricing>()
                    .eq(Pricing::getModelName, modelName).eq(Pricing::getDeleted, 0).last("LIMIT 1"));
            if (pricingRow != null && expressionEngine.isEnabled(pricingRow.getBillingExpr())) {
                BigDecimal exprCost = expressionEngine.evaluate(pricingRow.getBillingExpr(), context);
                log.debug("模型[{}]使用计费表达式，费用: {}", modelName, exprCost);
                return exprCost;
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

    @Override
    public BillingBreakdown calculateActualCostDetail(String modelName, Long channelId, PricingContext context) {
        try {
            // 校验与配置加载复用 calculateCost 逻辑
            if (!StringUtils.hasText(modelName) || context == null) {
                log.warn("计算计费明细参数不合法，modelName: {}, channelId: {}, context: {}", modelName, channelId, context);
                return null;
            }

            // 实际结算语义，与 calculateActualCost 一致
            context.setPreEstimate(false);

            TieredPricingFullDto pricingConfig = tieredPricingQueryService.getFullPricingByModelNameAndChannel(modelName, channelId);
            if (pricingConfig == null || pricingConfig.getPricing() == null) {
                log.info("模型[{}]渠道[{}]未配置阶梯定价，返回null由调用方降级", modelName, channelId);
                return null;
            }

            TieredPricing pricing = pricingConfig.getPricing();
            PricingModeEnum pricingMode = PricingModeEnum.getByCode(pricing.getPricingMode());

            // 计算费率系数明细（对所有计费模式生效），multiplier 不为 null，null 时按 1.0
            List<TieredPricingRateRule> rateRules = pricingConfig.getRateRules();
            Date settleTime = context.getRequestTime();
            RateRuleMultiplierDetail rateDetail = RateRuleCalculator.calcMultiplierDetail(rateRules, settleTime);
            BigDecimal multiplier = rateDetail.getMultiplier() != null ? rateDetail.getMultiplier() : BigDecimal.ONE;
            List<RateRuleMultiplierDetail.AppliedRateRule> appliedRules = rateDetail.getAppliedRules() != null
                    ? rateDetail.getAppliedRules()
                    : Collections.emptyList();

            if (pricingMode == PricingModeEnum.PER_CALL) {
                BigDecimal perCallPrice = pricing.getPerCallPrice();
                if (perCallPrice == null) perCallPrice = BigDecimal.ZERO;
                BigDecimal amount = perCallPrice.multiply(multiplier).setScale(6, RoundingMode.HALF_UP);
                BillingDetailItem item = BillingDetailItem.builder()
                        .feeType("按次计费")
                        .sourceId("pricing-" + pricing.getId())
                        .usage(null)
                        .unitPrice(perCallPrice)
                        .coefficient(multiplier)
                        .amount(amount)
                        .build();
                return BillingBreakdown.builder()
                        .totalCost(amount)
                        .items(Collections.singletonList(item))
                        .build();
            }

            ModelCategoryEnum modelCategory = resolveModelCategory(pricing, context);
            PricingStrategy strategy = pricingStrategyFactory.getStrategy(modelCategory);
            StrategyCostDetail detail = strategy.calculateCostDetail(pricingConfig, context);

            // baseItems 防御拷贝到新 ArrayList（null → emptyList）
            List<BillingDetailItem> baseItems = detail.getItems() != null
                    ? new ArrayList<>(detail.getItems())
                    : new ArrayList<>();

            // totalCost = 策略层总计 × 费率系数，与 calculateCost 中对同一输入的计算结果一致
            BigDecimal detailTotal = detail.getTotalCost() != null ? detail.getTotalCost() : BigDecimal.ZERO;
            BigDecimal totalCost = detailTotal.multiply(multiplier).setScale(6, RoundingMode.HALF_UP);

            // base = baseItems 各行 amount 之和（amount 为 null 视为 0）
            BigDecimal base = BigDecimal.ZERO;
            for (BillingDetailItem baseItem : baseItems) {
                if (baseItem != null && baseItem.getAmount() != null) {
                    base = base.add(baseItem.getAmount());
                }
            }

            // 费率增量行：仅命中的规则（m != 1.0）才产生行，amount 先暂存占位，最终金额在舍入吸收步骤重算
            BigDecimal running = base;
            List<BillingDetailItem> rateItems = new ArrayList<>();
            for (RateRuleMultiplierDetail.AppliedRateRule rule : appliedRules) {
                BigDecimal m = rule.getRateMultiplier() != null ? rule.getRateMultiplier() : BigDecimal.ONE;
                if (m.compareTo(BigDecimal.ONE) == 0) {
                    continue;
                }
                // 累计基准语义：上一费率行处理完后 running=running*m，供下一条规则 placeHolder 参考
                BigDecimal placeHolderDelta = base.multiply(m.subtract(BigDecimal.ONE));
                rateItems.add(BillingDetailItem.builder()
                        .feeType("时段费率调整-" + rule.getRuleName())
                        .sourceId("rate-" + rule.getId())
                        .usage(null)
                        .unitPrice(null)
                        .coefficient(m)
                        .amount(placeHolderDelta)
                        .build());
                running = running.multiply(m);
            }

            // 舍入吸收：保证 sum(items) == totalCost
            List<BillingDetailItem> items = baseItems;
            if (!rateItems.isEmpty()) {
                // 取最后一个费率行为吸收行：finalRateAmount = totalCost - sum(baseItems) - (各费率行初值之和 - 该吸收行初值)
                BigDecimal sumRatePlaceholders = BigDecimal.ZERO;
                for (BillingDetailItem rateItem : rateItems) {
                    sumRatePlaceholders = sumRatePlaceholders.add(rateItem.getAmount());
                }
                BigDecimal lastRatePlaceholder = rateItems.get(rateItems.size() - 1).getAmount();
                BigDecimal finalRateAmount = totalCost.subtract(base)
                        .subtract(sumRatePlaceholders.subtract(lastRatePlaceholder));
                rateItems.get(rateItems.size() - 1).setAmount(finalRateAmount);
                items = new ArrayList<>(baseItems);
                items.addAll(rateItems);
            } else if (!baseItems.isEmpty()) {
                // 无费率行：最后一条 baseItem 的 amount 累加差额 = totalCost - base
                BigDecimal delta = totalCost.subtract(base);
                BillingDetailItem lastBaseItem = baseItems.get(baseItems.size() - 1);
                if (lastBaseItem.getAmount() == null) {
                    lastBaseItem.setAmount(delta);
                } else {
                    lastBaseItem.setAmount(lastBaseItem.getAmount().add(delta));
                }
            }
            // items 全空则不调整（totalCost 应约为 0）

            return BillingBreakdown.builder()
                    .totalCost(totalCost)
                    .items(items)
                    .build();

        } catch (Exception e) {
            log.error("计算模型[{}]渠道[{}]阶梯计费明细异常", modelName, channelId, e);
            return null;
        }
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
