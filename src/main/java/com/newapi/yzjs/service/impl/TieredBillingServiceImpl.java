
package com.newapi.yzjs.service.impl;

import com.newapi.yzjs.entity.TieredPricing;
import com.newapi.yzjs.entity.dto.PricingContext;
import com.newapi.yzjs.entity.dto.TieredPricingFullDto;
import com.newapi.yzjs.enums.ModelCategoryEnum;
import com.newapi.yzjs.enums.PricingModeEnum;
import com.newapi.yzjs.service.ITieredBillingService;
import com.newapi.yzjs.service.ITieredPricingQueryService;
import com.newapi.yzjs.strategy.PricingStrategy;
import com.newapi.yzjs.strategy.PricingStrategyFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

@Slf4j
@Service
public class TieredBillingServiceImpl implements ITieredBillingService {

    @Autowired
    private ITieredPricingQueryService tieredPricingQueryService;

    @Autowired
    private PricingStrategyFactory pricingStrategyFactory;

    /**
     * 判断指定模型是否启用了阶梯定价
     * <p>
     * 直接调用 tieredPricingQueryService.hasTieredPricing 方法查询。
     * </p>
     *
     * @param modelName 模型名称
     * @return true-已启用阶梯定价，false-未启用
     */
    @Override
    public boolean isTieredPricingEnabled(String modelName) {
        return tieredPricingQueryService.hasTieredPricing(modelName);
    }

    /**
     * 计算阶梯计费总费用
     * <p>
     * 根据模型名称和计费上下文计算阶梯计费的总费用。
     * 支持按次收费、阶梯定价两种模式，其他模式返回 null 由调用方降级。
     * 未配置阶梯定价时返回 null，异常时记录日志并返回 null。
     * </p>
     *
     * @param modelName 模型名称
     * @param context   计费上下文，封装计费所需的所有参数
     * @return 总费用（元，BigDecimal），未配置或异常返回 null
     */
    @Override
    public BigDecimal calculateCost(String modelName, PricingContext context) {
        try {
            if (!StringUtils.hasText(modelName) || context == null) {
                log.warn("计算费用参数不合法，modelName: {}, context: {}", modelName, context);
                return null;
            }

            TieredPricingFullDto pricingConfig = tieredPricingQueryService.getFullPricingByModelName(modelName);
            if (pricingConfig == null || pricingConfig.getPricing() == null) {
                log.info("模型[{}]未配置阶梯定价，返回null由调用方降级", modelName);
                return null;
            }

            TieredPricing pricing = pricingConfig.getPricing();
            PricingModeEnum pricingMode = PricingModeEnum.getByCode(pricing.getPricingMode());

            if (pricingMode == PricingModeEnum.PER_CALL) {
                BigDecimal perCallPrice = pricing.getPerCallPrice();
                log.debug("模型[{}]按次收费，单价: {}", modelName, perCallPrice);
                return perCallPrice != null ? perCallPrice : BigDecimal.ZERO;
            }

//            if (pricingMode != PricingModeEnum.TIERED) {
//                log.info("模型[{}]定价模式为{}，非阶梯定价，返回null由调用方降级", modelName, pricingMode);
//                return null;
//            }

            ModelCategoryEnum modelCategory = resolveModelCategory(pricing, context);
            PricingStrategy strategy = pricingStrategyFactory.getStrategy(modelCategory);
            BigDecimal cost = strategy.calculateCost(pricingConfig, context);

            log.debug("模型[{}]阶梯计费计算完成，费用: {}, 模型分类: {}", modelName, cost, modelCategory);
            return cost;

        } catch (Exception e) {
            log.error("计算模型[{}]阶梯计费费用异常", modelName, e);
            return null;
        }
    }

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
    @Override
    public BigDecimal calculatePreEstimateCost(String modelName, PricingContext context) {
        if (context != null) {
            context.setPreEstimate(true);
        }
        return calculateCost(modelName, context);
    }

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
    @Override
    public BigDecimal calculateActualCost(String modelName, PricingContext context) {
        if (context != null) {
            context.setPreEstimate(false);
        }
        return calculateCost(modelName, context);
    }

    /**
     * 解析模型分类
     * <p>
     * 优先从定价配置中获取模型分类，如果是 vision 分类，
     * 则进一步根据 context 中的 modelCategory 判断是图片还是视频。
     * 如果 context 的 modelCategory 为 null，则默认使用 TEXT。
     * </p>
     *
     * @param pricing 定价配置
     * @param context 计费上下文
     * @return 模型分类枚举
     */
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
