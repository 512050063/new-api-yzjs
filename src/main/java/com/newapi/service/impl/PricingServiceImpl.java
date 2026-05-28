
package com.newapi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.entity.Pricing;
import com.newapi.entity.dto.PricingDto;
import com.newapi.entity.qo.PricingQo;
import com.newapi.entity.vo.PricingVo;
import com.newapi.exception.BusinessException;
import com.newapi.mapper.PricingMapper;
import com.newapi.service.IPricingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PricingServiceImpl extends ServiceImpl<PricingMapper, Pricing> implements IPricingService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PricingVo createPricing(PricingDto pricingDto) {
        if (!StringUtils.hasText(pricingDto.getModelName())) {
            throw new BusinessException("模型名称不能为空");
        }

        Pricing pricing = new Pricing();
        BeanUtils.copyProperties(pricingDto, pricing);

        if (pricing.getModelRatio() == null) {
            pricing.setModelRatio(1.0);
        }
        if (pricing.getCompletionRatio() == null) {
            pricing.setCompletionRatio(1.0);
        }
        if (pricing.getCacheRatio() == null) {
            pricing.setCacheRatio(1.0);
        }
        if (pricing.getCreateCacheRatio() == null) {
            pricing.setCreateCacheRatio(1.0);
        }
        if (pricing.getImageRatio() == null) {
            pricing.setImageRatio(1.0);
        }
        if (pricing.getAudioRatio() == null) {
            pricing.setAudioRatio(1.0);
        }
        if (pricing.getAudioCompletionRatio() == null) {
            pricing.setAudioCompletionRatio(1.0);
        }

        this.save(pricing);
        return convertToVo(pricing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PricingVo updatePricing(PricingDto pricingDto) {
        if (pricingDto.getId() == null) {
            throw new BusinessException("定价ID不能为空");
        }

        Pricing pricing = this.getById(pricingDto.getId());
        if (pricing == null) {
            throw new BusinessException("定价不存在");
        }

        BeanUtils.copyProperties(pricingDto, pricing, "id", "createdAt", "updatedAt");
        this.updateById(pricing);

        return convertToVo(pricing);
    }

    @Override
    public PricingVo getPricingById(Long id) {
        Pricing pricing = this.getById(id);
        if (pricing == null) {
            throw new BusinessException("定价不存在");
        }
        return convertToVo(pricing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deletePricing(Long id) {
        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeletePricings(List<Long> ids) {
        return this.removeByIds(ids);
    }

    @Override
    public List<PricingVo> getPricingList(PricingQo pricingQo, int pageNum, int pageSize) {
        Page<Pricing> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Pricing> wrapper = buildQueryWrapper(pricingQo);
        wrapper.orderByDesc(Pricing::getId);

        Page<Pricing> resultPage = this.page(page, wrapper);
        return resultPage.getRecords().stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    @Override
    public long countPricings(PricingQo pricingQo) {
        LambdaQueryWrapper<Pricing> wrapper = buildQueryWrapper(pricingQo);
        return this.count(wrapper);
    }

    @Override
    public PricingVo getPricingByModelName(String modelName) {
        if (!StringUtils.hasText(modelName)) {
            return null;
        }
        LambdaQueryWrapper<Pricing> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Pricing::getModelName, modelName);
        Pricing pricing = this.getOne(wrapper);
        return pricing != null ? convertToVo(pricing) : null;
    }

    @Override
    public List<Pricing> getPricingsByVendorId(Integer vendorId) {
        if (vendorId == null) {
            return List.of();
        }
        LambdaQueryWrapper<Pricing> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Pricing::getVendorId, vendorId);
        return this.list(wrapper);
    }

    @Override
    public List<Pricing> getPricingsByQuotaType(Integer quotaType) {
        if (quotaType == null) {
            return List.of();
        }
        LambdaQueryWrapper<Pricing> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Pricing::getQuotaType, quotaType);
        return this.list(wrapper);
    }

    @Override
    public List<PricingVo> searchPricings(String keyword, String modelName, Integer vendorId, Integer quotaType) {
        LambdaQueryWrapper<Pricing> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(modelName)) {
            wrapper.eq(Pricing::getModelName, modelName);
        }
        if (vendorId != null) {
            wrapper.eq(Pricing::getVendorId, vendorId);
        }
        if (quotaType != null) {
            wrapper.eq(Pricing::getQuotaType, quotaType);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Pricing::getModelName, keyword)
                           .or()
                           .like(Pricing::getDescription, keyword)
                           .or()
                           .like(Pricing::getTags, keyword));
        }

        wrapper.orderByDesc(Pricing::getId);
        List<Pricing> pricings = this.list(wrapper);
        return pricings.stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getModelNames(int offset, int limit) {
        return baseMapper.selectDistinctModelNames(offset, limit);
    }

    @Override
    public long countModelNames() {
        return baseMapper.countDistinctModelNames();
    }

    @Override
    public List<PricingVo> getAllEnabledPricings() {
        LambdaQueryWrapper<Pricing> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Pricing::getId);
        List<Pricing> pricings = this.list(wrapper);
        return pricings.stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    private LambdaQueryWrapper<Pricing> buildQueryWrapper(PricingQo pricingQo) {
        LambdaQueryWrapper<Pricing> wrapper = new LambdaQueryWrapper<>();

        if (pricingQo != null) {
            if (pricingQo.getId() != null) {
                wrapper.eq(Pricing::getId, pricingQo.getId());
            }
            if (StringUtils.hasText(pricingQo.getModelName())) {
                wrapper.eq(Pricing::getModelName, pricingQo.getModelName());
            }
            if (pricingQo.getVendorId() != null) {
                wrapper.eq(Pricing::getVendorId, pricingQo.getVendorId());
            }
            if (pricingQo.getQuotaType() != null) {
                wrapper.eq(Pricing::getQuotaType, pricingQo.getQuotaType());
            }
            if (StringUtils.hasText(pricingQo.getOwnerBy())) {
                wrapper.eq(Pricing::getOwnerBy, pricingQo.getOwnerBy());
            }
            if (StringUtils.hasText(pricingQo.getBillingMode())) {
                wrapper.eq(Pricing::getBillingMode, pricingQo.getBillingMode());
            }
        }

        return wrapper;
    }

    private PricingVo convertToVo(Pricing pricing) {
        PricingVo vo = new PricingVo();
        BeanUtils.copyProperties(pricing, vo);
        return vo;
    }
}

