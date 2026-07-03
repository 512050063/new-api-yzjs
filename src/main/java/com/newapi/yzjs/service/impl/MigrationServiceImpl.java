
package com.newapi.yzjs.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newapi.yzjs.entity.MigrationHistory;
import com.newapi.yzjs.entity.Model;
import com.newapi.yzjs.entity.Option;
import com.newapi.yzjs.entity.Pricing;
import com.newapi.yzjs.mapper.MigrationHistoryMapper;
import com.newapi.yzjs.service.IMigrationService;
import com.newapi.yzjs.service.IModelService;
import com.newapi.yzjs.service.IOptionService;
import com.newapi.yzjs.service.IPricingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MigrationServiceImpl implements IMigrationService {

    private static final String MIGRATION_TYPE_OPTIONS_TO_PRICING = "OPTIONS_TO_PRICING";
    private static final String SOURCE_TABLE_OPTIONS = "options";
    private static final String TARGET_TABLE_PRICING = "pricing";

    private final IPricingService pricingService;
    private final IOptionService optionService;
    private final IModelService modelService;
    private final MigrationHistoryMapper migrationHistoryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MigrationResult migrateFromOptions(boolean incremental) {
        MigrationResult result = new MigrationResult();
        String migratedBy = getCurrentUser();

        try {
            Map<String, Model> modelMetaMap = modelService.list().stream()
                    .filter(m -> m.getStatus() != null && m.getStatus() == 1)
                    .collect(Collectors.toMap(Model::getModelName, m -> m, (a, b) -> a));

            Map<String, BigDecimal> globalModelRatio = parseOptionToMap("ModelRatio");
            Map<String, BigDecimal> globalModelPrice = parseOptionToMap("ModelPrice");
            Map<String, BigDecimal> completionRatioMap = parseOptionToMap("CompletionRatio");
            Map<String, BigDecimal> cacheRatioMap = parseOptionToMap("CacheRatio");
            Map<String, BigDecimal> createCacheRatioMap = parseOptionToMap("CreateCacheRatio");
            Map<String, BigDecimal> imageRatioMap = parseOptionToMap("ImageRatio");
            Map<String, BigDecimal> audioRatioMap = parseOptionToMap("AudioRatio");
            Map<String, BigDecimal> audioCompletionRatioMap = parseOptionToMap("AudioCompletionRatio");

            Set<String> modelNames = new HashSet<>(modelMetaMap.keySet());
            modelNames.addAll(globalModelRatio.keySet());
            modelNames.addAll(globalModelPrice.keySet());

            for (String modelName : modelNames) {
                try {
                    migrateSingleModelInternal(modelName, modelMetaMap, globalModelRatio, globalModelPrice,
                            completionRatioMap, cacheRatioMap, createCacheRatioMap,
                            imageRatioMap, audioRatioMap, audioCompletionRatioMap,
                            incremental, migratedBy, result);
                } catch (Exception e) {
                    log.error("Migrate model failed: {}", modelName, e);
                    saveMigrationHistory(modelName, 0, e.getMessage(), null, migratedBy);
                    result.addFail(modelName);
                }
            }

            log.info("Migration completed, success: {}, fail: {}, skip: {}",
                    result.getSuccessCount(), result.getFailCount(), result.getSkipCount());

        } catch (Exception e) {
            log.error("Migration error", e);
            result.setErrorMessage(e.getMessage());
            throw e;
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MigrationResult migrateSingleModel(String modelName, boolean force) {
        MigrationResult result = new MigrationResult();
        String migratedBy = getCurrentUser();

        try {
            Map<String, Model> modelMetaMap = modelService.list().stream()
                    .filter(m -> m.getStatus() != null && m.getStatus() == 1)
                    .collect(Collectors.toMap(Model::getModelName, m -> m, (a, b) -> a));

            Map<String, BigDecimal> globalModelRatio = parseOptionToMap("ModelRatio");
            Map<String, BigDecimal> globalModelPrice = parseOptionToMap("ModelPrice");
            Map<String, BigDecimal> completionRatioMap = parseOptionToMap("CompletionRatio");
            Map<String, BigDecimal> cacheRatioMap = parseOptionToMap("CacheRatio");
            Map<String, BigDecimal> createCacheRatioMap = parseOptionToMap("CreateCacheRatio");
            Map<String, BigDecimal> imageRatioMap = parseOptionToMap("ImageRatio");
            Map<String, BigDecimal> audioRatioMap = parseOptionToMap("AudioRatio");
            Map<String, BigDecimal> audioCompletionRatioMap = parseOptionToMap("AudioCompletionRatio");

            migrateSingleModelInternal(modelName, modelMetaMap, globalModelRatio, globalModelPrice,
                    completionRatioMap, cacheRatioMap, createCacheRatioMap,
                    imageRatioMap, audioRatioMap, audioCompletionRatioMap,
                    !force, migratedBy, result);

        } catch (Exception e) {
            log.error("Migrate model failed: {}", modelName, e);
            saveMigrationHistory(modelName, 0, e.getMessage(), null, migratedBy);
            result.addFail(modelName);
            result.setErrorMessage(e.getMessage());
        }

        return result;
    }

    @Override
    public boolean validatePricingData() {
        List<Pricing> pricings = pricingService.list();
        boolean allValid = true;

        for (Pricing pricing : pricings) {
            if (!StringUtils.hasText(pricing.getModelName())) {
                log.warn("Pricing data invalid: modelName is empty, id={}", pricing.getId());
                allValid = false;
                continue;
            }
            if (pricing.getModelRatio() == null || pricing.getModelRatio().intValue() < 0) {
                log.warn("Pricing data invalid: modelRatio invalid, modelName={}", pricing.getModelName());
                allValid = false;
            }
        }

        return allValid;
    }

    @Override
    public Map<String, DataDiff> compareOptionAndPricing() {
        Map<String, DataDiff> diffMap = new HashMap<>();

        Map<String, BigDecimal> globalModelRatio = parseOptionToMap("ModelRatio");
        Map<String, BigDecimal> globalModelPrice = parseOptionToMap("ModelPrice");

        Set<String> allModelNames = new HashSet<>(globalModelRatio.keySet());
        allModelNames.addAll(globalModelPrice.keySet());

        List<Pricing> pricings = pricingService.list();
        Map<String, Pricing> pricingMap = new HashMap<>();
        for (Pricing p : pricings) {
            pricingMap.put(p.getModelName(), p);
            allModelNames.add(p.getModelName());
        }

        for (String modelName : allModelNames) {
            DataDiff diff = new DataDiff();
            diff.setModelName(modelName);
            diff.setExistsInOption(globalModelRatio.containsKey(modelName) || globalModelPrice.containsKey(modelName));
            diff.setExistsInPricing(pricingMap.containsKey(modelName));

            String optionData = buildOptionDataString(modelName, globalModelRatio, globalModelPrice);
            String pricingData = buildPricingDataString(pricingMap.get(modelName));

            diff.setOptionData(optionData);
            diff.setPricingData(pricingData);
            diff.setDataChanged(!Objects.equals(optionData, pricingData));

            diffMap.put(modelName, diff);
        }

        return diffMap;
    }

    @Override
    public List<MigrationHistory> getMigrationHistory(String migrationType) {
        LambdaQueryWrapper<MigrationHistory> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(migrationType)) {
            wrapper.eq(MigrationHistory::getMigrationType, migrationType);
        }
        wrapper.orderByDesc(MigrationHistory::getCreatedAt);
        return migrationHistoryMapper.selectList(wrapper);
    }

    @Override
    public List<MigrationHistory> getFailedMigrations(String migrationType) {
        return migrationHistoryMapper.selectFailedMigrations(migrationType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean rollbackMigration(Long migrationId) {
        MigrationHistory history = migrationHistoryMapper.selectById(migrationId);
        if (history == null || history.getStatus() != 1) {
            return false;
        }

        String modelName = history.getModelName();
        if (StringUtils.hasText(modelName)) {
            LambdaQueryWrapper<Pricing> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Pricing::getModelName, modelName);
            pricingService.remove(wrapper);
            log.info("Rollback migration: deleted model {} pricing config", modelName);
        }

        history.setStatus(2);
        migrationHistoryMapper.updateById(history);

        return true;
    }

    private void migrateSingleModelInternal(String modelName,
                                            Map<String, Model> modelMetaMap,
                                            Map<String, BigDecimal> globalModelRatio,
                                            Map<String, BigDecimal> globalModelPrice,
                                            Map<String, BigDecimal> completionRatioMap,
                                            Map<String, BigDecimal> cacheRatioMap,
                                            Map<String, BigDecimal> createCacheRatioMap,
                                            Map<String, BigDecimal> imageRatioMap,
                                            Map<String, BigDecimal> audioRatioMap,
                                            Map<String, BigDecimal> audioCompletionRatioMap,
                                            boolean incremental,
                                            String migratedBy,
                                            MigrationResult result) {
        LambdaQueryWrapper<Pricing> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(Pricing::getModelName, modelName);
        Pricing existingPricing = pricingService.getOne(checkWrapper);

        Pricing pricing = buildPricingFromOptions(modelName, modelMetaMap,
                globalModelRatio, globalModelPrice,
                completionRatioMap, cacheRatioMap, createCacheRatioMap,
                imageRatioMap, audioRatioMap, audioCompletionRatioMap);

        String dataHash = calculateDataHash(pricing);

        if (incremental && existingPricing != null) {
            List<MigrationHistory> latestHistory = migrationHistoryMapper.selectLatestMigrationByModelName(
                    modelName, MIGRATION_TYPE_OPTIONS_TO_PRICING);
            if (!latestHistory.isEmpty() && dataHash.equals(latestHistory.get(0).getDataHash())) {
                log.debug("Model {} data unchanged, skip migration", modelName);
                saveMigrationHistory(modelName, 2, "Data unchanged", dataHash, migratedBy);
                result.addSkip(modelName);
                return;
            }
        }

        if (!validatePricing(pricing)) {
            saveMigrationHistory(modelName, 0, "Data validation failed", dataHash, migratedBy);
            result.addFail(modelName);
            return;
        }

        if (existingPricing != null) {
            pricing.setId(existingPricing.getId());
            pricingService.updateById(pricing);
        } else {
            pricingService.save(pricing);
        }

        saveMigrationHistory(modelName, 1, null, dataHash, migratedBy);
        result.addSuccess(modelName);
        log.info("Successfully migrated model: {}", modelName);
    }

    private Pricing buildPricingFromOptions(String modelName,
                                            Map<String, Model> modelMetaMap,
                                            Map<String, BigDecimal> globalModelRatio,
                                            Map<String, BigDecimal> globalModelPrice,
                                            Map<String, BigDecimal> completionRatioMap,
                                            Map<String, BigDecimal> cacheRatioMap,
                                            Map<String, BigDecimal> createCacheRatioMap,
                                            Map<String, BigDecimal> imageRatioMap,
                                            Map<String, BigDecimal> audioRatioMap,
                                            Map<String, BigDecimal> audioCompletionRatioMap) {
        Pricing pricing = new Pricing();
        pricing.setModelName(modelName);

//        Model modelMeta = modelMetaMap.get(modelName);
//        if (modelMeta != null) {
//            pricing.setDescription(modelMeta.getDescription());
//            pricing.setIcon(modelMeta.getIcon());
//            pricing.setTagName(modelMeta.getTags());
//            pricing.setVendorId(modelMeta.getVendorId());
//        }

        pricing.setModelRatio(globalModelRatio.getOrDefault(modelName, BigDecimal.ONE));
        pricing.setModelPrice(globalModelPrice.getOrDefault(modelName, BigDecimal.ONE));
        pricing.setCompletionRatio(completionRatioMap.getOrDefault(modelName, BigDecimal.ONE));
        pricing.setCacheRatio(cacheRatioMap.getOrDefault(modelName, BigDecimal.ONE));
        pricing.setCreateCacheRatio(createCacheRatioMap.getOrDefault(modelName, BigDecimal.ONE));
        pricing.setImageRatio(imageRatioMap.getOrDefault(modelName, BigDecimal.ONE));
        pricing.setAudioRatio(audioRatioMap.getOrDefault(modelName, BigDecimal.ONE));
        pricing.setAudioCompletionRatio(audioCompletionRatioMap.getOrDefault(modelName, BigDecimal.ONE));

        pricing.setBillingMode(optionService.getOptionValue("BillingMode"));
        pricing.setBillingExpr(optionService.getOptionValue("BillingExpr"));

        return pricing;
    }

    private boolean validatePricing(Pricing pricing) {
        if (!StringUtils.hasText(pricing.getModelName())) {
            return false;
        }
        if (pricing.getModelRatio() == null || pricing.getModelRatio().intValue() < 0) {
            return false;
        }
        if (pricing.getModelPrice() == null || pricing.getModelPrice().intValue()  < 0) {
            return false;
        }
        return true;
    }

    private String calculateDataHash(Pricing pricing) {
        StringBuilder sb = new StringBuilder();
        sb.append(pricing.getModelName()).append("|");
        sb.append(pricing.getModelRatio()).append("|");
        sb.append(pricing.getModelPrice()).append("|");
        sb.append(pricing.getCompletionRatio()).append("|");
        sb.append(pricing.getCacheRatio()).append("|");
        sb.append(pricing.getCreateCacheRatio()).append("|");
        sb.append(pricing.getImageRatio()).append("|");
        sb.append(pricing.getAudioRatio()).append("|");
        sb.append(pricing.getAudioCompletionRatio()).append("|");
        sb.append(pricing.getBillingMode()).append("|");
        sb.append(pricing.getBillingExpr());
        return DigestUtils.md5DigestAsHex(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    private Map<String, BigDecimal> parseOptionToMap(String optionKey) {
        try {
            String value = optionService.getOptionValue(optionKey, "{}");
            return JSON.parseObject(value, new com.alibaba.fastjson2.TypeReference<Map<String, BigDecimal>>() {});
        } catch (Exception e) {
            log.warn("Parse option failed: {}", optionKey, e);
            return new HashMap<>();
        }
    }

    private String buildOptionDataString(String modelName,
                                         Map<String, BigDecimal> globalModelRatio,
                                         Map<String, BigDecimal> globalModelPrice) {
        return String.format("ratio=%s|price=%s",
                globalModelRatio.getOrDefault(modelName, BigDecimal.ONE),
                globalModelPrice.getOrDefault(modelName, BigDecimal.ONE));
    }

    private String buildPricingDataString(Pricing pricing) {
        if (pricing == null) {
            return null;
        }
        return String.format("ratio=%s|price=%s",
                pricing.getModelRatio(),
                pricing.getModelPrice());
    }

    private void saveMigrationHistory(String modelName, Integer status, String errorMessage,
                                      String dataHash, String migratedBy) {
        MigrationHistory history = new MigrationHistory();
        history.setMigrationType(MIGRATION_TYPE_OPTIONS_TO_PRICING);
        history.setModelName(modelName);
        history.setSourceTable(SOURCE_TABLE_OPTIONS);
        history.setTargetTable(TARGET_TABLE_PRICING);
        history.setStatus(status);
        history.setErrorMessage(errorMessage);
        history.setDataHash(dataHash);
        history.setMigratedBy(migratedBy);
        history.setCreatedAt(System.currentTimeMillis());
        history.setUpdatedAt(System.currentTimeMillis());
        migrationHistoryMapper.insert(history);
    }

    private String getCurrentUser() {
        try {
            var authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null) {
                Object principal = authentication.getPrincipal();
                if (principal != null && !(principal instanceof String && "anonymousUser".equals(principal))) {
                    return principal.toString();
                }
            }
        } catch (Exception e) {
            log.warn("Get current user failed", e);
        }
        return "system";
    }
}
