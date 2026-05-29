
package com.newapi.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.entity.*;
import com.newapi.entity.dto.PricingDto;
import com.newapi.entity.qo.PricingQo;
import com.newapi.entity.vo.*;
import com.newapi.exception.BusinessException;
import com.newapi.mapper.PricingMapper;
import com.newapi.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PricingServiceImpl extends ServiceImpl<PricingMapper, Pricing> implements IPricingService {

    @Autowired
    private IAbilityService abilityService;

    @Autowired
    private IModelService modelService;

    @Autowired
    private IVendorService vendorService;

    @Autowired
    private IOptionService optionService;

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

    @Override
    public PricingResponse getPricingResponse(String userGroup) {
        PricingResponse response = new PricingResponse();
        response.setSuccess(true);
        response.setPricingVersion("a42d372ccf0b5dd13ecf71203521f9d2");

        Map<String, String> usableGroup = getUserUsableGroups(userGroup);
        Map<String, Double> groupRatio = getGroupRatio(userGroup);
        List<PricingVendorVo> vendors = getVendors();
        Map<String, EndpointInfo> supportedEndpoint = getSupportedEndpoint();
        List<String> autoGroups = getAutoGroups(userGroup);

        List<PricingVo> pricings = buildPricingList();
        pricings = filterPricingByUsableGroups(pricings, usableGroup);

        for (Map.Entry<String, Double> entry : new HashMap<>(groupRatio).entrySet()) {
            if (!usableGroup.containsKey(entry.getKey())) {
                groupRatio.remove(entry.getKey());
            }
        }

        response.setData(pricings);
        response.setVendors(vendors);
        response.setGroupRatio(groupRatio);
        response.setUsableGroup(usableGroup);
        response.setSupportedEndpoint(supportedEndpoint);
        response.setAutoGroups(autoGroups);

        return response;
    }

    @Override
    public List<PricingVo> filterPricingByUsableGroups(List<PricingVo> pricings, Map<String, String> usableGroup) {
        if (pricings == null || pricings.isEmpty()) {
            return pricings;
        }
        if (usableGroup == null || usableGroup.isEmpty()) {
            return List.of();
        }

        return pricings.stream().filter(pricing -> {
            List<String> enableGroups = pricing.getEnableGroups();
            if (enableGroups == null || enableGroups.isEmpty()) {
                return false;
            }
            if (enableGroups.contains("all")) {
                return true;
            }
            for (String group : enableGroups) {
                if (usableGroup.containsKey(group)) {
                    return true;
                }
            }
            return false;
        }).collect(Collectors.toList());
    }

    @Override
    public List<PricingVendorVo> getVendors() {
        List<Vendor> vendors = vendorService.list();
        return vendors.stream().map(vendor -> {
            PricingVendorVo vo = new PricingVendorVo();
            vo.setId(vendor.getId() != null ? vendor.getId().intValue() : null);
            vo.setName(vendor.getName());
            vo.setDescription(vendor.getDescription());
            vo.setIcon(vendor.getIcon());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public Map<String, Double> getGroupRatio(String userGroup) {
        String groupRatioStr = optionService.getOptionValue("GroupRatio", "{\"default\":1.0}");
        try {
            Map<String, Double> groupRatio = JSON.parseObject(groupRatioStr, new TypeReference<Map<String, Double>>() {});
            
            String groupGroupRatioStr = optionService.getOptionValue("GroupGroupRatio", "{}");
            Map<String, Map<String, Double>> groupGroupRatio = JSON.parseObject(groupGroupRatioStr, new TypeReference<Map<String, Map<String, Double>>>() {});
            
            if (StringUtils.hasText(userGroup) && groupGroupRatio.containsKey(userGroup)) {
                Map<String, Double> userGroupRatio = groupGroupRatio.get(userGroup);
                for (Map.Entry<String, Double> entry : userGroupRatio.entrySet()) {
                    groupRatio.put(entry.getKey(), entry.getValue());
                }
            }
            
            return groupRatio;
        } catch (Exception e) {
            log.error("解析分组比例失败", e);
            Map<String, Double> defaultRatio = new HashMap<>();
            defaultRatio.put("default", 1.0);
            return defaultRatio;
        }
    }

    @Override
    public Map<String, String> getUserUsableGroups(String userGroup) {
        String usableGroupsStr = optionService.getOptionValue("UserUsableGroups", "{\"default\":\"默认分组\"}");
        try {
            Map<String, String> usableGroups = JSON.parseObject(usableGroupsStr, new TypeReference<Map<String, String>>() {});
            
            if (StringUtils.hasText(userGroup)) {
                usableGroups.put(userGroup, userGroup);
            }
            
            return usableGroups;
        } catch (Exception e) {
            log.error("解析可用分组失败", e);
            Map<String, String> defaultGroups = new HashMap<>();
            defaultGroups.put("default", "默认分组");
            return defaultGroups;
        }
    }

    @Override
    public Map<String, EndpointInfo> getSupportedEndpoint() {
        Map<String, EndpointInfo> endpoints = new HashMap<>();
        endpoints.put("chat/completions", new EndpointInfo("/v1/chat/completions", "POST"));
        endpoints.put("completions", new EndpointInfo("/v1/completions", "POST"));
        endpoints.put("embeddings", new EndpointInfo("/v1/embeddings", "POST"));
        endpoints.put("images/generations", new EndpointInfo("/v1/images/generations", "POST"));
        
        try {
            List<Model> models = modelService.list();
            for (Model model : models) {
                if (StringUtils.hasText(model.getEndpoints())) {
                    try {
                        Map<String, Object> customEndpoints = JSON.parseObject(model.getEndpoints(), new TypeReference<Map<String, Object>>() {});
                        for (Map.Entry<String, Object> entry : customEndpoints.entrySet()) {
                            String key = entry.getKey();
                            Object value = entry.getValue();
                            if (value instanceof String) {
                                endpoints.put(key, new EndpointInfo((String) value, "POST"));
                            } else if (value instanceof Map) {
                                @SuppressWarnings("unchecked")
                                Map<String, Object> endpointMap = (Map<String, Object>) value;
                                String path = (String) endpointMap.getOrDefault("path", "");
                                String method = (String) endpointMap.getOrDefault("method", "POST");
                                endpoints.put(key, new EndpointInfo(path, method.toUpperCase()));
                            }
                        }
                    } catch (Exception e) {
                        log.warn("解析模型端点失败: {}", model.getModelName(), e);
                    }
                }
            }
        } catch (Exception e) {
            log.error("获取支持的端点失败", e);
        }
        
        return endpoints;
    }

    @Override
    public List<String> getAutoGroups(String userGroup) {
        String autoGroupsStr = optionService.getOptionValue("AutoGroups", "[\"default\"]");
        try {
            return JSON.parseObject(autoGroupsStr, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            log.error("解析自动分组失败", e);
            return List.of("default");
        }
    }

    private List<PricingVo> buildPricingList() {
        List<Ability> enabledAbilities = abilityService.getEnabledAbilities();
        if (enabledAbilities == null || enabledAbilities.isEmpty()) {
            return List.of();
        }

        Map<String, Set<String>> modelGroupsMap = new HashMap<>();
        for (Ability ability : enabledAbilities) {
            String model = ability.getModel();
            String group = ability.getGroup();
            modelGroupsMap.computeIfAbsent(model, k -> new HashSet<>()).add(group);
        }

        List<Model> models = modelService.list();
        Map<String, Model> modelMetaMap = new HashMap<>();
        for (Model model : models) {
            if (model.getStatus() != null && model.getStatus() == 1) {
                modelMetaMap.put(model.getModelName(), model);
            }
        }

        List<PricingVo> pricingList = new ArrayList<>();
        for (Map.Entry<String, Set<String>> entry : modelGroupsMap.entrySet()) {
            String modelName = entry.getKey();
            Set<String> groups = entry.getValue();

            PricingVo pricingVo = new PricingVo();
            pricingVo.setModelName(modelName);
            pricingVo.setEnableGroups(new ArrayList<>(groups));
            pricingVo.setSupportedEndpointTypes(List.of("chat/completions"));
            pricingVo.setQuotaType(0);
            pricingVo.setModelRatio(1.0);
            pricingVo.setCompletionRatio(1.0);

            Model modelMeta = modelMetaMap.get(modelName);
            if (modelMeta != null) {
                pricingVo.setDescription(modelMeta.getDescription());
                pricingVo.setIcon(modelMeta.getIcon());
                pricingVo.setTags(modelMeta.getTags());
                pricingVo.setVendorId(modelMeta.getVendorId());
            }

            pricingList.add(pricingVo);
        }

        if (!pricingList.isEmpty()) {
            pricingList.get(0).setPricingVersion("a42d372ccf0b5dd13ecf71203521f9d2");
        }

        return pricingList;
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


