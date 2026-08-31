package com.newapi.yzjs.util;

import com.newapi.yzjs.entity.dto.PricingContext;
import com.newapi.yzjs.enums.ModelCategoryEnum;
import com.newapi.yzjs.service.ITieredBillingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ChannelCostCalculatorTest {

    private ChannelCostCalculator calculator;
    private ITieredBillingService tieredBillingService;

    @BeforeEach
    void setUp() {
        calculator = new ChannelCostCalculator();
        tieredBillingService = mock(ITieredBillingService.class);
        ReflectionTestUtils.setField(calculator, "tieredBillingService", tieredBillingService);
    }

    @Test
    void testCalculateWeightedCost_AllValid() {
        when(tieredBillingService.calculateCost(eq("testModel"), eq(1L), any(PricingContext.class)))
                .thenReturn(new BigDecimal("0.10"), new BigDecimal("0.20"), new BigDecimal("0.30"));

        BigDecimal result = calculator.calculateWeightedCost(1L, "testModel", ModelCategoryEnum.TEXT);

        assertThat(result).isEqualByComparingTo(new BigDecimal("0.200000"));
    }

    @Test
    void testCalculateWeightedCost_PartialNull() {
        when(tieredBillingService.calculateCost(eq("testModel"), eq(1L), any(PricingContext.class)))
                .thenReturn(new BigDecimal("0.10"), null, new BigDecimal("0.30"));

        BigDecimal result = calculator.calculateWeightedCost(1L, "testModel", ModelCategoryEnum.TEXT);

        assertThat(result).isEqualByComparingTo(new BigDecimal("0.200000"));
    }

    @Test
    void testCalculateWeightedCost_AllNull() {
        when(tieredBillingService.calculateCost(eq("testModel"), eq(1L), any(PricingContext.class)))
                .thenReturn(null, null, null);

        BigDecimal result = calculator.calculateWeightedCost(1L, "testModel", ModelCategoryEnum.TEXT);

        assertThat(result).isNull();
    }

    @Test
    void testCalculateWeightedCost_CategoryNullDefaultsToText() {
        when(tieredBillingService.calculateCost(eq("testModel"), eq(1L), any(PricingContext.class)))
                .thenReturn(new BigDecimal("0.10"), new BigDecimal("0.20"), new BigDecimal("0.30"));

        BigDecimal result = calculator.calculateWeightedCost(1L, "testModel", null);

        assertThat(result).isEqualByComparingTo(new BigDecimal("0.200000"));
    }

    @Test
    void testCalculateWeightedCost_ExceptionReturnsNull() {
        when(tieredBillingService.calculateCost(eq("testModel"), eq(1L), any(PricingContext.class)))
                .thenThrow(new RuntimeException("Test exception"));

        BigDecimal result = calculator.calculateWeightedCost(1L, "testModel", ModelCategoryEnum.TEXT);

        assertThat(result).isNull();
    }
}