package com.newapi.yzjs.service.impl;

import com.newapi.yzjs.entity.TieredPricing;
import com.newapi.yzjs.entity.TieredPricingRateRule;
import com.newapi.yzjs.entity.dto.PricingContext;
import com.newapi.yzjs.entity.dto.TieredPricingFullDto;
import com.newapi.yzjs.service.ITieredPricingQueryService;
import com.newapi.yzjs.strategy.PricingStrategy;
import com.newapi.yzjs.strategy.PricingStrategyFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TieredBillingServiceImplTest {

    private TieredBillingServiceImpl billingService;
    private ITieredPricingQueryService queryService;
    private PricingStrategyFactory strategyFactory;
    private PricingStrategy strategy;

    @BeforeEach
    void setUp() {
        billingService = new TieredBillingServiceImpl();
        queryService = mock(ITieredPricingQueryService.class);
        strategyFactory = mock(PricingStrategyFactory.class);
        strategy = mock(PricingStrategy.class);

        ReflectionTestUtils.setField(billingService, "tieredPricingQueryService", queryService);
        ReflectionTestUtils.setField(billingService, "pricingStrategyFactory", strategyFactory);
    }

    // ==================== 场景：按次收费 ====================

    @Test
    void perCallWithoutRulesKeepsOriginalPrice() {
        TieredPricingFullDto dto = perCallConfig("5.00", Collections.emptyList());
        when(queryService.getFullPricingByModelNameAndChannel("m", 1L)).thenReturn(dto);

        BigDecimal cost = billingService.calculateCost("m", 1L, new PricingContext());

        assertThat(cost).isEqualByComparingTo("5.000000");
    }

    @Test
    void perCallAppliesTimeSlotMultiplier() {
        TieredPricingFullDto dto = perCallConfig("5.00",
                List.of(timeSlot("07:00", "11:30", "2.0")));
        when(queryService.getFullPricingByModelNameAndChannel("m", 1L)).thenReturn(dto);

        PricingContext context = new PricingContext();
        context.setRequestTime(at(2026, 8, 18, 8, 0));

        BigDecimal cost = billingService.calculateCost("m", 1L, context);

        assertThat(cost).isEqualByComparingTo("10.000000");
    }

    @Test
    void perCallDatePriorityOverridesTimeSlot() {
        // 用户示例【2】：命中 date_priority 时即使同时命中 time_slot，也只乘 0.8
        TieredPricingFullDto dto = perCallConfig("5.00", List.of(
                datePriority("10-01", "10-07", "0.8"),
                timeSlot("07:00", "11:30", "2.0")));
        when(queryService.getFullPricingByModelNameAndChannel("m", 1L)).thenReturn(dto);

        PricingContext context = new PricingContext();
        context.setRequestTime(at(2026, 10, 1, 8, 0));

        BigDecimal cost = billingService.calculateCost("m", 1L, context);

        assertThat(cost).isEqualByComparingTo("4.000000");
    }

    // ==================== 场景：单一单价 / 阶梯（策略计算） ====================

    @Test
    void singleAppliesDateRegularMultiplier() {
        TieredPricingFullDto dto = strategyConfig("single",
                List.of(dateRegular("06-01", "09-30", "1.1")));
        when(queryService.getFullPricingByModelNameAndChannel("m", null)).thenReturn(dto);
        when(strategyFactory.getStrategy(any())).thenReturn(strategy);
        when(strategy.calculateCost(any(), any())).thenReturn(new BigDecimal("10.00"));

        PricingContext context = new PricingContext();
        context.setRequestTime(at(2026, 8, 18, 12, 0));

        BigDecimal cost = billingService.calculateCost("m", context);

        assertThat(cost).isEqualByComparingTo("11.000000");
    }

    @Test
    void tieredAppliesDateRegularTimesTimeSlot() {
        // 用户示例【1】+【3】：date_regular 1.1 与 time_slot 2 相乘
        TieredPricingFullDto dto = strategyConfig("tiered", List.of(
                dateRegular("06-01", "09-30", "1.1"),
                timeSlot("07:00", "11:30", "2.0")));
        when(queryService.getFullPricingByModelNameAndChannel("m", null)).thenReturn(dto);
        when(strategyFactory.getStrategy(any())).thenReturn(strategy);
        when(strategy.calculateCost(any(), any())).thenReturn(new BigDecimal("10.00"));

        PricingContext context = new PricingContext();
        context.setRequestTime(at(2026, 8, 18, 8, 0));

        BigDecimal cost = billingService.calculateCost("m", context);

        assertThat(cost).isEqualByComparingTo("22.000000");
    }

    @Test
    void singleWithoutRulesKeepsOriginalStrategyCost() {
        TieredPricingFullDto dto = strategyConfig("single", Collections.emptyList());
        when(queryService.getFullPricingByModelNameAndChannel("m", null)).thenReturn(dto);
        when(strategyFactory.getStrategy(any())).thenReturn(strategy);
        when(strategy.calculateCost(any(), any())).thenReturn(new BigDecimal("10.00"));

        BigDecimal cost = billingService.calculateCost("m", new PricingContext());

        assertThat(cost).isEqualByComparingTo("10.000000");
    }

    // ==================== 辅助方法 ====================

    private TieredPricingFullDto perCallConfig(String perCallPrice, List<TieredPricingRateRule> rules) {
        TieredPricing pricing = new TieredPricing();
        pricing.setPricingMode("per_call");
        pricing.setPerCallPrice(new BigDecimal(perCallPrice));

        TieredPricingFullDto dto = new TieredPricingFullDto();
        dto.setPricing(pricing);
        dto.setRateRules(rules);
        return dto;
    }

    private TieredPricingFullDto strategyConfig(String pricingMode, List<TieredPricingRateRule> rules) {
        TieredPricing pricing = new TieredPricing();
        pricing.setPricingMode(pricingMode);
        pricing.setModelCategory("text");

        TieredPricingFullDto dto = new TieredPricingFullDto();
        dto.setPricing(pricing);
        dto.setRateRules(rules);
        return dto;
    }

    private TieredPricingRateRule rule(String type, String multiplier) {
        TieredPricingRateRule r = new TieredPricingRateRule();
        r.setRuleType(type);
        r.setRateMultiplier(new BigDecimal(multiplier));
        r.setStatus(1);
        r.setPriority(1);
        r.setSortOrder(1);
        return r;
    }

    private TieredPricingRateRule timeSlot(String start, String end, String multiplier) {
        TieredPricingRateRule r = rule("time_slot", multiplier);
        r.setStartTime(start);
        r.setEndTime(end);
        return r;
    }

    private TieredPricingRateRule dateRegular(String start, String end, String multiplier) {
        TieredPricingRateRule r = rule("date_regular", multiplier);
        r.setStartDate(start);
        r.setEndDate(end);
        return r;
    }

    private TieredPricingRateRule datePriority(String start, String end, String multiplier) {
        TieredPricingRateRule r = rule("date_priority", multiplier);
        r.setStartDate(start);
        r.setEndDate(end);
        return r;
    }

    private Date at(int year, int month, int day, int hour, int minute) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(year, month - 1, day, hour, minute, 0);
        return c.getTime();
    }
}
