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
import java.util.Collections;
import java.util.List;

@Slf4j
@Service("textPricingStrategy")
public class TextPricingStrategy implements PricingStrategy {

    @Override
    public BigDecimal calculateCost(TieredPricingFullDto pricingConfig, PricingContext context) {
        try {
            if (pricingConfig == null || pricingConfig.getPricing() == null) {
                log.warn("文本模型计费参数异常：定价配置为空");
                return BigDecimal.ZERO;
            }

            String billingModeStr = pricingConfig.getPricing().getBillingMode();
            BillingModeEnum billingMode = BillingModeEnum.getByCode(billingModeStr);
            boolean isProgressive = billingMode == BillingModeEnum.PROGRESSIVE;

            long inputTokens = 0L;
            long outputTokens = 0L;
            long cacheWriteTokens = 0L;
            long cacheReadTokens = 0L;

            if (context != null) {
                if (context.getInputTokens() != null) {
                    inputTokens = context.getInputTokens();
                }

                if (context.isPreEstimate()) {
                    if (context.getMaxOutputTokens() != null) {
                        outputTokens = context.getMaxOutputTokens();
                    }
                } else {
                    if (context.getOutputTokens() != null) {
                        outputTokens = context.getOutputTokens();
                    }
                }

                if (context.getCacheWriteTokens() != null) {
                    cacheWriteTokens = context.getCacheWriteTokens();
                }
                if (context.getCacheReadTokens() != null) {
                    cacheReadTokens = context.getCacheReadTokens();
                }
            }

            return TieredPricingCalculator.calcTextModelCost(
                    inputTokens,
                    outputTokens,
                    pricingConfig.getInputTiers(),
                    pricingConfig.getOutputTiers(),
                    isProgressive,
                    cacheWriteTokens,
                    cacheReadTokens
            );
        } catch (Exception e) {
            log.error("文本模型计费计算异常", e);
            return BigDecimal.ZERO;
        }
    }

    @Override
    public StrategyCostDetail calculateCostDetail(TieredPricingFullDto pricingConfig, PricingContext context) {
        try {
            if (pricingConfig == null || pricingConfig.getPricing() == null) {
                log.warn("文本模型计费参数异常：定价配置为空");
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
            long outputTokens = 0L;
            long cacheWriteTokens = 0L;
            long cacheReadTokens = 0L;

            if (context != null) {
                if (context.getInputTokens() != null) {
                    inputTokens = context.getInputTokens();
                }

                if (context.isPreEstimate()) {
                    if (context.getMaxOutputTokens() != null) {
                        outputTokens = context.getMaxOutputTokens();
                    }
                } else {
                    if (context.getOutputTokens() != null) {
                        outputTokens = context.getOutputTokens();
                    }
                }

                if (context.getCacheWriteTokens() != null) {
                    cacheWriteTokens = context.getCacheWriteTokens();
                }
                if (context.getCacheReadTokens() != null) {
                    cacheReadTokens = context.getCacheReadTokens();
                }
            }

            List<BillingDetailItem> items = TieredPricingCalculator.buildTextModelCostItems(
                    inputTokens,
                    outputTokens,
                    pricingConfig.getInputTiers(),
                    pricingConfig.getOutputTiers(),
                    isProgressive,
                    cacheWriteTokens,
                    cacheReadTokens
            );

            return StrategyCostDetail.builder()
                    // totalCost 复用原 calculateCost 返回值，保证严格一致
                    .totalCost(calculateCost(pricingConfig, context))
                    .items(items)
                    .build();
        } catch (Exception e) {
            log.error("文本模型计分明细计算异常", e);
            return StrategyCostDetail.builder()
                    .totalCost(BigDecimal.ZERO)
                    .items(Collections.emptyList())
                    .build();
        }
    }
}
