package com.newapi.yzjs.strategy;

import com.newapi.yzjs.entity.dto.BillingDetailItem;
import com.newapi.yzjs.entity.dto.PricingContext;
import com.newapi.yzjs.entity.dto.StrategyCostDetail;
import com.newapi.yzjs.entity.dto.TieredPricingFullDto;
import com.newapi.yzjs.enums.BillingModeEnum;
import com.newapi.yzjs.util.TieredPricingCalculator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service("embeddingPricingStrategy")
public class EmbeddingPricingStrategy implements PricingStrategy {

    private static final int SCALE = 6;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    @Override
    public BigDecimal calculateCost(TieredPricingFullDto pricingConfig, PricingContext context) {
        try {
            if (pricingConfig == null || pricingConfig.getPricing() == null) {
                log.warn("向量模型计费参数异常：定价配置为空");
                return BigDecimal.ZERO;
            }

            String billingModeStr = pricingConfig.getPricing().getBillingMode();
            BillingModeEnum billingMode = BillingModeEnum.getByCode(billingModeStr);
            boolean isProgressive = billingMode == BillingModeEnum.PROGRESSIVE;

            long inputTokens = 0L;
            if (context != null && context.getInputTokens() != null) {
                inputTokens = context.getInputTokens();
            }

            BigDecimal cost = TieredPricingCalculator.calcEmbeddingModelCost(
                    inputTokens,
                    pricingConfig.getInputTiers(),
                    isProgressive
            );

            return cost.setScale(SCALE, ROUNDING_MODE);
        } catch (Exception e) {
            log.error("向量模型计费计算异常", e);
            return BigDecimal.ZERO;
        }
    }

    @Override
    public StrategyCostDetail calculateCostDetail(TieredPricingFullDto pricingConfig, PricingContext context) {
        try {
            if (pricingConfig == null || pricingConfig.getPricing() == null) {
                log.warn("向量模型计费参数异常：定价配置为空");
                return StrategyCostDetail.builder()
                        .totalCost(BigDecimal.ZERO)
                        .items(Collections.emptyList())
                        .build();
            }

            // 参数解析与 calculateCost 保持完全一致
            String billingModeStr = pricingConfig.getPricing().getBillingMode();
            BillingModeEnum billingMode = BillingModeEnum.getByCode(billingModeStr);
            boolean isProgressive = billingMode == BillingModeEnum.PROGRESSIVE;

            long inputTokens = 0L;
            if (context != null && context.getInputTokens() != null) {
                inputTokens = context.getInputTokens();
            }

            List<BillingDetailItem> items = TieredPricingCalculator.buildEmbeddingModelCostItems(
                    inputTokens,
                    pricingConfig.getInputTiers(),
                    isProgressive
            );

            return StrategyCostDetail.builder()
                    // totalCost 复用原 calculateCost 返回值（含 setScale(6, HALF_UP)），保证严格一致
                    .totalCost(calculateCost(pricingConfig, context))
                    .items(items)
                    .build();
        } catch (Exception e) {
            log.error("向量模型计分明细计算异常", e);
            return StrategyCostDetail.builder()
                    .totalCost(BigDecimal.ZERO)
                    .items(Collections.emptyList())
                    .build();
        }
    }
}
