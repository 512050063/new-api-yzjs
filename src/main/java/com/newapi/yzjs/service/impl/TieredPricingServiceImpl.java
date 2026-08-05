
package com.newapi.yzjs.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.entity.TieredPricing;
import com.newapi.yzjs.entity.TieredPricingDuration;
import com.newapi.yzjs.entity.TieredPricingHistory;
import com.newapi.yzjs.entity.TieredPricingResolution;
import com.newapi.yzjs.entity.TieredPricingTier;
import com.newapi.yzjs.entity.dto.TieredPricingDto;
import com.newapi.yzjs.entity.dto.TieredPricingDurationDto;
import com.newapi.yzjs.entity.dto.TieredPricingResolutionDto;
import com.newapi.yzjs.entity.dto.TieredPricingTierDto;
import com.newapi.yzjs.entity.qo.TieredPricingQo;
import com.newapi.yzjs.entity.vo.TieredPricingDurationVo;
import com.newapi.yzjs.entity.vo.TieredPricingHistoryVo;
import com.newapi.yzjs.entity.vo.TieredPricingResolutionVo;
import com.newapi.yzjs.entity.vo.TieredPricingTierVo;
import com.newapi.yzjs.entity.vo.TieredPricingVo;
import com.newapi.yzjs.mapper.TieredPricingDurationMapper;
import com.newapi.yzjs.mapper.TieredPricingHistoryMapper;
import com.newapi.yzjs.mapper.TieredPricingMapper;
import com.newapi.yzjs.mapper.TieredPricingResolutionMapper;
import com.newapi.yzjs.mapper.TieredPricingTierMapper;
import com.newapi.yzjs.service.ITieredPricingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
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
    private TieredPricingHistoryMapper tieredPricingHistoryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TieredPricingVo createPricing(TieredPricingDto dto) {
        validateTiers(dto.getTiers());

        if (!StringUtils.hasText(dto.getModelName())) {
            throw new BusinessException("模型名称不能为空");
        }

        LambdaQueryWrapper<TieredPricing> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(TieredPricing::getModelName, dto.getModelName());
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

        if (StringUtils.hasText(dto.getModelName()) && !dto.getModelName().equals(pricing.getModelName())) {
            LambdaQueryWrapper<TieredPricing> checkWrapper = new LambdaQueryWrapper<>();
            checkWrapper.eq(TieredPricing::getModelName, dto.getModelName());
            checkWrapper.ne(TieredPricing::getId, dto.getId());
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

        updateWrapper.set(TieredPricing::getUpdatedAt, new Date());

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
                tieredPricingDurationMapper.insert(duration);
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
        TieredPricing pricing = this.getById(id);
        if (pricing == null) {
            throw new BusinessException("定价不存在");
        }
        return convertToDetailVo(pricing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deletePricing(Long id) {
        TieredPricing pricing = this.getById(id);
        if (pricing == null) {
            throw new BusinessException("定价不存在");
        }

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

        return this.removeById(id);
    }

    @Override
    public Page<TieredPricingVo> getPricingPage(TieredPricingQo qo, int pageNum, int pageSize) {
        LambdaQueryWrapper<TieredPricing> queryWrapper = buildQueryWrapper(qo);
        queryWrapper.orderByDesc(TieredPricing::getId);

        Page<TieredPricing> page = new Page<>(pageNum, pageSize);
        IPage<TieredPricing> pricingPage = page(page, queryWrapper);

        Page<TieredPricingVo> resultPage = new Page<>(pricingPage.getCurrent(), pricingPage.getSize(), pricingPage.getTotal());
        resultPage.setRecords(pricingPage.getRecords().stream().map(this::convertToVo).collect(Collectors.toList()));
        return resultPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleStatus(Long id, Integer status) {
        TieredPricing pricing = this.getById(id);
        if (pricing == null) {
            throw new BusinessException("定价不存在");
        }

        LambdaUpdateWrapper<TieredPricing> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(TieredPricing::getId, id);
        updateWrapper.set(TieredPricing::getPricingStatus, status);
        updateWrapper.set(TieredPricing::getUpdatedAt, new Date());

        return this.update(updateWrapper);
    }

    @Override
    public List<TieredPricingHistoryVo> getPricingHistory(Long pricingId) {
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
        resultPage.setRecords(pricingPage.getRecords().stream().map(this::convertToDetailVo).collect(Collectors.toList()));
        return resultPage;
    }

    private TieredPricingVo convertToVo(TieredPricing pricing) {
        TieredPricingVo vo = new TieredPricingVo();
        org.springframework.beans.BeanUtils.copyProperties(pricing, vo);
        return vo;
    }

    private TieredPricingVo convertToDetailVo(TieredPricing pricing) {
        TieredPricingVo vo = convertToVo(pricing);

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
            if (StringUtils.hasText(qo.getModelName())) {
                wrapper.like(TieredPricing::getModelName, qo.getModelName());
            }
            if (StringUtils.hasText(qo.getModelCategory())) {
                wrapper.eq(TieredPricing::getModelCategory, qo.getModelCategory());
            }
            if (qo.getPricingStatus() != null) {
                wrapper.eq(TieredPricing::getPricingStatus, qo.getPricingStatus());
            }
            if (StringUtils.hasText(qo.getPricingMode())) {
                wrapper.eq(TieredPricing::getPricingMode, qo.getPricingMode());
            }
        }

        return wrapper;
    }

}
