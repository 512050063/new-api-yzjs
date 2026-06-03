
package com.newapi.service;

import com.alibaba.fastjson2.JSON;
import com.newapi.entity.MigrationHistory;
import com.newapi.entity.Model;
import com.newapi.entity.Pricing;
import com.newapi.mapper.MigrationHistoryMapper;
import com.newapi.service.impl.MigrationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MigrationServiceTest {

    @Mock
    private IPricingService pricingService;

    @Mock
    private IOptionService optionService;

    @Mock
    private IModelService modelService;

    @Mock
    private MigrationHistoryMapper migrationHistoryMapper;

    @InjectMocks
    private MigrationServiceImpl migrationService;

    private Map<String, Double> testModelRatio;
    private Map<String, Double> testModelPrice;
    private List<Model> testModels;

    @BeforeEach
    void setUp() {
        testModelRatio = new HashMap<>();
        testModelRatio.put("gpt-4", 2.0);
        testModelRatio.put("gpt-3.5-turbo", 0.5);
        testModelRatio.put("claude-3", 1.5);

        testModelPrice = new HashMap<>();
        testModelPrice.put("gpt-4", 0.06);
        testModelPrice.put("gpt-3.5-turbo", 0.0015);

        testModels = new ArrayList<>();
        Model model1 = new Model();
        model1.setModelName("gpt-4");
        model1.setStatus(1);
        model1.setDescription("GPT-4 模型");
        testModels.add(model1);

        Model model2 = new Model();
        model2.setModelName("gpt-3.5-turbo");
        model2.setStatus(1);
        testModels.add(model2);
    }

    @Test
    void testFullMigrationFromOptions() {
        when(modelService.list()).thenReturn(testModels);
        when(optionService.getOptionValue(eq("ModelRatio"), anyString()))
                .thenReturn(JSON.toJSONString(testModelRatio));
        when(optionService.getOptionValue(eq("ModelPrice"), anyString()))
                .thenReturn(JSON.toJSONString(testModelPrice));
        when(optionService.getOptionValue(eq("CompletionRatio"), anyString()))
                .thenReturn("{}");
        when(optionService.getOptionValue(eq("CacheRatio"), anyString()))
                .thenReturn("{}");
        when(optionService.getOptionValue(eq("CreateCacheRatio"), anyString()))
                .thenReturn("{}");
        when(optionService.getOptionValue(eq("ImageRatio"), anyString()))
                .thenReturn("{}");
        when(optionService.getOptionValue(eq("AudioRatio"), anyString()))
                .thenReturn("{}");
        when(optionService.getOptionValue(eq("AudioCompletionRatio"), anyString()))
                .thenReturn("{}");
        when(optionService.getOptionValue(eq("BillingMode")))
                .thenReturn(null);
        when(optionService.getOptionValue(eq("BillingExpr")))
                .thenReturn(null);
        when(pricingService.getOne(any())).thenReturn(null);
        when(pricingService.save(any(Pricing.class))).thenReturn(true);
        when(migrationHistoryMapper.insert(any(MigrationHistory.class))).thenReturn(1);

        IMigrationService.MigrationResult result = migrationService.migrateFromOptions(false);

        assertNotNull(result);
        assertTrue(result.getSuccessCount() > 0);
        assertEquals(0, result.getFailCount());

        verify(pricingService, atLeast(2)).save(any(Pricing.class));
        verify(migrationHistoryMapper, atLeast(2)).insert(any(MigrationHistory.class));
    }

    @Test
    void testIncrementalMigrationSkipsUnchanged() {
        when(modelService.list()).thenReturn(testModels);
        when(optionService.getOptionValue(eq("ModelRatio"), anyString()))
                .thenReturn(JSON.toJSONString(testModelRatio));
        when(optionService.getOptionValue(eq("ModelPrice"), anyString()))
                .thenReturn(JSON.toJSONString(testModelPrice));
        when(optionService.getOptionValue(anyString(), anyString()))
                .thenReturn("{}");
        when(optionService.getOptionValue(anyString()))
                .thenReturn(null);

        Pricing existingPricing = new Pricing();
        existingPricing.setModelName("gpt-4");
        existingPricing.setModelRatio(2.0);
        existingPricing.setModelPrice(0.06);
        when(pricingService.getOne(any())).thenReturn(existingPricing);

        MigrationHistory existingHistory = new MigrationHistory();
        existingHistory.setDataHash("some-hash");
        when(migrationHistoryMapper.selectLatestMigrationByModelName(anyString(), anyString()))
                .thenReturn(Collections.singletonList(existingHistory));
        when(migrationHistoryMapper.insert(any(MigrationHistory.class))).thenReturn(1);

        IMigrationService.MigrationResult result = migrationService.migrateFromOptions(true);

        assertNotNull(result);
        assertTrue(result.getSkipCount() > 0);
    }

    @Test
    void testSingleModelMigration() {
        when(modelService.list()).thenReturn(testModels);
        when(optionService.getOptionValue(eq("ModelRatio"), anyString()))
                .thenReturn(JSON.toJSONString(testModelRatio));
        when(optionService.getOptionValue(eq("ModelPrice"), anyString()))
                .thenReturn(JSON.toJSONString(testModelPrice));
        when(optionService.getOptionValue(anyString(), anyString()))
                .thenReturn("{}");
        when(optionService.getOptionValue(anyString()))
                .thenReturn(null);
        when(pricingService.getOne(any())).thenReturn(null);
        when(pricingService.save(any(Pricing.class))).thenReturn(true);
        when(migrationHistoryMapper.insert(any(MigrationHistory.class))).thenReturn(1);

        IMigrationService.MigrationResult result = migrationService.migrateSingleModel("gpt-4", false);

        assertNotNull(result);
        assertEquals(1, result.getSuccessCount());
        assertTrue(result.getSuccessModels().contains("gpt-4"));
    }

    @Test
    void testValidatePricingData() {
        Pricing validPricing = new Pricing();
        validPricing.setModelName("gpt-4");
        validPricing.setModelRatio(2.0);
        validPricing.setModelPrice(0.06);

        Pricing invalidPricing1 = new Pricing();
        invalidPricing1.setModelName("");

        Pricing invalidPricing2 = new Pricing();
        invalidPricing2.setModelName("gpt-4");
        invalidPricing2.setModelRatio(-1.0);

        when(pricingService.list()).thenReturn(Arrays.asList(validPricing, invalidPricing1, invalidPricing2));

        boolean result = migrationService.validatePricingData();

        assertFalse(result);
    }

    @Test
    void testCompareOptionAndPricing() {
        when(optionService.getOptionValue(eq("ModelRatio"), anyString()))
                .thenReturn(JSON.toJSONString(testModelRatio));
        when(optionService.getOptionValue(eq("ModelPrice"), anyString()))
                .thenReturn(JSON.toJSONString(testModelPrice));

        Pricing pricing = new Pricing();
        pricing.setModelName("gpt-4");
        pricing.setModelRatio(2.0);
        pricing.setModelPrice(0.06);

        when(pricingService.list()).thenReturn(Collections.singletonList(pricing));

        Map<String, IMigrationService.DataDiff> diff = migrationService.compareOptionAndPricing();

        assertNotNull(diff);
        assertTrue(diff.containsKey("gpt-4"));
        assertFalse(diff.get("gpt-4").isDataChanged());
    }

    @Test
    void testRollbackMigration() {
        MigrationHistory history = new MigrationHistory();
        history.setId(1L);
        history.setModelName("gpt-4");
        history.setStatus(1);

        when(migrationHistoryMapper.selectById(1L)).thenReturn(history);
        when(pricingService.remove(any())).thenReturn(true);
        when(migrationHistoryMapper.updateById(any(MigrationHistory.class))).thenReturn(1);

        boolean result = migrationService.rollbackMigration(1L);

        assertTrue(result);
        verify(pricingService).remove(any());
        verify(migrationHistoryMapper).updateById(any(MigrationHistory.class));
    }

    @Test
    void testGetMigrationHistory() {
        List<MigrationHistory> histories = new ArrayList<>();
        MigrationHistory h1 = new MigrationHistory();
        h1.setMigrationType("OPTIONS_TO_PRICING");
        histories.add(h1);

        when(migrationHistoryMapper.selectList(any())).thenReturn(histories);

        List<MigrationHistory> result = migrationService.getMigrationHistory("OPTIONS_TO_PRICING");

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetFailedMigrations() {
        List<MigrationHistory> failed = new ArrayList<>();
        MigrationHistory h1 = new MigrationHistory();
        h1.setStatus(0);
        failed.add(h1);

        when(migrationHistoryMapper.selectFailedMigrations(anyString())).thenReturn(failed);

        List<MigrationHistory> result = migrationService.getFailedMigrations("OPTIONS_TO_PRICING");

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testMigrationWithForceOption() {
        when(modelService.list()).thenReturn(testModels);
        when(optionService.getOptionValue(eq("ModelRatio"), anyString()))
                .thenReturn(JSON.toJSONString(testModelRatio));
        when(optionService.getOptionValue(eq("ModelPrice"), anyString()))
                .thenReturn(JSON.toJSONString(testModelPrice));
        when(optionService.getOptionValue(anyString(), anyString()))
                .thenReturn("{}");
        when(optionService.getOptionValue(anyString()))
                .thenReturn(null);

        Pricing existingPricing = new Pricing();
        existingPricing.setId(1L);
        existingPricing.setModelName("gpt-4");
        when(pricingService.getOne(any())).thenReturn(existingPricing);
        when(pricingService.updateById(any(Pricing.class))).thenReturn(true);
        when(migrationHistoryMapper.insert(any(MigrationHistory.class))).thenReturn(1);

        IMigrationService.MigrationResult result = migrationService.migrateSingleModel("gpt-4", true);

        assertNotNull(result);
        assertEquals(1, result.getSuccessCount());
        verify(pricingService).updateById(any(Pricing.class));
    }
}
