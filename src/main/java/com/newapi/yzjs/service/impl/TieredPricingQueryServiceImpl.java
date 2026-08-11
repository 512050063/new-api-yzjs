
package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newapi.yzjs.entity.TieredPricing;
import com.newapi.yzjs.entity.TieredPricingDuration;
import com.newapi.yzjs.entity.TieredPricingResolution;
import com.newapi.yzjs.entity.TieredPricingTier;
import com.newapi.yzjs.entity.dto.TieredPricingFullDto;
import com.newapi.yzjs.mapper.TieredPricingDurationMapper;
import com.newapi.yzjs.mapper.TieredPricingMapper;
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

    /**
     * 根据模型名称获取完整的阶梯定价配置
     *
     * @param modelName 模型名称
     * @return 完整定价配置DTO，包含主表和所有子表数据，未找到返回null
     */
    @Override
    public TieredPricingFullDto getFullPricingByModelName(String modelName) {
        if (!StringUtils.hasText(modelName)) {
            log.warn("模型名称为空，无法查询定价配置");
            return null;
        }

        LambdaQueryWrapper<TieredPricing> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TieredPricing::getModelId, modelName);
        queryWrapper.eq(TieredPricing::getPricingScope,0);
        queryWrapper.eq(TieredPricing::getPricingStatus, 1);
        TieredPricing pricing = tieredPricingMapper.selectOne(queryWrapper);

        if (pricing == null) {
            log.info("未找到模型[{}]的启用定价配置", modelName);
            return null;
        }

        Long pricingId = pricing.getId();
        TieredPricingFullDto fullDto = new TieredPricingFullDto();
        fullDto.setPricing(pricing);

        LambdaQueryWrapper<TieredPricingTier> tierQueryWrapper = new LambdaQueryWrapper<>();
        tierQueryWrapper.eq(TieredPricingTier::getPricingId, pricingId);
        tierQueryWrapper.orderByAsc(TieredPricingTier::getSortOrder);
        List<TieredPricingTier> allTiers = tieredPricingTierMapper.selectList(tierQueryWrapper);

        List<TieredPricingTier> inputTiers = allTiers.stream()
                .filter(tier ->  tier.getTierType().contains("input"))
                .collect(Collectors.toList());
        List<TieredPricingTier> outputTiers = allTiers.stream()
                .filter(tier ->  tier.getTierType().contains("output") )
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

        log.debug("获取模型[{}]的完整定价配置成功", modelName);
        return fullDto;
    }

    /**
     * 判断指定模型是否存在启用的阶梯定价配置
     *
     * @param modelName 模型名称
     * @return true-存在启用的配置，false-不存在
     */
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
