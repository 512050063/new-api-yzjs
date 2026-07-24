
package com.newapi.yzjs.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.service.*;
import com.newapi.yzjs.entity.*;
import com.newapi.yzjs.entity.dto.PricingDto;
import com.newapi.yzjs.entity.qo.PricingQo;
import com.newapi.yzjs.entity.vo.*;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.mapper.PricingMapper;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PricingServiceImpl extends ServiceImpl<PricingMapper, Pricing> implements IPricingService {


    @Autowired
    private IOptionService optionService;

    @Autowired
    private ISuppliersPricingService suppliersPricingService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PricingVo createPricing(PricingDto pricingDto) {
        if (!StringUtils.hasText(pricingDto.getModelName())) {
            throw new BusinessException("模型名称不能为空");
        }

        // 检查是否已存在相同模型名称的定价
        LambdaQueryWrapper<Pricing> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(Pricing::getModelName, pricingDto.getModelName());
        Pricing existingPricing = this.getOne(checkWrapper);
        if (existingPricing != null) {
            throw new BusinessException("该模型名称已存在定价配置");
        }

        Pricing pricing = new Pricing();
        org.springframework.beans.BeanUtils.copyProperties(pricingDto, pricing);

        // 设置默认值
        if (pricing.getModelRatio() == null) {
            pricing.setModelRatio(BigDecimal.ONE);
        }
        if (pricing.getQuotaType() == null) {
            pricing.setQuotaType(0);
        }

        // 设置时间戳
        Date now = new Date();
        pricing.setCreatedAt(now);
        pricing.setUpdatedAt(now);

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

        // 如果要更新模型名称，需要检查是否冲突
        if (StringUtils.hasText(pricingDto.getModelName()) && !pricingDto.getModelName().equals(pricing.getModelName())) {
            LambdaQueryWrapper<Pricing> checkWrapper = new LambdaQueryWrapper<>();
            checkWrapper.eq(Pricing::getModelName, pricingDto.getModelName());
            checkWrapper.ne(Pricing::getId, pricingDto.getId());
            Pricing existingPricing = this.getOne(checkWrapper);
            if (existingPricing != null) {
                throw new BusinessException("该模型名称已被其他定价配置使用");
            }
        }

        LambdaUpdateWrapper<Pricing> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Pricing::getId, pricingDto.getId());

        if (pricingDto.getModelName() != null) {
            updateWrapper.set(Pricing::getModelName, pricingDto.getModelName());
        }
        if (pricingDto.getDescription() != null) {
            updateWrapper.set(Pricing::getDescription, pricingDto.getDescription());
        }
        if (pricingDto.getIcon() != null) {
            updateWrapper.set(Pricing::getIcon, pricingDto.getIcon());
        }
        if (pricingDto.getTagName() != null) {
            updateWrapper.set(Pricing::getTagName, pricingDto.getTagName());
        }
        if (pricingDto.getSuppliersName() != null) {
            updateWrapper.set(Pricing::getSuppliersName, pricingDto.getSuppliersName());
        }
        if (pricingDto.getQuotaType() != null) {
            updateWrapper.set(Pricing::getQuotaType, pricingDto.getQuotaType());
        }
        if (pricingDto.getModelRatio() != null) {
            updateWrapper.set(Pricing::getModelRatio, pricingDto.getModelRatio());
        }
        if (pricingDto.getModelPrice() != null) {
            updateWrapper.set(Pricing::getModelPrice, pricingDto.getModelPrice());
        }
        if (pricingDto.getBillingMode() != null) {
            updateWrapper.set(Pricing::getBillingMode, pricingDto.getBillingMode());
        }

        updateWrapper.set(Pricing::getCompletionRatio, pricingDto.getCompletionRatio());
        updateWrapper.set(Pricing::getCacheRatio, pricingDto.getCacheRatio());
        updateWrapper.set(Pricing::getCreateCacheRatio, pricingDto.getCreateCacheRatio());
        updateWrapper.set(Pricing::getImageRatio, pricingDto.getImageRatio());
        updateWrapper.set(Pricing::getAudioRatio, pricingDto.getAudioRatio());
        updateWrapper.set(Pricing::getAudioCompletionRatio, pricingDto.getAudioCompletionRatio());

        updateWrapper.set(Pricing::getUpdatedAt, new Date());

        this.update(updateWrapper);

        Pricing updatedPricing = this.getById(pricingDto.getId());
        return convertToVo(updatedPricing);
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
    public List<PricingVo> searchPricings(String keyword, String modelName, String tagName, String suppliersName, Integer quotaType) {
        LambdaQueryWrapper<Pricing> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(modelName)) {
            wrapper.eq(Pricing::getModelName, modelName);
        }
        if (StringUtils.hasText(tagName)) {
            wrapper.eq(Pricing::getTagName, tagName);
        }
        if (StringUtils.hasText(suppliersName)) {
            wrapper.eq(Pricing::getSuppliersName, suppliersName);
        }
        if (quotaType != null) {
            wrapper.eq(Pricing::getQuotaType, quotaType);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Pricing::getModelName, keyword)
                           .or()
                           .like(Pricing::getDescription, keyword)
                           .or()
                           .like(Pricing::getTagName, keyword)
                           .or()
                           .like(Pricing::getSuppliersName, keyword));
        }

        wrapper.orderByDesc(Pricing::getId);
        List<Pricing> pricings = this.list(wrapper);
        return pricings.stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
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



    @Override
    public Map<String, Double> getGroupRatio(String userGroup) {
        String groupRatioStr = optionService.getOptionValue("GroupRatio", "{\"default\":1.0}");
        try {
            Map<String, Double> groupRatio = JSON.parseObject(groupRatioStr, new com.alibaba.fastjson2.TypeReference<Map<String, Double>>() {});
            if (groupRatio == null || groupRatio.isEmpty()) {
                groupRatio = defaultGroupRatio();
            }
            
            String groupGroupRatioStr = optionService.getOptionValue("GroupGroupRatio", "{}");
            Map<String, Map<String, Double>> groupGroupRatio = JSON.parseObject(groupGroupRatioStr, new com.alibaba.fastjson2.TypeReference<Map<String, Map<String, Double>>>() {});
            if (groupGroupRatio == null) {
                groupGroupRatio = Collections.emptyMap();
            }
            
            if (StringUtils.hasText(userGroup) && groupGroupRatio.containsKey(userGroup)) {
                Map<String, Double> userGroupRatio = groupGroupRatio.get(userGroup);
                if (userGroupRatio != null) {
                    for (Map.Entry<String, Double> entry : userGroupRatio.entrySet()) {
                        groupRatio.put(entry.getKey(), entry.getValue());
                    }
                }
            }
            
            return groupRatio;
        } catch (Exception e) {
            log.error("解析分组比例失败", e);
            return defaultGroupRatio();
        }
    }




    private Map<String, Double> defaultGroupRatio() {
        Map<String, Double> defaultRatio = new LinkedHashMap<>();
        defaultRatio.put("default", 1.0);
        return defaultRatio;
    }



    private LambdaQueryWrapper<Pricing> buildQueryWrapper(PricingQo pricingQo) {
        LambdaQueryWrapper<Pricing> wrapper = new LambdaQueryWrapper<>();

        if (pricingQo != null) {
            if (pricingQo.getId() != null) {
                wrapper.eq(Pricing::getId, pricingQo.getId());
            }
            if (StringUtils.hasText(pricingQo.getModelName())) {
                wrapper.like(Pricing::getModelName, pricingQo.getModelName());
            }
            if (StringUtils.hasText(pricingQo.getTagName())) {
                wrapper.eq(Pricing::getTagName, pricingQo.getTagName());
            }
            if (StringUtils.hasText(pricingQo.getSuppliersName())) {
                wrapper.eq(Pricing::getSuppliersName, pricingQo.getSuppliersName());
            }
            if (StringUtils.hasText(pricingQo.getGroups())) {
                wrapper.eq(Pricing::getGroups, pricingQo.getGroups());
            }
            if (pricingQo.getQuotaType() != null) {
                wrapper.eq(Pricing::getQuotaType, pricingQo.getQuotaType());
            }
            if (StringUtils.hasText(pricingQo.getBillingMode())) {
                wrapper.eq(Pricing::getBillingMode, pricingQo.getBillingMode());
            }
        }

        return wrapper;
    }

    @Override
    public Page<PricingVo> getPricingPage(PricingQo pricingQo, int pageNum, int pageSize) {
        LambdaQueryWrapper<Pricing> queryWrapper = buildQueryWrapper(pricingQo);
        queryWrapper.orderByDesc(Pricing::getId);

        Page<Pricing> page = new Page<>(pageNum, pageSize);
        IPage<Pricing> pricingPage = page(page, queryWrapper);
        
        Page<PricingVo> resultPage = new Page<>(pricingPage.getCurrent(), pricingPage.getSize(), pricingPage.getTotal());
        resultPage.setRecords(pricingPage.getRecords().stream().map(this::convertToVo).collect(Collectors.toList()));
        return resultPage;
    }

    @Override
    public PricingCompareVo comparePricing(Long id) {
        Pricing pricing = this.getById(id);
        if (pricing == null) {
            throw new BusinessException("定价不存在");
        }

        PricingVo pricingVo = convertToVo(pricing);

        LambdaQueryWrapper<SuppliersPricing> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SuppliersPricing::getModelName, pricing.getModelName());
        List<SuppliersPricing> suppliersPricingList = suppliersPricingService.list(wrapper);

        List<SuppliersPricingVo> suppliersPricingVoList = suppliersPricingList.stream()
                .map(this::convertToSuppliersPricingVo)
                .collect(Collectors.toList());

        PricingCompareVo compareVo = new PricingCompareVo();
        compareVo.setPricing(pricingVo);
        compareVo.setSuppliersPricingList(suppliersPricingVoList);

        return compareVo;
    }

    private SuppliersPricingVo convertToSuppliersPricingVo(SuppliersPricing suppliersPricing) {
        SuppliersPricingVo vo = new SuppliersPricingVo();
        org.springframework.beans.BeanUtils.copyProperties(suppliersPricing, vo);
        return vo;
    }

    private PricingVo convertToVo(Pricing pricing) {
        PricingVo vo = new PricingVo();
        org.springframework.beans.BeanUtils.copyProperties(pricing, vo);
        // 额外处理一些字段
        if (vo.getEnableGroups() == null || vo.getEnableGroups().isEmpty()) {
            vo.setEnableGroups(java.util.Collections.singletonList("all"));
        }
        if (vo.getSupportedEndpointTypes() == null || vo.getSupportedEndpointTypes().isEmpty()) {
            vo.setSupportedEndpointTypes(java.util.Collections.singletonList("chat/completions"));
        }
        return vo;
    }
}
