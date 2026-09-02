
package com.newapi.yzjs.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.entity.Channel;
import com.newapi.yzjs.entity.TieredPricing;
import com.newapi.yzjs.entity.TieredPricingDuration;
import com.newapi.yzjs.entity.TieredPricingHistory;
import com.newapi.yzjs.entity.TieredPricingRateRule;
import com.newapi.yzjs.entity.TieredPricingResolution;
import com.newapi.yzjs.entity.TieredPricingTier;
import com.newapi.yzjs.entity.dto.TieredPricingDto;
import com.newapi.yzjs.entity.dto.TieredPricingDurationDto;
import com.newapi.yzjs.entity.dto.TieredPricingRateRuleDto;
import com.newapi.yzjs.entity.dto.TieredPricingResolutionDto;
import com.newapi.yzjs.entity.dto.TieredPricingTierDto;
import com.newapi.yzjs.entity.qo.TieredPricingCompareQo;
import com.newapi.yzjs.entity.qo.TieredPricingQo;
import com.newapi.yzjs.entity.vo.TieredPricingCompareDetailVo;
import com.newapi.yzjs.entity.vo.TieredPricingCompareRowVo;
import com.newapi.yzjs.entity.vo.TieredPricingCompareSummaryVo;
import com.newapi.yzjs.entity.vo.TieredPricingDurationVo;
import com.newapi.yzjs.entity.vo.TieredPricingHistoryVo;
import com.newapi.yzjs.entity.vo.TieredPricingRateRuleVo;
import com.newapi.yzjs.entity.vo.TieredPricingResolutionVo;
import com.newapi.yzjs.entity.vo.TieredPricingTierVo;
import com.newapi.yzjs.entity.vo.TieredPricingVo;
import com.newapi.yzjs.entity.vo.ModelSquareCompareVo;
import com.newapi.yzjs.mapper.TieredPricingDurationMapper;
import com.newapi.yzjs.mapper.TieredPricingHistoryMapper;
import com.newapi.yzjs.mapper.TieredPricingMapper;
import com.newapi.yzjs.mapper.TieredPricingRateRuleMapper;
import com.newapi.yzjs.mapper.TieredPricingResolutionMapper;
import com.newapi.yzjs.mapper.TieredPricingTierMapper;
import com.newapi.yzjs.service.IChannelService;
import com.newapi.yzjs.service.ITieredPricingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TieredPricingServiceImpl extends ServiceImpl<TieredPricingMapper, TieredPricing> implements ITieredPricingService {

    @Autowired
    private TieredPricingTierMapper tieredPricingTierMapper;

    @Autowired
    private TieredPricingResolutionMapper tieredPricingResolutionMapper;

    @Autowired
    private TieredPricingDurationMapper tieredPricingDurationMapper;

    @Autowired
    private TieredPricingRateRuleMapper tieredPricingRateRuleMapper;

    @Autowired
    private TieredPricingHistoryMapper tieredPricingHistoryMapper;

    @Autowired
    private IChannelService channelService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TieredPricingVo createPricing(TieredPricingDto dto) {
        if (dto.getPricingScope() == null) dto.setPricingScope(0);

        validateTiers(dto.getTiers());

        if (!StringUtils.hasText(dto.getModelName())) {
            throw new BusinessException("模型名称不能为空");
        }

        LambdaQueryWrapper<TieredPricing> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(TieredPricing::getModelName, dto.getModelName());
        if (dto.getPricingScope() == 0) {
            checkWrapper.and(w -> w.eq(TieredPricing::getPricingScope, 0).or().isNull(TieredPricing::getPricingScope));
        } else if (dto.getPricingScope() == 1) {
            checkWrapper.eq(TieredPricing::getPricingScope, 1);
            checkWrapper.eq(TieredPricing::getChannelId, dto.getChannelId());
        } else if (dto.getPricingScope() == -1) {
            checkWrapper.eq(TieredPricing::getPricingScope, -1);
        }
        TieredPricing existingPricing = this.getOne(checkWrapper);
        if (existingPricing != null) {
            throw new BusinessException("该模型名称已存在定价配置");
        }

        TieredPricing pricing = new TieredPricing();
        org.springframework.beans.BeanUtils.copyProperties(dto, pricing);

        if (pricing.getPricingStatus() == null) {
            pricing.setPricingStatus(1);
        }

        this.save(pricing);

        Long pricingId = pricing.getId();

        if (dto.getTiers() != null && !dto.getTiers().isEmpty()) {
            List<TieredPricingTier> tierList = new ArrayList<>();
            for (TieredPricingTierDto tierDto : dto.getTiers()) {
                TieredPricingTier tier = new TieredPricingTier();
                org.springframework.beans.BeanUtils.copyProperties(tierDto, tier);
                tier.setPricingId(pricingId);
                if (tierDto.getIsClosed() != null) {
                    tier.setIsClosed(tierDto.getIsClosed() ? 1 : 0);
                }
                tierList.add(tier);
            }
            for (TieredPricingTier tier : tierList) {
                tieredPricingTierMapper.insert(tier);
            }
        }

        if (dto.getResolutions() != null && !dto.getResolutions().isEmpty()) {
            List<TieredPricingResolution> resolutionList = new ArrayList<>();
            for (TieredPricingResolutionDto resolutionDto : dto.getResolutions()) {
                TieredPricingResolution resolution = new TieredPricingResolution();
                org.springframework.beans.BeanUtils.copyProperties(resolutionDto, resolution);
                resolution.setPricingId(pricingId);
                resolutionList.add(resolution);
            }
            for (TieredPricingResolution resolution : resolutionList) {
                tieredPricingResolutionMapper.insert(resolution);
            }
        }

        if (dto.getDurations() != null && !dto.getDurations().isEmpty()) {
            List<TieredPricingDuration> durationList = new ArrayList<>();
            for (TieredPricingDurationDto durationDto : dto.getDurations()) {
                TieredPricingDuration duration = new TieredPricingDuration();
                org.springframework.beans.BeanUtils.copyProperties(durationDto, duration);
                duration.setPricingId(pricingId);
                if (durationDto.getMinSeconds() != null) {
                    duration.setMinSeconds(durationDto.getMinSeconds().intValue());
                }
                if (durationDto.getMaxSeconds() != null) {
                    duration.setMaxSeconds(durationDto.getMaxSeconds().intValue());
                }
                durationList.add(duration);
            }
            for (TieredPricingDuration duration : durationList) {
                tieredPricingDurationMapper.insert(duration);
            }
        }

        if (dto.getRateRules() != null && !dto.getRateRules().isEmpty()) {
            for (TieredPricingRateRuleDto ruleDto : dto.getRateRules()) {
                TieredPricingRateRule rule = new TieredPricingRateRule();
                org.springframework.beans.BeanUtils.copyProperties(ruleDto, rule);
                rule.setPricingId(pricingId);
                tieredPricingRateRuleMapper.insert(rule);
            }
        }

        return convertToDetailVo(pricing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TieredPricingVo updatePricing(TieredPricingDto dto) {
        validateTiers(dto.getTiers());

        if (dto.getId() == null) {
            throw new BusinessException("定价ID不能为空");
        }

        TieredPricing pricing = this.getById(dto.getId());
        if (pricing == null) {
            throw new BusinessException("定价不存在");
        }

        Integer dtoScope = dto.getPricingScope() != null ? dto.getPricingScope() : pricing.getPricingScope();
        Long dtoChannelId = dto.getChannelId() != null ? dto.getChannelId() : pricing.getChannelId();

        if (StringUtils.hasText(dto.getModelName()) && !dto.getModelName().equals(pricing.getModelName())) {
            LambdaQueryWrapper<TieredPricing> checkWrapper = new LambdaQueryWrapper<>();
            checkWrapper.eq(TieredPricing::getModelName, dto.getModelName());
            checkWrapper.ne(TieredPricing::getId, dto.getId());
            if (dtoScope == null || dtoScope == 0) {
                checkWrapper.and(w -> w.eq(TieredPricing::getPricingScope, 0).or().isNull(TieredPricing::getPricingScope));
            } else if (dtoScope == 1) {
                checkWrapper.eq(TieredPricing::getPricingScope, 1);
                checkWrapper.eq(TieredPricing::getChannelId, dtoChannelId);
            } else if (dtoScope == -1) {
                checkWrapper.eq(TieredPricing::getPricingScope, -1);
            }
            TieredPricing existingPricing = this.getOne(checkWrapper);
            if (existingPricing != null) {
                throw new BusinessException("该模型名称已被其他定价配置使用");
            }
        }

        TieredPricingVo oldDetailVo = convertToDetailVo(pricing);

        LambdaUpdateWrapper<TieredPricing> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(TieredPricing::getId, dto.getId());

        if (dto.getModelName() != null) {
            updateWrapper.set(TieredPricing::getModelName, dto.getModelName());
        }
        if (dto.getModelId() != null) {
            updateWrapper.set(TieredPricing::getModelId, dto.getModelId());
        }
        if (dto.getModelCategory() != null) {
            updateWrapper.set(TieredPricing::getModelCategory, dto.getModelCategory());
        }
        if (dto.getModelVersion() != null) {
            updateWrapper.set(TieredPricing::getModelVersion, dto.getModelVersion());
        }
        if (dto.getBusinessScenario() != null) {
            updateWrapper.set(TieredPricing::getBusinessScenario, dto.getBusinessScenario());
        }
        if (dto.getSupplierName() != null) {
            updateWrapper.set(TieredPricing::getSupplierName, dto.getSupplierName());
        }
        if (dto.getPricingStatus() != null) {
            updateWrapper.set(TieredPricing::getPricingStatus, dto.getPricingStatus());
        }
        if (dto.getPricingMode() != null) {
            updateWrapper.set(TieredPricing::getPricingMode, dto.getPricingMode());
        }
        if (dto.getPerCallPrice() != null) {
            updateWrapper.set(TieredPricing::getPerCallPrice, dto.getPerCallPrice());
        }
        if (dto.getEffectiveTime() != null) {
            updateWrapper.set(TieredPricing::getEffectiveTime, dto.getEffectiveTime());
        }
        if (dto.getExpireTime() != null) {
            updateWrapper.set(TieredPricing::getExpireTime, dto.getExpireTime());
        }
        if (dto.getRemark() != null) {
            updateWrapper.set(TieredPricing::getRemark, dto.getRemark());
        }
        if (dto.getModelIcon() != null) {
            updateWrapper.set(TieredPricing::getModelIcon, dto.getModelIcon());
        }
        if (dto.getContextLength() != null) {
            updateWrapper.set(TieredPricing::getContextLength, dto.getContextLength());
        }
        if (dto.getInputModalities() != null) {
            updateWrapper.set(TieredPricing::getInputModalities, dto.getInputModalities());
        }
        if (dto.getOutputModalities() != null) {
            updateWrapper.set(TieredPricing::getOutputModalities, dto.getOutputModalities());
        }
        if (dto.getCapabilities() != null) {
            updateWrapper.set(TieredPricing::getCapabilities, dto.getCapabilities());
        }
        if (dto.getBatchLimit() != null) {
            updateWrapper.set(TieredPricing::getBatchLimit, dto.getBatchLimit());
        }
        if (dto.getPricingScope() != null) {
            updateWrapper.set(TieredPricing::getPricingScope, dto.getPricingScope());
        }
        if (dto.getChannelId() != null) {
            updateWrapper.set(TieredPricing::getChannelId, dto.getChannelId());
        }
        if (dto.getForwardStrategy() != null) {
            updateWrapper.set(TieredPricing::getForwardStrategy, dto.getForwardStrategy());
        }

        updateWrapper.set(TieredPricing::getUpdatedAt, new Date());

        validateScope(pricing, dto.getPricingScope());
        this.update(updateWrapper);

        if (dto.getTiers() != null) {
            tieredPricingTierMapper.deleteByPricingId(dto.getId());

            for (TieredPricingTierDto tierDto : dto.getTiers()) {
                TieredPricingTier tier = new TieredPricingTier();
                org.springframework.beans.BeanUtils.copyProperties(tierDto, tier);
                tier.setPricingId(dto.getId());
                if (tierDto.getIsClosed() != null) {
                    tier.setIsClosed(tierDto.getIsClosed() ? 1 : 0);
                }
                tier.setId(null);
                tieredPricingTierMapper.insert(tier);
            }
        }

        if (dto.getResolutions() != null) {
            tieredPricingResolutionMapper.deleteByPricingId(dto.getId());

            for (TieredPricingResolutionDto resolutionDto : dto.getResolutions()) {
                TieredPricingResolution resolution = new TieredPricingResolution();
                org.springframework.beans.BeanUtils.copyProperties(resolutionDto, resolution);
                resolution.setPricingId(dto.getId());
                resolution.setId(null);
                tieredPricingResolutionMapper.insert(resolution);
            }
        }

        if (dto.getDurations() != null) {
            tieredPricingDurationMapper.deleteByPricingId(dto.getId());

            for (TieredPricingDurationDto durationDto : dto.getDurations()) {
                TieredPricingDuration duration = new TieredPricingDuration();
                org.springframework.beans.BeanUtils.copyProperties(durationDto, duration);
                duration.setPricingId(dto.getId());
                if (durationDto.getMinSeconds() != null) {
                    duration.setMinSeconds(durationDto.getMinSeconds().intValue());
                }
                if (durationDto.getMaxSeconds() != null) {
                    duration.setMaxSeconds(durationDto.getMaxSeconds().intValue());
                }
                duration.setId(null);
                tieredPricingDurationMapper.insert(duration);
            }
        }

        if (dto.getRateRules() != null) {
            tieredPricingRateRuleMapper.deleteByPricingId(dto.getId());

            for (TieredPricingRateRuleDto ruleDto : dto.getRateRules()) {
                TieredPricingRateRule rule = new TieredPricingRateRule();
                org.springframework.beans.BeanUtils.copyProperties(ruleDto, rule);
                rule.setPricingId(dto.getId());
                rule.setId(null);
                tieredPricingRateRuleMapper.insert(rule);
            }
        }

        TieredPricing updatedPricing = this.getById(dto.getId());
        TieredPricingVo newDetailVo = convertToDetailVo(updatedPricing);

        TieredPricingHistory history = new TieredPricingHistory();
        history.setPricingId(dto.getId());
        history.setVersion(updatedPricing.getModelVersion());
        history.setSnapshotData(JSON.toJSONString(oldDetailVo));
        history.setChangeSummary("更新定价配置");
        tieredPricingHistoryMapper.insert(history);

        return newDetailVo;
    }

    @Override
    public TieredPricingVo getPricingById(Long id) {
        return getPricingById(id, null);
    }

    @Override
    public TieredPricingVo getPricingById(Long id, Integer expectedScope) {
        TieredPricing pricing = this.getById(id);
        if (pricing == null) {
            throw new BusinessException("定价不存在");
        }
        validateScope(pricing, expectedScope);
        return convertToDetailVo(pricing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deletePricing(Long id) {
        return deletePricing(id, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deletePricing(Long id, Integer expectedScope) {
        TieredPricing pricing = this.getById(id);
        if (pricing == null) {
            throw new BusinessException("定价不存在");
        }
        validateScope(pricing, expectedScope);

        LambdaUpdateWrapper<TieredPricingTier> tierUpdateWrapper = new LambdaUpdateWrapper<>();
        tierUpdateWrapper.eq(TieredPricingTier::getPricingId, id);
        tierUpdateWrapper.set(TieredPricingTier::getDeleted, 1);
        tieredPricingTierMapper.update(null, tierUpdateWrapper);

        LambdaUpdateWrapper<TieredPricingResolution> resolutionUpdateWrapper = new LambdaUpdateWrapper<>();
        resolutionUpdateWrapper.eq(TieredPricingResolution::getPricingId, id);
        resolutionUpdateWrapper.set(TieredPricingResolution::getDeleted, 1);
        tieredPricingResolutionMapper.update(null, resolutionUpdateWrapper);

        LambdaUpdateWrapper<TieredPricingDuration> durationUpdateWrapper = new LambdaUpdateWrapper<>();
        durationUpdateWrapper.eq(TieredPricingDuration::getPricingId, id);
        durationUpdateWrapper.set(TieredPricingDuration::getDeleted, 1);
        tieredPricingDurationMapper.update(null, durationUpdateWrapper);

        tieredPricingRateRuleMapper.deleteByPricingId(id);

        return this.removeById(id);
    }

    @Override
    public Page<TieredPricingVo> getPricingPage(TieredPricingQo qo, int pageNum, int pageSize) {
        LambdaQueryWrapper<TieredPricing> queryWrapper = buildQueryWrapper(qo);
        queryWrapper.orderByDesc(TieredPricing::getId);

        Page<TieredPricing> page = new Page<>(pageNum, pageSize);
        IPage<TieredPricing> pricingPage = page(page, queryWrapper);

        Page<TieredPricingVo> resultPage = new Page<>(pricingPage.getCurrent(), pricingPage.getSize(), pricingPage.getTotal());
        List<TieredPricingVo> voList = pricingPage.getRecords().stream().map(this::convertToVo).collect(Collectors.toList());
        batchFillChannelNames(voList);
        resultPage.setRecords(voList);
        return resultPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleStatus(Long id, Integer status) {
        return toggleStatus(id, status, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleStatus(Long id, Integer status, Integer expectedScope) {
        TieredPricing pricing = this.getById(id);
        if (pricing == null) {
            throw new BusinessException("定价不存在");
        }
        validateScope(pricing, expectedScope);

        LambdaUpdateWrapper<TieredPricing> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(TieredPricing::getId, id);
        updateWrapper.set(TieredPricing::getPricingStatus, status);
        updateWrapper.set(TieredPricing::getUpdatedAt, new Date());

        return this.update(updateWrapper);
    }

    @Override
    public List<TieredPricingHistoryVo> getPricingHistory(Long pricingId) {
        return getPricingHistory(pricingId, null);
    }

    @Override
    public List<TieredPricingHistoryVo> getPricingHistory(Long pricingId, Integer expectedScope) {
        TieredPricing pricing = this.getById(pricingId);
        if (pricing == null) {
            throw new BusinessException("定价不存在");
        }
        validateScope(pricing, expectedScope);

        LambdaQueryWrapper<TieredPricingHistory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TieredPricingHistory::getPricingId, pricingId);
        queryWrapper.orderByDesc(TieredPricingHistory::getCreatedAt);
        List<TieredPricingHistory> historyList = tieredPricingHistoryMapper.selectList(queryWrapper);

        return historyList.stream().map(this::convertToHistoryVo).collect(Collectors.toList());
    }


    @Override
    public Page<TieredPricingVo> modelSquare(TieredPricingQo qo, int pageNum, int pageSize) {
        LambdaQueryWrapper<TieredPricing> queryWrapper = buildQueryWrapper(qo);
        queryWrapper.orderByDesc(TieredPricing::getId);

        Page<TieredPricing> page = new Page<>(pageNum, pageSize);
        IPage<TieredPricing> pricingPage = page(page, queryWrapper);

        Page<TieredPricingVo> resultPage = new Page<>(pricingPage.getCurrent(), pricingPage.getSize(), pricingPage.getTotal());
        List<TieredPricingVo> voList = pricingPage.getRecords().stream().map(this::convertToDetailVo).collect(Collectors.toList());
        batchFillChannelNames(voList);
        resultPage.setRecords(voList);
        return resultPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindOfficialPricing(Long id, Long officialPricingId) {
        if (id == null) {
            throw new BusinessException("平台定价ID不能为空");
        }
        if (officialPricingId == null) {
            throw new BusinessException("官方参考定价ID不能为空");
        }

        TieredPricing platform = this.getById(id);
        if (platform == null) {
            throw new BusinessException("平台定价不存在");
        }
        if (platform.getPricingScope() != null && platform.getPricingScope() != 0) {
            throw new BusinessException("仅平台定价(pricing_scope=0)支持关联官方定价");
        }

        TieredPricing official = this.getById(officialPricingId);
        if (official == null) {
            throw new BusinessException("官方参考定价不存在");
        }
        if (official.getPricingScope() == null || official.getPricingScope() != -1) {
            throw new BusinessException("关联目标必须是官方参考定价(pricing_scope=-1)");
        }

        LambdaUpdateWrapper<TieredPricing> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(TieredPricing::getId, id);
        updateWrapper.set(TieredPricing::getOfficialRefId, officialPricingId);
        updateWrapper.set(TieredPricing::getUpdatedAt, new Date());
        this.update(updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unbindOfficialPricing(Long id) {
        if (id == null) {
            throw new BusinessException("平台定价ID不能为空");
        }

        TieredPricing platform = this.getById(id);
        if (platform == null) {
            throw new BusinessException("平台定价不存在");
        }
        if (platform.getPricingScope() != null && platform.getPricingScope() != 0) {
            throw new BusinessException("仅平台定价(pricing_scope=0)支持解绑官方定价");
        }

        LambdaUpdateWrapper<TieredPricing> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(TieredPricing::getId, id);
        updateWrapper.set(TieredPricing::getOfficialRefId, null);
        updateWrapper.set(TieredPricing::getUpdatedAt, new Date());
        this.update(updateWrapper);
    }

    @Override
    public Page<ModelSquareCompareVo> modelSquareCompare(TieredPricingQo qo, int pageNum, int pageSize) {
        LambdaQueryWrapper<TieredPricing> queryWrapper = buildQueryWrapper(qo);
        queryWrapper.orderByDesc(TieredPricing::getId);

        Page<TieredPricing> page = new Page<>(pageNum, pageSize);
        IPage<TieredPricing> pricingPage = page(page, queryWrapper);

        Page<ModelSquareCompareVo> resultPage = new Page<>(pricingPage.getCurrent(), pricingPage.getSize(), pricingPage.getTotal());
        List<ModelSquareCompareVo> voList = pricingPage.getRecords().stream().map(p -> {
            ModelSquareCompareVo vo = new ModelSquareCompareVo();
            vo.setPlatform(convertToDetailVo(p));
            TieredPricing official = resolveOfficialPricing(p);
            if (official != null) {
                vo.setOfficial(convertToDetailVo(official));
                vo.setLinkedExplicitly(p.getOfficialRefId() != null);
            } else {
                vo.setOfficial(null);
                vo.setLinkedExplicitly(false);
            }
            return vo;
        }).collect(Collectors.toList());
        resultPage.setRecords(voList);
        return resultPage;
    }

    private TieredPricing resolveOfficialPricing(TieredPricing platform) {
        if (platform.getOfficialRefId() != null) {
            TieredPricing official = this.getById(platform.getOfficialRefId());
            if (official != null && official.getPricingScope() != null && official.getPricingScope() == -1) {
                return official;
            }
        }
        if (StringUtils.hasText(platform.getModelId())) {
            TieredPricing byId = findOfficialBy(platform.getModelId(), null);
            if (byId != null) {
                return byId;
            }
        }
        if (StringUtils.hasText(platform.getModelName())) {
            return findOfficialBy(null, platform.getModelName());
        }
        return null;
    }

    private TieredPricing findOfficialBy(String modelId, String modelName) {
        LambdaQueryWrapper<TieredPricing> w = new LambdaQueryWrapper<>();
        w.eq(TieredPricing::getPricingScope, -1);
        w.eq(TieredPricing::getPricingStatus, 1);
        if (modelId != null) {
            w.eq(TieredPricing::getModelId, modelId);
        }
        if (modelName != null) {
            w.eq(TieredPricing::getModelName, modelName);
        }
        w.orderByDesc(TieredPricing::getId);
        w.last("LIMIT 1");
        return this.getOne(w);
    }

    private TieredPricingVo convertToVo(TieredPricing pricing) {
        TieredPricingVo vo = new TieredPricingVo();
        org.springframework.beans.BeanUtils.copyProperties(pricing, vo);
        return vo;
    }

    private TieredPricingVo convertToDetailVo(TieredPricing pricing) {
        TieredPricingVo vo = convertToVo(pricing);

        if (pricing.getChannelId() != null) {
            Channel channel = channelService.getById(pricing.getChannelId());
            vo.setChannelName(channel != null ? channel.getName() : "-");
        } else {
            vo.setChannelName("-");
        }

        LambdaQueryWrapper<TieredPricingTier> tierQueryWrapper = new LambdaQueryWrapper<>();
        tierQueryWrapper.eq(TieredPricingTier::getPricingId, pricing.getId());
        tierQueryWrapper.orderByAsc(TieredPricingTier::getSortOrder);
        List<TieredPricingTier> tierList = tieredPricingTierMapper.selectList(tierQueryWrapper);
        vo.setTiers(tierList.stream().map(this::convertToTierVo).collect(Collectors.toList()));

        LambdaQueryWrapper<TieredPricingResolution> resolutionQueryWrapper = new LambdaQueryWrapper<>();
        resolutionQueryWrapper.eq(TieredPricingResolution::getPricingId, pricing.getId());
        resolutionQueryWrapper.orderByAsc(TieredPricingResolution::getSortOrder);
        List<TieredPricingResolution> resolutionList = tieredPricingResolutionMapper.selectList(resolutionQueryWrapper);
        vo.setResolutions(resolutionList.stream().map(this::convertToResolutionVo).collect(Collectors.toList()));

        LambdaQueryWrapper<TieredPricingDuration> durationQueryWrapper = new LambdaQueryWrapper<>();
        durationQueryWrapper.eq(TieredPricingDuration::getPricingId, pricing.getId());
        durationQueryWrapper.orderByAsc(TieredPricingDuration::getSortOrder);
        List<TieredPricingDuration> durationList = tieredPricingDurationMapper.selectList(durationQueryWrapper);
        vo.setDurations(durationList.stream().map(this::convertToDurationVo).collect(Collectors.toList()));

        LambdaQueryWrapper<TieredPricingRateRule> rateRuleQueryWrapper = new LambdaQueryWrapper<>();
        rateRuleQueryWrapper.eq(TieredPricingRateRule::getPricingId, pricing.getId());
        rateRuleQueryWrapper.orderByDesc(TieredPricingRateRule::getPriority);
        rateRuleQueryWrapper.orderByAsc(TieredPricingRateRule::getSortOrder);
        List<TieredPricingRateRule> rateRuleList = tieredPricingRateRuleMapper.selectList(rateRuleQueryWrapper);
        vo.setRateRules(rateRuleList.stream().map(this::convertToRateRuleVo).collect(Collectors.toList()));

        return vo;
    }

    private TieredPricingTierVo convertToTierVo(TieredPricingTier tier) {
        TieredPricingTierVo vo = new TieredPricingTierVo();
        org.springframework.beans.BeanUtils.copyProperties(tier, vo);
        if (tier.getIsClosed() != null) {
            vo.setIsClosed(tier.getIsClosed() == 1);
        }
        return vo;
    }

    private TieredPricingResolutionVo convertToResolutionVo(TieredPricingResolution resolution) {
        TieredPricingResolutionVo vo = new TieredPricingResolutionVo();
        org.springframework.beans.BeanUtils.copyProperties(resolution, vo);
        return vo;
    }

    private TieredPricingDurationVo convertToDurationVo(TieredPricingDuration duration) {
        TieredPricingDurationVo vo = new TieredPricingDurationVo();
        org.springframework.beans.BeanUtils.copyProperties(duration, vo);
        if (duration.getMinSeconds() != null) {
            vo.setMinSeconds(duration.getMinSeconds().longValue());
        }
        if (duration.getMaxSeconds() != null) {
            vo.setMaxSeconds(duration.getMaxSeconds().longValue());
        }
        return vo;
    }

    private TieredPricingRateRuleVo convertToRateRuleVo(TieredPricingRateRule rule) {
        TieredPricingRateRuleVo vo = new TieredPricingRateRuleVo();
        org.springframework.beans.BeanUtils.copyProperties(rule, vo);
        return vo;
    }

    private TieredPricingHistoryVo convertToHistoryVo(TieredPricingHistory history) {
        TieredPricingHistoryVo vo = new TieredPricingHistoryVo();
        org.springframework.beans.BeanUtils.copyProperties(history, vo);
        return vo;
    }

    private void validateTiers(List<TieredPricingTierDto> tiers) {
        if (tiers == null || tiers.isEmpty()) {
            return;
        }

        Map<String, List<TieredPricingTierDto>> tiersByType = tiers.stream()
                .collect(Collectors.groupingBy(TieredPricingTierDto::getTierType));

        for (Map.Entry<String, List<TieredPricingTierDto>> entry : tiersByType.entrySet()) {
            String tierType = entry.getKey();
            List<TieredPricingTierDto> typeTiers = entry.getValue();

            typeTiers.sort(Comparator.comparing(TieredPricingTierDto::getMinTokens));

            for (int i = 0; i < typeTiers.size(); i++) {
                TieredPricingTierDto tier = typeTiers.get(i);
                int tierIndex = i + 1;

                if (tier.getMinTokens() == null) {
                    throw new BusinessException(getTierTypeName(tierType) + "第" + tierIndex + "个阶梯的最小token数不能为空");
                }

                if (tier.getMaxTokens() != null && tier.getMaxTokens() != -1 && tier.getMinTokens() >= tier.getMaxTokens()) {
                    throw new BusinessException(getTierTypeName(tierType) + "第" + tierIndex + "个阶梯的最小token数必须小于最大token数");
                }

                if (i > 0) {
                    TieredPricingTierDto prevTier = typeTiers.get(i - 1);
                    Long prevMax = prevTier.getMaxTokens();

                    if (prevMax == null || prevMax == -1) {
                        throw new BusinessException(getTierTypeName(tierType) + "第" + (tierIndex - 1) + "个阶梯已设置无上限，不能再添加后续阶梯");
                    }

                    if (tier.getMinTokens() < prevMax) {
                        throw new BusinessException(getTierTypeName(tierType) + "第" + (tierIndex - 1) + "个区间与第" + tierIndex + "个区间存在重叠");
                    }
                }
            }
        }
    }

    private String getTierTypeName(String tierType) {
        if (tierType == null) {
            return "未知类型阶梯";
        }
        return switch (tierType) {
            case "TEXT_INPUT" -> "文本输入阶梯";
            case "TEXT_OUTPUT" -> "文本输出阶梯";
            case "IMAGE_INPUT" -> "图像输入阶梯";
            case "IMAGE_OUTPUT" -> "图像输出阶梯";
            case "AUDIO_INPUT" -> "音频输入阶梯";
            case "AUDIO_OUTPUT" -> "音频输出阶梯";
            case "VIDEO_INPUT" -> "视频输入阶梯";
            case "VIDEO_OUTPUT" -> "视频输出阶梯";
            default -> tierType + "阶梯";
        };
    }

    private LambdaQueryWrapper<TieredPricing> buildQueryWrapper(TieredPricingQo qo) {
        LambdaQueryWrapper<TieredPricing> wrapper = new LambdaQueryWrapper<>();
        if (qo != null) {
            if (StringUtils.hasText(qo.getModelName())) wrapper.like(TieredPricing::getModelName, qo.getModelName());
            if (StringUtils.hasText(qo.getModelCategory())) wrapper.eq(TieredPricing::getModelCategory, qo.getModelCategory());
            if (qo.getPricingStatus() != null) wrapper.eq(TieredPricing::getPricingStatus, qo.getPricingStatus());
            if (StringUtils.hasText(qo.getPricingMode())) wrapper.eq(TieredPricing::getPricingMode, qo.getPricingMode());
            if (qo.getPricingScope() != null) {
                if (qo.getPricingScope() == 0) {
                    wrapper.and(w -> w.eq(TieredPricing::getPricingScope, 0).or().isNull(TieredPricing::getPricingScope));
                } else if (qo.getPricingScope() == 1) {
                    wrapper.eq(TieredPricing::getPricingScope, 1);
                } else if (qo.getPricingScope() == -1) {
                    wrapper.eq(TieredPricing::getPricingScope, -1);
                }
            }
            if (qo.getChannelId() != null) {
                wrapper.eq(TieredPricing::getChannelId, qo.getChannelId());
            }
            if (StringUtils.hasText(qo.getModelId())) wrapper.eq(TieredPricing::getModelId, qo.getModelId());
        }
        return wrapper;
    }

    private void validateScope(TieredPricing pricing, Integer expectedScope) {
        if (expectedScope == null) {
            return;
        }
        if (expectedScope == 0) {
            if (pricing.getPricingScope() != null && pricing.getPricingScope() != 0) {
                throw new BusinessException("scope不匹配，禁止操作");
            }
        } else if (expectedScope == 1) {
            if (pricing.getPricingScope() == null || pricing.getPricingScope() != 1) {
                throw new BusinessException("scope不匹配，禁止操作");
            }
        } else if (expectedScope == -1) {
            if (pricing.getPricingScope() == null || pricing.getPricingScope() != -1) {
                throw new BusinessException("scope不匹配，禁止操作");
            }
        }
    }

    private void batchFillChannelNames(List<TieredPricingVo> voList) {
        if (voList == null || voList.isEmpty()) {
            return;
        }
        Set<Long> channelIds = new HashSet<>();
        for (TieredPricingVo vo : voList) {
            if (vo.getChannelId() != null) {
                channelIds.add(vo.getChannelId());
            }
        }
        if (channelIds.isEmpty()) {
            for (TieredPricingVo vo : voList) {
                if (vo.getChannelName() == null) {
                    vo.setChannelName("-");
                }
            }
            return;
        }
        Collection<Channel> channels = channelService.listByIds(channelIds);
        Map<Long, String> idToName = channels.stream()
                .collect(Collectors.toMap(Channel::getId, Channel::getName, (a, b) -> a));
        for (TieredPricingVo vo : voList) {
            if (vo.getChannelId() != null) {
                String name = idToName.get(vo.getChannelId());
                vo.setChannelName(name != null ? name : "-");
            } else {
                vo.setChannelName("-");
            }
        }
    }

    @Override
    public TieredPricingCompareSummaryVo compareTieredPricing(TieredPricingCompareQo qo) {
        if (qo == null) qo = new TieredPricingCompareQo();

        LambdaQueryWrapper<TieredPricing> globalWrapper = new LambdaQueryWrapper<>();
        TieredPricingCompareQo finalQo = qo;
        globalWrapper.and(w -> w.like(StringUtils.hasText(finalQo.getKeyword()) ,TieredPricing::getModelName, finalQo.getKeyword())
                .or().isNull(TieredPricing::getPricingScope));
        globalWrapper.orderByDesc(TieredPricing::getId);
        List<TieredPricing> allGlobalList = this.list(globalWrapper);
        Map<String, TieredPricing> globalMap = new java.util.LinkedHashMap<>();
        for (TieredPricing gp : allGlobalList) {
            String mid = gp.getModelId();
            if (mid != null && !globalMap.containsKey(mid)) {
                globalMap.put(mid, gp);
            }
        }
        List<Long> globalPricingIds = globalMap.values().stream().map(TieredPricing::getId).collect(Collectors.toList());

        Map<Long, Integer> globalTierCountById = countTiersByPricingIds(globalPricingIds);
        Map<Long, Integer> globalResCountById = countResolutionsByPricingIds(globalPricingIds);
        Map<Long, Integer> globalDurCountById = countDurationsByPricingIds(globalPricingIds);
        Map<Long, Integer> globalRuleCountById = countRateRulesByPricingIds(globalPricingIds);

        LambdaQueryWrapper<TieredPricing> channelWrapper = new LambdaQueryWrapper<>();
        channelWrapper.like(StringUtils.hasText(finalQo.getKeyword()) ,TieredPricing::getModelName, finalQo.getKeyword());
        if (qo.getChannelIds() != null && !qo.getChannelIds().isEmpty()) {
            channelWrapper.in(TieredPricing::getChannelId, qo.getChannelIds());
        }
        channelWrapper.orderByDesc(TieredPricing::getId);
        List<TieredPricing> allChannelList = this.list(channelWrapper);

        Map<String, Map<Long, TieredPricing>> channelByModelChannel = new java.util.HashMap<>();
        Set<Long> involvedChannelIdSet = new HashSet<>();
        List<Long> allChannelPricingIds = new ArrayList<>();
        for (TieredPricing cp : allChannelList) {
            if (cp.getChannelId() != null) {
                involvedChannelIdSet.add(cp.getChannelId());
            }
            allChannelPricingIds.add(cp.getId());
            String mid = cp.getModelId();

            if (mid == null) mid = "_no_model_id_" + cp.getId();
            channelByModelChannel.computeIfAbsent(mid, k -> new java.util.HashMap<>())
                    .put(cp.getChannelId(), cp);
        }

        if (qo.getChannelIds() != null && !qo.getChannelIds().isEmpty()) {
            involvedChannelIdSet.retainAll(new HashSet<>(qo.getChannelIds()));
        } else {
            LambdaQueryWrapper<Channel> chWrapper = new LambdaQueryWrapper<>();
            involvedChannelIdSet.addAll(channelService.list(chWrapper).stream().map(Channel::getId).collect(Collectors.toList()));
        }

        Map<Long, Integer> channelTierCountById = countTiersByPricingIds(allChannelPricingIds);
        Map<Long, Integer> channelResCountById = countResolutionsByPricingIds(allChannelPricingIds);
        Map<Long, Integer> channelDurCountById = countDurationsByPricingIds(allChannelPricingIds);
        Map<Long, Integer> channelRuleCountById = countRateRulesByPricingIds(allChannelPricingIds);

        Map<Long, String> channelNameMap = new java.util.HashMap<>();
        if (!involvedChannelIdSet.isEmpty()) {
            Collection<Channel> channels = channelService.listByIds(involvedChannelIdSet);
            for (Channel ch : channels) {
                channelNameMap.put(ch.getId(), ch.getName());
            }
        }

        List<TieredPricingCompareRowVo> allRows = new ArrayList<>();


        for (Map.Entry<String, TieredPricing> ge : globalMap.entrySet()) {
            String modelId = ge.getKey();
            TieredPricing globalP = ge.getValue();
            TieredPricing channelP = null;
            Map<Long, TieredPricing> chMap = channelByModelChannel.get(modelId);
            if (chMap != null) {
                for (Map.Entry<Long, TieredPricing> chentry :chMap.entrySet() ){
                   Long  chId = chentry.getKey();
                    channelP = chMap.get(chId);
                    allRows.add(buildCompareRow(chId, channelNameMap.get(chId), modelId, globalP, channelP,
                            globalTierCountById, globalResCountById, globalDurCountById, globalRuleCountById,
                            channelTierCountById, channelResCountById, channelDurCountById, channelRuleCountById));
                }
            }
        }

        for (Map.Entry<String, Map<Long, TieredPricing>> me : channelByModelChannel.entrySet()) {
            String modelId = me.getKey();
            if (modelId.startsWith("_no_model_id_")) continue;
            if (globalMap.containsKey(modelId)) continue;
            for (Map.Entry<Long, TieredPricing> ce : me.getValue().entrySet()) {
                Long chId = ce.getKey();
                if (!involvedChannelIdSet.contains(chId)) continue;
                TieredPricing channelP = ce.getValue();
                allRows.add(buildCompareRow(chId, channelNameMap.get(chId), modelId, null, channelP,
                        globalTierCountById, globalResCountById, globalDurCountById, globalRuleCountById,
                        channelTierCountById, channelResCountById, channelDurCountById, channelRuleCountById));
            }
        }

        List<TieredPricingCompareRowVo> filteredRows = filterRows(allRows, qo);

        long identical = 0, partialDiff = 0, channelMissing = 0, channelPrivate = 0, globalMissing = 0;
        for (TieredPricingCompareRowVo r : filteredRows) {
            String s = r.getDiffStatus();
            if ("IDENTICAL".equals(s)) identical++;
            else if ("PARTIAL_DIFF".equals(s)) partialDiff++;
            else if ("CHANNEL_MISSING".equals(s)) channelMissing++;
            else if ("CHANNEL_PRIVATE".equals(s)) channelPrivate++;
            else if ("GLOBAL_MISSING".equals(s)) globalMissing++;
        }

        int pageNo = qo.getPageNo() == null || qo.getPageNo() < 1 ? 1 : qo.getPageNo();
        int pageSize = qo.getPageSize() == null || qo.getPageSize() < 1 ? 20 : (qo.getPageSize() > 200 ? 200 : qo.getPageSize());
        int from = (pageNo - 1) * pageSize;
        int to = Math.min(from + pageSize, filteredRows.size());
        List<TieredPricingCompareRowVo> pagedRows = from >= filteredRows.size() ? new ArrayList<>() : new ArrayList<>(filteredRows.subList(from, to));

        TieredPricingCompareSummaryVo result = new TieredPricingCompareSummaryVo();
        result.setIdentical(identical);
        result.setPartialDiff(partialDiff);
        result.setChannelMissing(channelMissing);
        result.setChannelPrivate(channelPrivate);
        result.setGlobalMissing(globalMissing);
        result.setTotalRows((long) filteredRows.size());
        result.setGlobalBenchmarkCount(globalMap.size());
//        result.setInvolvedChannelCount(involvedChannelIds.size());
        result.setRows(pagedRows);
        return result;
    }

    private List<TieredPricingCompareRowVo> filterRows(List<TieredPricingCompareRowVo> all, TieredPricingCompareQo qo) {
        List<TieredPricingCompareRowVo> result = new ArrayList<>();
        String modelCategory = cleanStr(qo.getModelCategory());
        String pricingMode = cleanStr(qo.getPricingMode());
        String keyword = cleanStr(qo.getKeyword());
        List<String> statusList = qo.getStatusList();
        boolean hasStatusFilter = statusList != null && !statusList.isEmpty() && !statusList.stream().allMatch(s -> "ALL".equalsIgnoreCase(cleanStr(s)));
        Boolean moreExpensive = qo.getPriceMoreThanGlobal();
        Boolean cheaper = qo.getPriceLessThanGlobal();

        for (TieredPricingCompareRowVo r : all) {
            if (modelCategory != null) {
                String v = r.getModelCategory();
                if (v == null || !v.toLowerCase().contains(modelCategory.toLowerCase())) continue;
            }
            if (pricingMode != null) {
                String gp = r.getGlobalPricingMode();
                String cp = r.getChannelPricingMode();
                boolean ok = (gp != null && gp.toLowerCase().contains(pricingMode.toLowerCase()))
                        || (cp != null && cp.toLowerCase().contains(pricingMode.toLowerCase()));
                if (!ok) continue;
            }
            if (keyword != null) {
                String mi = r.getModelId() == null ? "" : r.getModelId();
                String mn = r.getModelName() == null ? "" : r.getModelName();
                String kw = keyword.toLowerCase();
                if (!mi.toLowerCase().contains(kw) && !mn.toLowerCase().contains(kw)) continue;
            }
            if (hasStatusFilter) {
                boolean ok = false;
                for (String s : statusList) {
                    if (s != null && s.equalsIgnoreCase(r.getDiffStatus())) { ok = true; break; }
                }
                if (!ok) continue;
            }
            if (Boolean.TRUE.equals(moreExpensive)) {
                if (r.getPriceDiff() == null || r.getPriceDiff().compareTo(java.math.BigDecimal.ZERO) <= 0) continue;
            }
            if (Boolean.TRUE.equals(cheaper)) {
                if (r.getPriceDiff() == null || r.getPriceDiff().compareTo(java.math.BigDecimal.ZERO) >= 0) continue;
            }
            result.add(r);
        }
        return result;
    }

    private String cleanStr(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private TieredPricingCompareRowVo buildCompareRow(Long channelId, String channelName, String modelId,
                                                       TieredPricing globalP, TieredPricing channelP,
                                                       Map<Long, Integer> globalTierCountById, Map<Long, Integer> globalResCountById, Map<Long, Integer> globalDurCountById, Map<Long, Integer> globalRuleCountById,
                                                       Map<Long, Integer> channelTierCountById, Map<Long, Integer> channelResCountById, Map<Long, Integer> channelDurCountById, Map<Long, Integer> channelRuleCountById) {
        TieredPricingCompareRowVo row = new TieredPricingCompareRowVo();
        row.setChannelId(channelId);
        row.setChannelName(channelName != null ? channelName : "-");
        row.setModelId(modelId);
        row.setRowKey(channelId + "_" + (modelId == null ? "null" : modelId));

        if (globalP != null) {
            row.setModelName(globalP.getModelName());
            row.setModelCategory(globalP.getModelCategory());
            row.setSupplierName(globalP.getSupplierName());
            row.setModelVersion(globalP.getModelVersion());
            row.setGlobalPricingId(globalP.getId());
            row.setGlobalPricingMode(globalP.getPricingMode());
            row.setGlobalPerCallPrice(globalP.getPerCallPrice());
            row.setGlobalBillingMode(globalP.getBillingMode());
            row.setGlobalStatus(globalP.getPricingStatus() != null && globalP.getPricingStatus() == 1 ? "enabled" : "disabled");
            row.setGlobalTierCount(globalTierCountById.getOrDefault(globalP.getId(), 0));
            row.setGlobalResolutionCount(globalResCountById.getOrDefault(globalP.getId(), 0));
            row.setGlobalDurationCount(globalDurCountById.getOrDefault(globalP.getId(), 0));
            row.setGlobalRateRuleCount(globalRuleCountById.getOrDefault(globalP.getId(), 0));
        }
        if (channelP != null) {
            if (row.getModelName() == null) row.setModelName(channelP.getModelName());
            if (row.getModelCategory() == null) row.setModelCategory(channelP.getModelCategory());
            if (row.getSupplierName() == null) row.setSupplierName(channelP.getSupplierName());
            if (row.getModelVersion() == null) row.setModelVersion(channelP.getModelVersion());
            row.setChannelPricingId(channelP.getId());
            row.setChannelPricingMode(channelP.getPricingMode());
            row.setChannelPerCallPrice(channelP.getPerCallPrice());
            row.setChannelBillingMode(channelP.getBillingMode());
            row.setChannelStatus(channelP.getPricingStatus() != null && channelP.getPricingStatus() == 1 ? "enabled" : "disabled");
            row.setChannelTierCount(channelTierCountById.getOrDefault(channelP.getId(), 0));
            row.setChannelResolutionCount(channelResCountById.getOrDefault(channelP.getId(), 0));
            row.setChannelDurationCount(channelDurCountById.getOrDefault(channelP.getId(), 0));
            row.setChannelRateRuleCount(channelRuleCountById.getOrDefault(channelP.getId(), 0));
        }

        java.math.BigDecimal gPrice = row.getGlobalPerCallPrice();
        java.math.BigDecimal cPrice = row.getChannelPerCallPrice();
        if (gPrice != null && cPrice != null) {
            row.setPriceDiff(cPrice.subtract(gPrice));
            if (gPrice.compareTo(java.math.BigDecimal.ZERO) != 0) {
                row.setPriceDiffPct(cPrice.subtract(gPrice).divide(gPrice, 6, java.math.RoundingMode.HALF_UP));
            }
        }

        List<String> diffTags = new ArrayList<>();
        if (globalP != null && channelP != null) {
            boolean mainDiff = !Objects.equals(globalP.getPricingMode(), channelP.getPricingMode())
                    || !Objects.equals(globalP.getBillingMode(), channelP.getBillingMode())
                    || !Objects.equals(globalP.getPerCallPrice(), channelP.getPerCallPrice())
                    || !Objects.equals(globalP.getPricingStatus(), channelP.getPricingStatus())
                    || !Objects.equals(globalP.getModelCategory(), channelP.getModelCategory());
            int gTc = row.getGlobalTierCount() == null ? 0 : row.getGlobalTierCount();
            int cTc = row.getChannelTierCount() == null ? 0 : row.getChannelTierCount();
            int gRc = row.getGlobalResolutionCount() == null ? 0 : row.getGlobalResolutionCount();
            int cRc = row.getChannelResolutionCount() == null ? 0 : row.getChannelResolutionCount();
            int gDc = row.getGlobalDurationCount() == null ? 0 : row.getGlobalDurationCount();
            int cDc = row.getChannelDurationCount() == null ? 0 : row.getChannelDurationCount();
            int gRr = row.getGlobalRateRuleCount() == null ? 0 : row.getGlobalRateRuleCount();
            int cRr = row.getChannelRateRuleCount() == null ? 0 : row.getChannelRateRuleCount();

            if (mainDiff) diffTags.add("主表不同");
            if (gTc != cTc) diffTags.add(gTc < cTc ? "新增tier" : "少tier");
            else if (gTc > 0) diffTags.add("tier不同");
            if (gRc != cRc) diffTags.add(gRc < cRc ? "新增res" : "少res");
            else if (gRc > 0) diffTags.add("res不同");
            if (gDc != cDc) diffTags.add(gDc < cDc ? "新增dur" : "少dur");
            else if (gDc > 0) diffTags.add("dur不同");
            if (gRr != cRr) diffTags.add(gRr < cRr ? "新增rule" : "少rule");
            else if (gRr > 0) diffTags.add("rule不同");

            boolean identical = !mainDiff && (gTc == cTc) && (gRc == cRc) && (gDc == cDc) && (gRr == cRr)
                    && Objects.equals(globalP.getPerCallPrice(), channelP.getPerCallPrice());
            row.setDiffStatus(identical ? "IDENTICAL" : "PARTIAL_DIFF");
        } else if (globalP != null) {
            row.setDiffStatus("CHANNEL_MISSING");
            diffTags.add("渠道缺失");
        } else if (channelP != null) {
            if (channelP.getModelId() != null) {
                row.setDiffStatus("CHANNEL_PRIVATE");
                diffTags.add("渠道私有");
            } else {
                row.setDiffStatus("CHANNEL_PRIVATE");
                diffTags.add("渠道私有");
            }
        } else {
            row.setDiffStatus("GLOBAL_MISSING");
        }

        row.setDiffTags(diffTags);
        row.setDiffSummary(buildDiffSummary(row, diffTags));
        return row;
    }

    private String buildDiffSummary(TieredPricingCompareRowVo row, List<String> tags) {
        StringBuilder sb = new StringBuilder();
        if (row.getPriceDiffPct() != null) {
            java.math.BigDecimal p = row.getPriceDiffPct().multiply(new java.math.BigDecimal("100"));
            int sign = p.compareTo(java.math.BigDecimal.ZERO);
            String signStr = sign > 0 ? "+" : "";
            sb.append("perCallPrice").append(signStr).append(String.format("%.1f", p.doubleValue())).append("%");
        }
        if (tags != null) {
            for (String t : tags) {
                if ("主表不同".equals(t)) {
                    if (sb.length() > 0) sb.append("，");
                    sb.append("主表不同");
                } else if ("tier不同".equals(t) || "新增tier".equals(t) || "少tier".equals(t)) {
                    if (sb.length() > 0) sb.append("，");
                    Integer g = row.getGlobalTierCount();
                    Integer c = row.getChannelTierCount();
                    sb.append("tier").append(g == null ? 0 : g).append("vs").append(c == null ? 0 : c);
                } else if ("res不同".equals(t) || "新增res".equals(t) || "少res".equals(t)) {
                    if (sb.length() > 0) sb.append("，");
                    sb.append("分辨率档");
                } else if ("dur不同".equals(t) || "新增dur".equals(t) || "少dur".equals(t)) {
                    if (sb.length() > 0) sb.append("，");
                    sb.append("时长档");
                } else if ("rule不同".equals(t) || "新增rule".equals(t) || "少rule".equals(t)) {
                    if (sb.length() > 0) sb.append("，");
                    Integer g = row.getGlobalRateRuleCount();
                    Integer c = row.getChannelRateRuleCount();
                    sb.append("费率规则").append(g == null ? 0 : g).append("vs").append(c == null ? 0 : c);
                }
                if (sb.length() >= 30) break;
            }
        }
        if (sb.length() == 0) {
            String s = row.getDiffStatus();
            if ("IDENTICAL".equals(s)) sb.append("完全一致");
            else if ("CHANNEL_MISSING".equals(s)) sb.append("渠道缺失");
            else if ("CHANNEL_PRIVATE".equals(s)) sb.append("渠道私有");
            else if ("GLOBAL_MISSING".equals(s)) sb.append("全局缺失");
        }
        String out = sb.toString();
        return out.length() > 30 ? out.substring(0, 30) : out;
    }

    private Map<Long, Integer> countTiersByPricingIds(List<Long> pricingIds) {
        Map<Long, Integer> result = new java.util.HashMap<>();
        if (pricingIds == null || pricingIds.isEmpty()) return result;
        LambdaQueryWrapper<TieredPricingTier> w = new LambdaQueryWrapper<>();
        w.eq(TieredPricingTier::getDeleted, 0);
        w.in(TieredPricingTier::getPricingId, pricingIds);
        List<TieredPricingTier> list = tieredPricingTierMapper.selectList(w);
        for (TieredPricingTier t : list) {
            result.merge(t.getPricingId(), 1, Integer::sum);
        }
        return result;
    }

    private Map<Long, Integer> countResolutionsByPricingIds(List<Long> pricingIds) {
        Map<Long, Integer> result = new java.util.HashMap<>();
        if (pricingIds == null || pricingIds.isEmpty()) return result;
        LambdaQueryWrapper<TieredPricingResolution> w = new LambdaQueryWrapper<>();
        w.eq(TieredPricingResolution::getDeleted, 0);
        w.in(TieredPricingResolution::getPricingId, pricingIds);
        List<TieredPricingResolution> list = tieredPricingResolutionMapper.selectList(w);
        for (TieredPricingResolution t : list) {
            result.merge(t.getPricingId(), 1, Integer::sum);
        }
        return result;
    }

    private Map<Long, Integer> countDurationsByPricingIds(List<Long> pricingIds) {
        Map<Long, Integer> result = new java.util.HashMap<>();
        if (pricingIds == null || pricingIds.isEmpty()) return result;
        LambdaQueryWrapper<TieredPricingDuration> w = new LambdaQueryWrapper<>();
        w.eq(TieredPricingDuration::getDeleted, 0);
        w.in(TieredPricingDuration::getPricingId, pricingIds);
        List<TieredPricingDuration> list = tieredPricingDurationMapper.selectList(w);
        for (TieredPricingDuration t : list) {
            result.merge(t.getPricingId(), 1, Integer::sum);
        }
        return result;
    }

    private Map<Long, Integer> countRateRulesByPricingIds(List<Long> pricingIds) {
        Map<Long, Integer> result = new java.util.HashMap<>();
        if (pricingIds == null || pricingIds.isEmpty()) return result;
        LambdaQueryWrapper<TieredPricingRateRule> w = new LambdaQueryWrapper<>();
        w.eq(TieredPricingRateRule::getDeleted, 0);
        w.in(TieredPricingRateRule::getPricingId, pricingIds);
        List<TieredPricingRateRule> list = tieredPricingRateRuleMapper.selectList(w);
        for (TieredPricingRateRule t : list) {
            result.merge(t.getPricingId(), 1, Integer::sum);
        }
        return result;
    }

    @Override
    public TieredPricingCompareDetailVo getCompareDetail(String modelId, Long channelId) {
        TieredPricing globalP = null;
        {
            LambdaQueryWrapper<TieredPricing> w = new LambdaQueryWrapper<>();
            w.eq(TieredPricing::getDeleted, 0);
            w.and(ww -> ww.eq(TieredPricing::getPricingScope, 0).or().isNull(TieredPricing::getPricingScope));
            w.eq(TieredPricing::getModelId, modelId);
            w.orderByDesc(TieredPricing::getId);
            w.last("LIMIT 1");
            globalP = this.getOne(w);
        }
        TieredPricing channelP = null;
        {
            LambdaQueryWrapper<TieredPricing> w = new LambdaQueryWrapper<>();
            w.eq(TieredPricing::getDeleted, 0);
            w.eq(TieredPricing::getPricingScope, 1);
            w.eq(channelId != null,TieredPricing::getChannelId, channelId);
            w.isNull(channelId == null,TieredPricing::getChannelId);
            w.eq(TieredPricing::getModelId, modelId);
            w.orderByDesc(TieredPricing::getId);
            w.last("LIMIT 1");
            channelP = this.getOne(w);
        }

        TieredPricingCompareDetailVo vo = new TieredPricingCompareDetailVo();
        vo.setChannelId(channelId);
        Channel ch = channelService.getById(channelId);
        vo.setChannelName(ch != null ? ch.getName() : "-");
        vo.setModelId(modelId);
        vo.setModelName(globalP != null ? globalP.getModelName() : (channelP != null ? channelP.getModelName() : null));
        String diffStatus;
        if (globalP != null && channelP != null) diffStatus = "PARTIAL_DIFF";
        else if (globalP != null) diffStatus = "CHANNEL_MISSING";
        else if (channelP != null) diffStatus = "CHANNEL_PRIVATE";
        else diffStatus = "GLOBAL_MISSING";
        vo.setDiffStatus(diffStatus);
        vo.setDiffSummary(buildDetailSummary(globalP, channelP));

        vo.setMainFields(buildMainFieldDiffs(globalP, channelP));
        vo.setTierGroups(buildTierGroupDiffs(globalP, channelP));
        vo.setResolutions(buildResolutionDiffs(globalP, channelP));
        vo.setDurations(buildDurationDiffs(globalP, channelP));
        vo.setRateRules(buildRateRuleDiffs(globalP, channelP));
        return vo;
    }

    @Override
    public TieredPricingVo getPricingByModelName(String modelName) {
        LambdaQueryWrapper<TieredPricing> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TieredPricing::getModelName, modelName);
        queryWrapper.eq(TieredPricing::getPricingStatus, 1);
        queryWrapper.and(w -> w.eq(TieredPricing::getPricingScope, 0).or().isNull(TieredPricing::getPricingScope));
        queryWrapper.orderByDesc(TieredPricing::getId);
        queryWrapper.last("LIMIT 1");
        TieredPricing pricing = this.getOne(queryWrapper);
        if (pricing == null) {
            return null;
        }
        return convertToDetailVo(pricing);
    }

    private String buildDetailSummary(TieredPricing g, TieredPricing c) {
        if (g != null && c == null) return "该渠道缺少此模型定价";
        if (g == null && c != null) return "渠道私有模型，全局无基准";
        if (g == null) return "未找到模型信息";
        int changes = 0;
        if (!Objects.equals(g.getPerCallPrice(), c.getPerCallPrice())) changes++;
        if (!Objects.equals(g.getPricingMode(), c.getPricingMode())) changes++;
        if (!Objects.equals(g.getBillingMode(), c.getBillingMode())) changes++;
        return changes == 0 ? "完全一致" : "存在 " + changes + " 处以上差异";
    }

    private List<TieredPricingCompareDetailVo.MainFieldDiff> buildMainFieldDiffs(TieredPricing g, TieredPricing c) {
        List<TieredPricingCompareDetailVo.MainFieldDiff> list = new ArrayList<>();
        Object[][] fields = new Object[][]{
                {"modelName", "模型名称", g != null ? g.getModelName() : null, c != null ? c.getModelName() : null, false},
                {"modelCategory", "模型品类", g != null ? g.getModelCategory() : null, c != null ? c.getModelCategory() : null, false},
                {"supplierName", "供应商名", g != null ? g.getSupplierName() : null, c != null ? c.getSupplierName() : null, false},
                {"pricingMode", "定价模式", g != null ? g.getPricingMode() : null, c != null ? c.getPricingMode() : null, false},
                {"billingMode", "计费模式", g != null ? g.getBillingMode() : null, c != null ? c.getBillingMode() : null, false},
                {"perCallPrice", "按次单价", g != null ? g.getPerCallPrice() : null, c != null ? c.getPerCallPrice() : null, true},
                {"modelVersion", "模型版本", g != null ? g.getModelVersion() : null, c != null ? c.getModelVersion() : null, false},
                {"effectiveTime", "生效时间", g != null ? g.getEffectiveTime() : null, c != null ? c.getEffectiveTime() : null, false},
                {"expireTime", "过期时间", g != null ? g.getExpireTime() : null, c != null ? c.getExpireTime() : null, false},
                {"remark", "备注", g != null ? g.getRemark() : null, c != null ? c.getRemark() : null, false},
                {"pricingStatus", "定价状态", statusStr(g != null ? g.getPricingStatus() : null), statusStr(c != null ? c.getPricingStatus() : null), false},
                {"modelIcon", "模型图标", g != null ? g.getModelIcon() : null, c != null ? c.getModelIcon() : null, false},
                {"contextLength", "上下文长度", g != null ? g.getContextLength() : null, c != null ? c.getContextLength() : null, false},
                {"inputModalities", "输入模态", g != null ? g.getInputModalities() : null, c != null ? c.getInputModalities() : null, false},
                {"outputModalities", "输出模态", g != null ? g.getOutputModalities() : null, c != null ? c.getOutputModalities() : null, false},
                {"capabilities", "能力标签", g != null ? g.getCapabilities() : null, c != null ? c.getCapabilities() : null, false},
                {"batchLimit", "批量上限", g != null ? g.getBatchLimit() : null, c != null ? c.getBatchLimit() : null, false},
        };
        for (Object[] f : fields) {
            String field = (String) f[0];
            String label = (String) f[1];
            Object gVal = f[2];
            Object cVal = f[3];
            boolean isPrice = (boolean) f[4];
            TieredPricingCompareDetailVo.MainFieldDiff d = new TieredPricingCompareDetailVo.MainFieldDiff();
            d.setField(field);
            d.setFieldLabel(label);
            d.setGlobalVal(toStr(gVal));
            d.setChannelVal(toStr(cVal));
            String flag;
            if (gVal != null && cVal == null) flag = "LEFT";
            else if (gVal == null && cVal != null) flag = "RIGHT";
            else if (Objects.equals(gVal, cVal)) flag = "=";
            else flag = "≠";
            d.setDiffFlag(flag);
            if (isPrice && gVal instanceof java.math.BigDecimal && cVal instanceof java.math.BigDecimal) {
                java.math.BigDecimal gg = (java.math.BigDecimal) gVal;
                java.math.BigDecimal cc = (java.math.BigDecimal) cVal;
                if (gg.compareTo(java.math.BigDecimal.ZERO) != 0) {
                    double pct = cc.subtract(gg).divide(gg, 4, java.math.RoundingMode.HALF_UP).doubleValue() * 100;
                    String sign = pct >= 0 ? "+" : "";
                    d.setPriceDeltaPct(sign + String.format("%.1f%%", pct));
                }
            }
            list.add(d);
        }
        return list;
    }

    private String statusStr(Integer s) {
        if (s == null) return null;
        return s == 1 ? "enabled" : "disabled";
    }

    private String toStr(Object o) {
        if (o == null) return null;
        if (o instanceof java.util.Date) {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            return sdf.format((java.util.Date) o);
        }
        return String.valueOf(o);
    }

    private List<TieredPricingCompareDetailVo.TierGroupDiff> buildTierGroupDiffs(TieredPricing g, TieredPricing c) {
        List<TieredPricingTier> gTiers = g != null ? selectTiers(g.getId()) : new ArrayList<>();
        List<TieredPricingTier> cTiers = c != null ? selectTiers(c.getId()) : new ArrayList<>();
        Map<String, List<TieredPricingTier>> gByType = gTiers.stream().collect(Collectors.groupingBy(t -> t.getTierType() == null ? "UNKNOWN" : t.getTierType()));
        Map<String, List<TieredPricingTier>> cByType = cTiers.stream().collect(Collectors.groupingBy(t -> t.getTierType() == null ? "UNKNOWN" : t.getTierType()));
        Set<String> allTypes = new HashSet<>();
        allTypes.addAll(gByType.keySet());
        allTypes.addAll(cByType.keySet());
        List<TieredPricingCompareDetailVo.TierGroupDiff> result = new ArrayList<>();
        for (String type : allTypes) {
            TieredPricingCompareDetailVo.TierGroupDiff tgd = new TieredPricingCompareDetailVo.TierGroupDiff();
            tgd.setTierType(type);
            tgd.setTierTypeLabel(getTierTypeName(type));
            List<TieredPricingTier> gList = gByType.getOrDefault(type, new ArrayList<>());
            List<TieredPricingTier> cList = cByType.getOrDefault(type, new ArrayList<>());
            gList.sort(Comparator.comparing(t -> t.getMinTokens() == null ? 0L : t.getMinTokens()));
            cList.sort(Comparator.comparing(t -> t.getMinTokens() == null ? 0L : t.getMinTokens()));
            Map<Long, TieredPricingTier> cMap = new java.util.HashMap<>();
            for (TieredPricingTier ct : cList) cMap.put(ct.getMinTokens() == null ? -1L : ct.getMinTokens(), ct);
            Set<Long> usedKeys = new HashSet<>();
            List<TieredPricingCompareDetailVo.TierDiff> rows = new ArrayList<>();
            for (TieredPricingTier gt : gList) {
                Long key = gt.getMinTokens() == null ? -1L : gt.getMinTokens();
                TieredPricingTier ct = cMap.get(key);
                usedKeys.add(key);
                rows.add(buildTierDiff(gt, ct));
            }
            for (TieredPricingTier ct : cList) {
                Long key = ct.getMinTokens() == null ? -1L : ct.getMinTokens();
                if (!usedKeys.contains(key)) rows.add(buildTierDiff(null, ct));
            }
            tgd.setRows(rows);
            result.add(tgd);
        }
        return result;
    }

    private TieredPricingCompareDetailVo.TierDiff buildTierDiff(TieredPricingTier g, TieredPricingTier c) {
        TieredPricingCompareDetailVo.TierDiff d = new TieredPricingCompareDetailVo.TierDiff();
        Long minT = g != null ? g.getMinTokens() : (c != null ? c.getMinTokens() : null);
        Long maxT = g != null ? g.getMaxTokens() : (c != null ? c.getMaxTokens() : null);
        d.setMinTokens(minT);
        d.setMaxTokens(maxT);
        String maxStr = maxT == null || maxT == -1 ? "+∞" : (maxT / 1024) + "K";
        String minStr = minT == null ? "0K" : (minT / 1024) + "K";
        d.setTierKey(minStr + "-" + maxStr);
        d.setGlobalUnitPrice(g != null && g.getUnitPrice() != null ? g.getUnitPrice().toPlainString() : null);
        d.setChannelUnitPrice(c != null && c.getUnitPrice() != null ? c.getUnitPrice().toPlainString() : null);
        d.setGlobalIsClosed(g != null && g.getIsClosed() != null ? (g.getIsClosed() == 1 ? "closed" : "open") : null);
        d.setChannelIsClosed(c != null && c.getIsClosed() != null ? (c.getIsClosed() == 1 ? "closed" : "open") : null);
        String flag;
        if (g != null && c == null) flag = "LEFT";
        else if (g == null && c != null) flag = "RIGHT";
        else if (Objects.equals(g.getUnitPrice(), c.getUnitPrice()) && Objects.equals(g.getIsClosed(), c.getIsClosed())) flag = "=";
        else flag = "≠";
        d.setDiffFlag(flag);
        if (g != null && c != null && g.getUnitPrice() != null && c.getUnitPrice() != null && g.getUnitPrice().compareTo(java.math.BigDecimal.ZERO) != 0) {
            double pct = c.getUnitPrice().subtract(g.getUnitPrice()).divide(g.getUnitPrice(), 4, java.math.RoundingMode.HALF_UP).doubleValue() * 100;
            String sign = pct >= 0 ? "+" : "";
            d.setDeltaPct(sign + String.format("%.1f%%", pct));
        }
        return d;
    }

    private List<TieredPricingTier> selectTiers(Long pricingId) {
        LambdaQueryWrapper<TieredPricingTier> w = new LambdaQueryWrapper<>();
        w.eq(TieredPricingTier::getDeleted, 0);
        w.eq(TieredPricingTier::getPricingId, pricingId);
        return tieredPricingTierMapper.selectList(w);
    }

    private List<TieredPricingCompareDetailVo.ResolutionDiff> buildResolutionDiffs(TieredPricing g, TieredPricing c) {
        List<TieredPricingResolution> gList = g != null ? selectResolutions(g.getId()) : new ArrayList<>();
        List<TieredPricingResolution> cList = c != null ? selectResolutions(c.getId()) : new ArrayList<>();
        Map<String, TieredPricingResolution> gMap = new java.util.LinkedHashMap<>();
        Map<String, TieredPricingResolution> cMap = new java.util.LinkedHashMap<>();
        for (TieredPricingResolution r : gList) gMap.put(resKey(r), r);
        for (TieredPricingResolution r : cList) cMap.put(resKey(r), r);
        Set<String> allKeys = new java.util.LinkedHashSet<>();
        allKeys.addAll(gMap.keySet());
        allKeys.addAll(cMap.keySet());
        List<TieredPricingCompareDetailVo.ResolutionDiff> result = new ArrayList<>();
        for (String k : allKeys) {
            TieredPricingResolution gr = gMap.get(k);
            TieredPricingResolution cr = cMap.get(k);
            TieredPricingCompareDetailVo.ResolutionDiff d = new TieredPricingCompareDetailVo.ResolutionDiff();
            d.setResKey(k);
            d.setTierName(gr != null ? gr.getTierName() : (cr != null ? cr.getTierName() : null));
            d.setWidth(gr != null ? gr.getWidth() : (cr != null ? cr.getWidth() : null));
            d.setHeight(gr != null ? gr.getHeight() : (cr != null ? cr.getHeight() : null));
            d.setGlobalPrice(formatResPrice(gr));
            d.setChannelPrice(formatResPrice(cr));
            String flag;
            if (gr != null && cr == null) flag = "LEFT";
            else if (gr == null && cr != null) flag = "RIGHT";
            else {
                boolean eq = Objects.equals(gr.getPricePerImage(), cr.getPricePerImage())
                        && Objects.equals(gr.getPriceMultiplier(), cr.getPriceMultiplier())
                        && Objects.equals(gr.getFixedPrice(), cr.getFixedPrice());
                flag = eq ? "=" : "≠";
            }
            d.setDiffFlag(flag);
            if (gr != null && cr != null && gr.getPricePerImage() != null && cr.getPricePerImage() != null && gr.getPricePerImage().compareTo(java.math.BigDecimal.ZERO) != 0) {
                double pct = cr.getPricePerImage().subtract(gr.getPricePerImage()).divide(gr.getPricePerImage(), 4, java.math.RoundingMode.HALF_UP).doubleValue() * 100;
                String sign = pct >= 0 ? "+" : "";
                d.setDeltaPct(sign + String.format("%.1f%%", pct));
            }
            result.add(d);
        }
        return result;
    }

    private String resKey(TieredPricingResolution r) {
        if (r.getWidth() != null && r.getHeight() != null) return r.getWidth() + "x" + r.getHeight();
        if (r.getTierName() != null) return r.getTierName();
        return "res_" + r.getId();
    }

    private String formatResPrice(TieredPricingResolution r) {
        if (r == null) return null;
        List<String> parts = new ArrayList<>();
        if (r.getPricePerImage() != null) parts.add("￥" + r.getPricePerImage().toPlainString() + "/张");
        if (r.getPriceMultiplier() != null) parts.add("×" + r.getPriceMultiplier().toPlainString());
        if (r.getFixedPrice() != null) parts.add("固定￥" + r.getFixedPrice().toPlainString());
        return parts.isEmpty() ? null : String.join(" ", parts);
    }

    private List<TieredPricingResolution> selectResolutions(Long pricingId) {
        LambdaQueryWrapper<TieredPricingResolution> w = new LambdaQueryWrapper<>();
        w.eq(TieredPricingResolution::getDeleted, 0);
        w.eq(TieredPricingResolution::getPricingId, pricingId);
        return tieredPricingResolutionMapper.selectList(w);
    }

    private List<TieredPricingCompareDetailVo.DurationDiff> buildDurationDiffs(TieredPricing g, TieredPricing c) {
        List<TieredPricingDuration> gList = g != null ? selectDurations(g.getId()) : new ArrayList<>();
        List<TieredPricingDuration> cList = c != null ? selectDurations(c.getId()) : new ArrayList<>();
        Map<String, TieredPricingDuration> gMap = new java.util.LinkedHashMap<>();
        Map<String, TieredPricingDuration> cMap = new java.util.LinkedHashMap<>();
        for (TieredPricingDuration d : gList) gMap.put(durKey(d), d);
        for (TieredPricingDuration d : cList) cMap.put(durKey(d), d);
        Set<String> allKeys = new java.util.LinkedHashSet<>();
        allKeys.addAll(gMap.keySet());
        allKeys.addAll(cMap.keySet());
        List<TieredPricingCompareDetailVo.DurationDiff> result = new ArrayList<>();
        for (String k : allKeys) {
            TieredPricingDuration gd = gMap.get(k);
            TieredPricingDuration cd = cMap.get(k);
            TieredPricingCompareDetailVo.DurationDiff d = new TieredPricingCompareDetailVo.DurationDiff();
            d.setDurKey(k);
            d.setMinSeconds(gd != null && gd.getMinSeconds() != null ? gd.getMinSeconds().longValue() : (cd != null && cd.getMinSeconds() != null ? cd.getMinSeconds().longValue() : null));
            d.setMaxSeconds(gd != null && gd.getMaxSeconds() != null ? gd.getMaxSeconds().longValue() : (cd != null && cd.getMaxSeconds() != null ? cd.getMaxSeconds().longValue() : null));
            d.setGlobalMultiplier(gd != null && gd.getPriceMultiplier() != null ? gd.getPriceMultiplier().toPlainString() : null);
            d.setChannelMultiplier(cd != null && cd.getPriceMultiplier() != null ? cd.getPriceMultiplier().toPlainString() : null);
            String flag;
            if (gd != null && cd == null) flag = "LEFT";
            else if (gd == null && cd != null) flag = "RIGHT";
            else flag = Objects.equals(gd.getPriceMultiplier(), cd.getPriceMultiplier()) ? "=" : "≠";
            d.setDiffFlag(flag);
            if (gd != null && cd != null && gd.getPriceMultiplier() != null && cd.getPriceMultiplier() != null && gd.getPriceMultiplier().compareTo(java.math.BigDecimal.ZERO) != 0) {
                double pct = cd.getPriceMultiplier().subtract(gd.getPriceMultiplier()).divide(gd.getPriceMultiplier(), 4, java.math.RoundingMode.HALF_UP).doubleValue() * 100;
                String sign = pct >= 0 ? "+" : "";
                d.setDeltaPct(sign + String.format("%.1f%%", pct));
            }
            result.add(d);
        }
        return result;
    }

    private String durKey(TieredPricingDuration d) {
        String minStr = d.getMinSeconds() == null ? "0s" : d.getMinSeconds() + "s";
        String maxStr = d.getMaxSeconds() == null || d.getMaxSeconds() == -1 ? "+∞" : d.getMaxSeconds() + "s";
        return minStr + "-" + maxStr;
    }

    private List<TieredPricingDuration> selectDurations(Long pricingId) {
        LambdaQueryWrapper<TieredPricingDuration> w = new LambdaQueryWrapper<>();
        w.eq(TieredPricingDuration::getDeleted, 0);
        w.eq(TieredPricingDuration::getPricingId, pricingId);
        return tieredPricingDurationMapper.selectList(w);
    }

    private List<TieredPricingCompareDetailVo.RateRuleDiff> buildRateRuleDiffs(TieredPricing g, TieredPricing c) {
        List<TieredPricingRateRule> gList = g != null ? selectRateRules(g.getId()) : new ArrayList<>();
        List<TieredPricingRateRule> cList = c != null ? selectRateRules(c.getId()) : new ArrayList<>();
        Map<String, TieredPricingRateRule> gMap = new java.util.LinkedHashMap<>();
        Map<String, TieredPricingRateRule> cMap = new java.util.LinkedHashMap<>();
        for (TieredPricingRateRule r : gList) gMap.put(ruleKey(r), r);
        for (TieredPricingRateRule r : cList) cMap.put(ruleKey(r), r);
        Set<String> allKeys = new java.util.LinkedHashSet<>();
        allKeys.addAll(gMap.keySet());
        allKeys.addAll(cMap.keySet());
        List<TieredPricingCompareDetailVo.RateRuleDiff> result = new ArrayList<>();
        for (String k : allKeys) {
            TieredPricingRateRule gr = gMap.get(k);
            TieredPricingRateRule cr = cMap.get(k);
            TieredPricingCompareDetailVo.RateRuleDiff d = new TieredPricingCompareDetailVo.RateRuleDiff();
            d.setRuleKey(k);
            String ruleType = gr != null ? gr.getRuleType() : (cr != null ? cr.getRuleType() : "");
            d.setRuleType(ruleType);
            d.setRuleTypeLabel(ruleTypeLabel(ruleType));
            d.setRuleName(gr != null ? gr.getRuleName() : (cr != null ? cr.getRuleName() : null));
            d.setSpec(formatRuleSpec(gr != null ? gr : cr));
            d.setGlobalMultiplier(gr != null && gr.getRateMultiplier() != null ? gr.getRateMultiplier().toPlainString() : null);
            d.setChannelMultiplier(cr != null && cr.getRateMultiplier() != null ? cr.getRateMultiplier().toPlainString() : null);
            d.setGlobalPriority(gr != null ? gr.getPriority() : null);
            d.setChannelPriority(cr != null ? cr.getPriority() : null);
            d.setGlobalStatus(gr != null ? statusLabel(gr.getStatus()) : null);
            d.setChannelStatus(cr != null ? statusLabel(cr.getStatus()) : null);
            String flag;
            if (gr != null && cr == null) flag = "LEFT";
            else if (gr == null && cr != null) flag = "RIGHT";
            else flag = Objects.equals(gr.getRateMultiplier(), cr.getRateMultiplier()) ? "=" : "≠";
            d.setDiffFlag(flag);
            if (gr != null && cr != null && gr.getRateMultiplier() != null && cr.getRateMultiplier() != null
                    && gr.getRateMultiplier().compareTo(java.math.BigDecimal.ZERO) != 0) {
                double pct = cr.getRateMultiplier().subtract(gr.getRateMultiplier()).divide(gr.getRateMultiplier(), 4, java.math.RoundingMode.HALF_UP).doubleValue() * 100;
                String sign = pct >= 0 ? "+" : "";
                d.setDeltaPct(sign + String.format("%.1f%%", pct));
            }
            result.add(d);
        }
        return result;
    }

    private String ruleKey(TieredPricingRateRule r) {
        String range = "date_priority".equals(r.getRuleType()) || "date_regular".equals(r.getRuleType())
                ? safeRange(r.getStartDate(), r.getEndDate())
                : safeRange(r.getStartTime(), r.getEndTime());
        return r.getRuleType() + "|" + range + "|" + (r.getRuleName() == null ? "" : r.getRuleName());
    }

    private String formatRuleSpec(TieredPricingRateRule r) {
        if (r == null) return null;
        return "date_priority".equals(r.getRuleType()) || "date_regular".equals(r.getRuleType())
                ? safeRange(r.getStartDate(), r.getEndDate())
                : safeRange(r.getStartTime(), r.getEndTime());
    }

    private String safeRange(String start, String end) {
        if (start == null && end == null) return "";
        if (start == null) return "~" + end;
        if (end == null) return start + "~";
        return start + " ~ " + end;
    }

    private String ruleTypeLabel(String ruleType) {
        if ("time_slot".equals(ruleType)) return "时间段费率";
        if ("date_priority".equals(ruleType)) return "特殊日期费率";
        if ("date_regular".equals(ruleType)) return "常规日期费率";
        return ruleType;
    }

    private String statusLabel(Integer status) {
        if (status == null) return null;
        return status == 1 ? "启用" : "停用";
    }

    private List<TieredPricingRateRule> selectRateRules(Long pricingId) {
        LambdaQueryWrapper<TieredPricingRateRule> w = new LambdaQueryWrapper<>();
        w.eq(TieredPricingRateRule::getDeleted, 0);
        w.eq(TieredPricingRateRule::getPricingId, pricingId);
        w.orderByDesc(TieredPricingRateRule::getPriority);
        w.orderByAsc(TieredPricingRateRule::getSortOrder);
        return tieredPricingRateRuleMapper.selectList(w);
    }

}
