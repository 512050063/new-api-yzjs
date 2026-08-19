package com.newapi.yzjs.strategy;

import com.newapi.yzjs.entity.dto.PricingContext;
import com.newapi.yzjs.entity.dto.TieredPricingFullDto;
import com.newapi.yzjs.enums.BillingModeEnum;
import com.newapi.yzjs.util.TieredPricingCalculator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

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
}
