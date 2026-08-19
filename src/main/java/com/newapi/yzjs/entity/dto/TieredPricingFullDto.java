
package com.newapi.yzjs.entity.dto;

import com.newapi.yzjs.entity.TieredPricing;
import com.newapi.yzjs.entity.TieredPricingDuration;
import com.newapi.yzjs.entity.TieredPricingRateRule;
import com.newapi.yzjs.entity.TieredPricingResolution;
import com.newapi.yzjs.entity.TieredPricingTier;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class TieredPricingFullDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private TieredPricing pricing;

    private List<TieredPricingTier> inputTiers;

    private List<TieredPricingTier> outputTiers;

    private List<TieredPricingTier> imageInputTiers;

    private List<TieredPricingResolution> imageResolutions;

    private List<TieredPricingResolution> videoResolutions;

    private List<TieredPricingDuration> videoDurations;

    private List<TieredPricingRateRule> rateRules;

}
