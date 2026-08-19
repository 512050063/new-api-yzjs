package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newapi.yzjs.entity.TieredPricing;
import com.newapi.yzjs.entity.TieredPricingDuration;
import com.newapi.yzjs.entity.TieredPricingRateRule;
import com.newapi.yzjs.entity.TieredPricingResolution;
import com.newapi.yzjs.entity.TieredPricingTier;
import com.newapi.yzjs.entity.dto.TieredPricingFullDto;
import com.newapi.yzjs.mapper.TieredPricingDurationMapper;
import com.newapi.yzjs.mapper.TieredPricingMapper;
import com.newapi.yzjs.mapper.TieredPricingRateRuleMapper;
import com.newapi.yzjs.mapper.TieredPricingResolutionMapper;
import com.newapi.yzjs.mapper.TieredPricingTierMapper;
import com.newapi.yzjs.service.ITieredPricingQueryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TieredPricingQueryServiceImpl implements ITieredPricingQueryService {

    @Autowired
    private TieredPricingMapper tieredPricingMapper;

    @Autowired
    private TieredPricingTierMapper tieredPricingTierMapper;

    @Autowired
    private TieredPricingResolutionMapper tieredPricingResolutionMapper;

    @Autowired
    private TieredPricingDurationMapper tieredPricingDurationMapper;

    @Autowired
    private TieredPricingRateRuleMapper tieredPricingRateRuleMapper;

    @Override
    public TieredPricingFullDto getFullPricingByModelName(String modelName) {
        return getFullPricingByModelNameAndChannel(modelName, null);
    }

    @Override
    public TieredPricingFullDto getFullPricingByModelNameAndChannel(String modelName, Long channelId) {
        if (!StringUtils.hasText(modelName)) {
            log.warn("模型名称为空，无法查询定价配置");
            return null;
        }

        TieredPricing pricing = null;

        // 如果有channelId，优先查询渠道专属定价(pricing_scope=1)
        if (channelId != null) {
            LambdaQueryWrapper<TieredPricing> channelWrapper = new LambdaQueryWrapper<>();
            channelWrapper.eq(TieredPricing::getModelId, modelName)
                    .eq(TieredPricing::getPricingScope, 1)
                    .eq(TieredPricing::getChannelId, channelId)
                    .eq(TieredPricing::getPricingStatus, 1);
            pricing = tieredPricingMapper.selectOne(channelWrapper);
            if (pricing != null) {
                log.debug("使用渠道[{}]专属定价，模型[{}]", channelId, modelName);
            }
        }

        // 没找到渠道专属定价，查询全局定价(pricing_scope=0)
        if (pricing == null) {
            LambdaQueryWrapper<TieredPricing> globalWrapper = new LambdaQueryWrapper<>();
            globalWrapper.eq(TieredPricing::getModelId, modelName)
                    .eq(TieredPricing::getPricingScope, 0)
                    .eq(TieredPricing::getPricingStatus, 1);
            pricing = tieredPricingMapper.selectOne(globalWrapper);
        }

        if (pricing == null) {
            log.info("未找到模型[{}]渠道[{}]的启用定价配置", modelName, channelId);
            return null;
        }

        return buildFullPricingDto(pricing);
    }

    private TieredPricingFullDto buildFullPricingDto(TieredPricing pricing) {
        Long pricingId = pricing.getId();
        TieredPricingFullDto fullDto = new TieredPricingFullDto();
        fullDto.setPricing(pricing);

        LambdaQueryWrapper<TieredPricingTier> tierQueryWrapper = new LambdaQueryWrapper<>();
        tierQueryWrapper.eq(TieredPricingTier::getPricingId, pricingId);
        tierQueryWrapper.orderByAsc(TieredPricingTier::getSortOrder);
        List<TieredPricingTier> allTiers = tieredPricingTierMapper.selectList(tierQueryWrapper);

        List<TieredPricingTier> inputTiers = allTiers.stream()
                .filter(tier -> tier.getTierType().contains("input"))
                .collect(Collectors.toList());
        List<TieredPricingTier> outputTiers = allTiers.stream()
                .filter(tier -> tier.getTierType().contains("output"))
                .collect(Collectors.toList());
        List<TieredPricingTier> imageInputTiers = allTiers.stream()
                .filter(tier -> "image_input".equals(tier.getTierType()))
                .collect(Collectors.toList());

        fullDto.setInputTiers(inputTiers);
        fullDto.setOutputTiers(outputTiers);
        fullDto.setImageInputTiers(imageInputTiers);

        LambdaQueryWrapper<TieredPricingResolution> resolutionQueryWrapper = new LambdaQueryWrapper<>();
        resolutionQueryWrapper.eq(TieredPricingResolution::getPricingId, pricingId);
        List<TieredPricingResolution> allResolutions = tieredPricingResolutionMapper.selectList(resolutionQueryWrapper);

        List<TieredPricingResolution> imageResolutions = allResolutions.stream()
                .filter(res -> res.getResolutionType() != null && res.getResolutionType().startsWith("image_"))
                .collect(Collectors.toList());
        List<TieredPricingResolution> videoResolutions = allResolutions.stream()
                .filter(res -> res.getResolutionType() != null && res.getResolutionType().startsWith("video_"))
                .collect(Collectors.toList());

        fullDto.setImageResolutions(imageResolutions);
        fullDto.setVideoResolutions(videoResolutions);

        LambdaQueryWrapper<TieredPricingDuration> durationQueryWrapper = new LambdaQueryWrapper<>();
        durationQueryWrapper.eq(TieredPricingDuration::getPricingId, pricingId);
        durationQueryWrapper.orderByAsc(TieredPricingDuration::getSortOrder);
        List<TieredPricingDuration> allDurations = tieredPricingDurationMapper.selectList(durationQueryWrapper);

        List<TieredPricingDuration> videoDurations = allDurations.stream()
                .filter(dur -> dur.getDurationType() != null && dur.getDurationType().startsWith("video_"))
                .collect(Collectors.toList());

        fullDto.setVideoDurations(videoDurations);

        LambdaQueryWrapper<TieredPricingRateRule> rateRuleQueryWrapper = new LambdaQueryWrapper<>();
        rateRuleQueryWrapper.eq(TieredPricingRateRule::getPricingId, pricingId);
        rateRuleQueryWrapper.orderByDesc(TieredPricingRateRule::getPriority);
        rateRuleQueryWrapper.orderByAsc(TieredPricingRateRule::getSortOrder);
        List<TieredPricingRateRule> rateRules = tieredPricingRateRuleMapper.selectList(rateRuleQueryWrapper);
        fullDto.setRateRules(rateRules);
        return fullDto;
    }

    @Override
    public boolean hasTieredPricing(String modelName) {
        if (!StringUtils.hasText(modelName)) {
            log.warn("模型名称为空，无法判断是否存在定价配置");
            return false;
        }

        LambdaQueryWrapper<TieredPricing> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TieredPricing::getModelName, modelName);
        queryWrapper.eq(TieredPricing::getPricingStatus, 1);
        Long count = tieredPricingMapper.selectCount(queryWrapper);

        boolean exists = count != null && count > 0;
        log.debug("模型[{}]是否存在启用的定价配置: {}", modelName, exists);
        return exists;
    }

}
