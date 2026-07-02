
package com.newapi.yzjs.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
        if (pricing.getCompletionRatio() == null) {
            pricing.setCompletionRatio(BigDecimal.ONE);
        }
        if (pricing.getCacheRatio() == null) {
            pricing.setCacheRatio(BigDecimal.ONE);
        }
        if (pricing.getCreateCacheRatio() == null) {
            pricing.setCreateCacheRatio(BigDecimal.ONE);
        }
        if (pricing.getImageRatio() == null) {
            pricing.setImageRatio(BigDecimal.ONE);
        }
        if (pricing.getAudioRatio() == null) {
            pricing.setAudioRatio(BigDecimal.ONE);
        }
        if (pricing.getAudioCompletionRatio() == null) {
            pricing.setAudioCompletionRatio(BigDecimal.ONE);
        }
        if (pricing.getQuotaType() == null) {
            pricing.setQuotaType(0);
        }

        // 设置时间戳
        long now = System.currentTimeMillis() / 1000;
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

        org.springframework.beans.BeanUtils.copyProperties(pricingDto, pricing, "id", "createdAt", "updatedAt");
        
        // 更新时间戳
        pricing.setUpdatedAt(System.currentTimeMillis() / 1000);
        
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

        Map<String, UsableGroupVo> usableGroup = getUserUsableGroups(userGroup);
        Map<String, Double> groupRatio = getGroupRatio(userGroup);
        List<PricingVendorVo> vendors = getVendors();
        Map<String, String> supportedEndpoint = getSupportedEndpoint();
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
    public List<PricingVo> filterPricingByUsableGroups(List<PricingVo> pricings, Map<String, UsableGroupVo> usableGroup) {
        if (pricings == null || pricings.isEmpty()) {
            return pricings;
        }
        if (usableGroup == null || usableGroup.isEmpty()) {
            // 如果没有可用分组，只返回支持"all"分组的模型
            return pricings.stream().filter(pricing -> {
                List<String> enableGroups = pricing.getEnableGroups();
                return enableGroups != null && enableGroups.contains("all");
            }).collect(Collectors.toList());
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

    @Override
    public Map<String, UsableGroupVo> getUserUsableGroups(String userGroup) {
        String usableGroupsStr = optionService.getOptionValue("UserUsableGroups", "{\"default\":\"默认分组\"}");
        Map<String, Double> groupRatio = getGroupRatio(userGroup);
        
        try {
            Map<String, String> usableGroupsDesc = JSON.parseObject(usableGroupsStr, new com.alibaba.fastjson2.TypeReference<Map<String, String>>() {});
            if (usableGroupsDesc == null || usableGroupsDesc.isEmpty()) {
                usableGroupsDesc = defaultUserUsableGroupDesc();
            }
            Map<String, UsableGroupVo> usableGroups = new HashMap<>();
            
            for (Map.Entry<String, String> entry : usableGroupsDesc.entrySet()) {
                String groupName = entry.getKey();
                String desc = entry.getValue();
                Double ratio = groupRatio.getOrDefault(groupName, 1.0);
                usableGroups.put(groupName, new UsableGroupVo(desc, ratio));
            }
            
            if (StringUtils.hasText(userGroup) && !usableGroups.containsKey(userGroup)) {
                Double ratio = groupRatio.getOrDefault(userGroup, 1.0);
                usableGroups.put(userGroup, new UsableGroupVo(userGroup, ratio));
            }
            
            return usableGroups;
        } catch (Exception e) {
            log.error("解析可用分组失败", e);
            Map<String, UsableGroupVo> defaultGroups = new HashMap<>();
            defaultGroups.put("default", new UsableGroupVo("默认分组", 1.0));
            return defaultGroups;
        }
    }

    @Override
    public Map<String, String> getSupportedEndpoint() {
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("chat/completions", "/v1/chat/completions");
        endpoints.put("completions", "/v1/completions");
        endpoints.put("embeddings", "/v1/embeddings");
        endpoints.put("images/generations", "/v1/images/generations");
        
        try {
            List<Model> models = modelService.list();
            for (Model model : models) {
                if (StringUtils.hasText(model.getEndpoints())) {
                    try {
                        Map<String, Object> customEndpoints = JSON.parseObject(model.getEndpoints(), new com.alibaba.fastjson2.TypeReference<Map<String, Object>>() {});
                        for (Map.Entry<String, Object> entry : customEndpoints.entrySet()) {
                            String key = entry.getKey();
                            Object value = entry.getValue();
                            if (value instanceof String) {
                                endpoints.put(key, (String) value);
                            } else if (value instanceof Map) {
                                @SuppressWarnings("unchecked")
                                Map<String, Object> endpointMap = (Map<String, Object>) value;
                                String path = (String) endpointMap.getOrDefault("path", "");
                                endpoints.put(key, path);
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
            List<String> autoGroups = JSON.parseObject(autoGroupsStr, new com.alibaba.fastjson2.TypeReference<List<String>>() {});
            if (autoGroups == null || autoGroups.isEmpty()) {
                return defaultAutoGroups();
            }
            return autoGroups;
        } catch (Exception e) {
            log.error("解析自动分组失败", e);
            return defaultAutoGroups();
        }
    }

    private Map<String, Double> defaultGroupRatio() {
        Map<String, Double> defaultRatio = new LinkedHashMap<>();
        defaultRatio.put("default", 1.0);
        return defaultRatio;
    }

    private Map<String, String> defaultUserUsableGroupDesc() {
        Map<String, String> defaultGroups = new LinkedHashMap<>();
        defaultGroups.put("default", "\u9ed8\u8ba4\u5206\u7ec4");
        return defaultGroups;
    }

    private Map<String, UsableGroupVo> defaultUsableGroups() {
        Map<String, UsableGroupVo> defaultGroups = new LinkedHashMap<>();
        defaultGroups.put("default", new UsableGroupVo("\u9ed8\u8ba4\u5206\u7ec4", 1.0));
        return defaultGroups;
    }

    private List<String> defaultAutoGroups() {
        return List.of("default");
    }

    private List<PricingVo> buildPricingList() {
        List<Pricing> pricings = this.list();
        List<Model> enabledModels = getEnabledModelMetadata();
        if (!enabledModels.isEmpty()) {
            return buildPricingListFromEnabledModels(enabledModels, pricings);
        }

        // 没有模型管理数据时，保留历史 pricing 表展示能力，避免空库初始化阶段无数据。
        if (pricings != null && !pricings.isEmpty()) {
            return buildPricingListFromPricingRows(pricings);
        }

        // 如果 pricing 表没有数据，回退到从 ability 和 model 构建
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
            List<String> enableGroups = new ArrayList<>(groups);
            // 确保包含"all"分组，让未登录用户也能看到
            if (!enableGroups.contains("all")) {
                enableGroups.add("all");
            }
            pricingVo.setEnableGroups(enableGroups);
            pricingVo.setSupportedEndpointTypes(List.of("chat/completions"));
            pricingVo.setQuotaType(0);
            pricingVo.setModelRatio(BigDecimal.ONE);
            pricingVo.setCompletionRatio(BigDecimal.ONE);
            pricingVo.setCacheRatio(BigDecimal.ONE);
            pricingVo.setCreateCacheRatio(BigDecimal.ONE);
            pricingVo.setImageRatio(BigDecimal.ONE);
            pricingVo.setAudioRatio(BigDecimal.ONE);
            pricingVo.setAudioCompletionRatio(BigDecimal.ONE);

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
            for (PricingVo vo : pricingList) {
                vo.setPricingVersion("a42d372ccf0b5dd13ecf71203521f9d2");
            }
        }

        return pricingList;
    }

    private List<Model> getEnabledModelMetadata() {
        List<Model> models = modelService.list();
        if (models == null || models.isEmpty()) {
            return List.of();
        }
        return models.stream()
                .filter(model -> model.getStatus() != null && model.getStatus() == 1)
                .filter(model -> StringUtils.hasText(model.getModelName()))
                .collect(Collectors.toList());
    }

    private List<PricingVo> buildPricingListFromEnabledModels(List<Model> enabledModels, List<Pricing> pricings) {
        Map<String, Pricing> pricingMap = Optional.ofNullable(pricings).orElseGet(List::of).stream()
                .filter(pricing -> StringUtils.hasText(pricing.getModelName()))
                .collect(Collectors.toMap(Pricing::getModelName, pricing -> pricing, (first, second) -> first));
        Map<Long, Vendor> vendorMap = getVendorMap();

        List<PricingVo> pricingList = new ArrayList<>();
        for (Model modelMeta : enabledModels) {
            Pricing pricing = pricingMap.get(modelMeta.getModelName());
            PricingVo vo = pricing != null ? convertToVo(pricing) : new PricingVo();
            vo.setModelName(modelMeta.getModelName());
            applyModelMetadata(vo, modelMeta);
            applyPricingDefaults(vo);
            applyVendorMetadata(vo, vendorMap);
            pricingList.add(vo);
        }
        return pricingList;
    }

    private List<PricingVo> buildPricingListFromPricingRows(List<Pricing> pricings) {
        Map<Long, Vendor> vendorMap = getVendorMap();
        return pricings.stream()
                .map(this::convertToVo)
                .peek(vo -> {
                    applyPricingDefaults(vo);
                    applyVendorMetadata(vo, vendorMap);
                })
                .collect(Collectors.toList());
    }

    private Map<Long, Vendor> getVendorMap() {
        List<Vendor> vendors = vendorService.list();
        if (vendors == null || vendors.isEmpty()) {
            return Collections.emptyMap();
        }
        return vendors.stream()
                .filter(vendor -> vendor.getId() != null)
                .collect(Collectors.toMap(Vendor::getId, vendor -> vendor, (first, second) -> first));
    }

    private void applyModelMetadata(PricingVo vo, Model modelMeta) {
        if (!StringUtils.hasText(vo.getDescription())) {
            vo.setDescription(modelMeta.getDescription());
        }
        if (!StringUtils.hasText(vo.getIcon())) {
            vo.setIcon(modelMeta.getIcon());
        }
        if (!StringUtils.hasText(vo.getTags())) {
            vo.setTags(modelMeta.getTags());
        }
        if (modelMeta.getVendorId() != null) {
            vo.setVendorId(modelMeta.getVendorId());
        }
    }

    private void applyPricingDefaults(PricingVo vo) {
        if (vo.getQuotaType() == null) {
            vo.setQuotaType(0);
        }
        if (vo.getModelRatio() == null) {
            vo.setModelRatio(BigDecimal.ONE);
        }
        if (vo.getModelPrice() == null) {
            vo.setModelPrice(BigDecimal.ZERO);
        }
        if (vo.getCompletionRatio() == null) {
            vo.setCompletionRatio(BigDecimal.ONE);
        }
        if (vo.getCacheRatio() == null) {
            vo.setCacheRatio(BigDecimal.ONE);
        }
        if (vo.getCreateCacheRatio() == null) {
            vo.setCreateCacheRatio(BigDecimal.ONE);
        }
        if (vo.getImageRatio() == null) {
            vo.setImageRatio(BigDecimal.ONE);
        }
        if (vo.getAudioRatio() == null) {
            vo.setAudioRatio(BigDecimal.ONE);
        }
        if (vo.getAudioCompletionRatio() == null) {
            vo.setAudioCompletionRatio(BigDecimal.ONE);
        }
        if (vo.getEnableGroups() == null || vo.getEnableGroups().isEmpty()) {
            vo.setEnableGroups(List.of("all"));
        }
        if (vo.getSupportedEndpointTypes() == null || vo.getSupportedEndpointTypes().isEmpty()) {
            vo.setSupportedEndpointTypes(List.of("chat/completions"));
        }
        vo.setPricingVersion("a42d372ccf0b5dd13ecf71203521f9d2");
    }

    private void applyVendorMetadata(PricingVo vo, Map<Long, Vendor> vendorMap) {
        if (vo.getVendorId() == null) {
            return;
        }
        Vendor vendor = vendorMap.get(vo.getVendorId().longValue());
        if (vendor == null) {
            return;
        }
        vo.setVendorName(vendor.getName());
        vo.setVendorIcon(vendor.getIcon());
        vo.setVendorDescription(vendor.getDescription());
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
