package com.newapi.yzjs.strategy;

import com.newapi.yzjs.entity.dto.PricingContext;
import com.newapi.yzjs.entity.dto.TieredPricingFullDto;
import com.newapi.yzjs.enums.BillingModeEnum;
import com.newapi.yzjs.util.TieredPricingCalculator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Slf4j
@Service("voicePricingStrategy")
public class VoicePricingStrategy implements PricingStrategy {

    @Override
    public BigDecimal calculateCost(TieredPricingFullDto pricingConfig, PricingContext context) {
        try {
            if (pricingConfig == null || pricingConfig.getPricing() == null) {
                log.warn("语音模型计费参数异常：定价配置为空");
                return BigDecimal.ZERO;
            }

            String billingModeStr = pricingConfig.getPricing().getBillingMode();
            BillingModeEnum billingMode = BillingModeEnum.getByCode(billingModeStr);
            boolean isProgressive = billingMode == BillingModeEnum.PROGRESSIVE;

            long inputTokens = 0L;
            int outputSeconds = 0;

            if (context != null) {
                if (context.getInputTokens() != null) {
                    inputTokens = context.getInputTokens();
                }

                if (context.isPreEstimate()) {
                    if (context.getMaxOutputSeconds() != null) {
                        outputSeconds = context.getMaxOutputSeconds().intValue();
                    }
                } else {
                    if (context.getOutputSeconds() != null) {
                        outputSeconds = context.getOutputSeconds().intValue();
                    }
                }
            }

            return TieredPricingCalculator.calcVoiceModelCost(
                    inputTokens,
                    outputSeconds,
                    pricingConfig.getInputTiers(),
                    pricingConfig.getOutputTiers(),
                    isProgressive
            );
        } catch (Exception e) {
            log.error("语音模型计费计算异常", e);
            return BigDecimal.ZERO;
        }
    }
}
