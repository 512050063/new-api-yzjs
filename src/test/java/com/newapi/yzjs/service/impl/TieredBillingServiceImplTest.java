package com.newapi.yzjs.service.impl;

import com.newapi.yzjs.entity.TieredPricing;
import com.newapi.yzjs.entity.TieredPricingRateRule;
import com.newapi.yzjs.entity.dto.BillingBreakdown;
import com.newapi.yzjs.entity.dto.BillingDetailItem;
import com.newapi.yzjs.entity.dto.PricingContext;
import com.newapi.yzjs.entity.dto.StrategyCostDetail;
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

    // ==================== 场景：计算计费明细 calculateActualCostDetail ====================

    @Test
    void detailInvalidParamsReturnsNull() {
        PricingContext context = new PricingContext();
        context.setRequestTime(at(2026, 8, 18, 8, 0));

        assertThat(billingService.calculateActualCostDetail(null, 1L, context)).isNull();
        assertThat(billingService.calculateActualCostDetail("m", 1L, null)).isNull();

        // 未配置阶梯定价时返回 null，由调用方降级
        when(queryService.getFullPricingByModelNameAndChannel("m", 1L)).thenReturn(null);
        assertThat(billingService.calculateActualCostDetail("m", 1L, context)).isNull();
    }

    @Test
    void detailPerCallWithoutRulesKeepsOriginalPrice() {
        TieredPricing pricing = new TieredPricing();
        pricing.setId(101L);
        pricing.setPricingMode("tiered");
//        pricing.setPerCallPrice(new BigDecimal("5.00"));
        TieredPricingFullDto dto = new TieredPricingFullDto();
        dto.setPricing(pricing);
        dto.setRateRules(Collections.emptyList());
        when(queryService.getFullPricingByModelNameAndChannel("m", 1L)).thenReturn(dto);

        PricingContext context = new PricingContext();
        context.setRequestTime(at(2026, 8, 18, 8, 0));

        BillingBreakdown breakdown = billingService.calculateActualCostDetail("m", 1L, context);

        assertThat(breakdown).isNotNull();
        assertThat(breakdown.getTotalCost()).isEqualByComparingTo("5.000000");
        assertThat(breakdown.getItems()).hasSize(1);
        BillingDetailItem item = breakdown.getItems().get(0);
        assertThat(item.getFeeType()).isEqualTo("按次计费");
        assertThat(item.getSourceId()).isEqualTo("pricing-101");
        assertThat(item.getCoefficient()).isEqualByComparingTo("1");
        assertThat(item.getAmount()).isEqualByComparingTo("5.00");
    }

    @Test
    void detailPerCallAppliesTimeSlotMultiplier() {
        TieredPricing pricing = new TieredPricing();
        pricing.setId(101L);
        pricing.setPricingMode("per_call");
        pricing.setPerCallPrice(new BigDecimal("5.00"));
        TieredPricingFullDto dto = new TieredPricingFullDto();
        dto.setPricing(pricing);
        dto.setRateRules(List.of(timeSlot("07:00", "11:30", "2.0")));
        when(queryService.getFullPricingByModelNameAndChannel("m", 1L)).thenReturn(dto);

        PricingContext context = new PricingContext();
        context.setRequestTime(at(2026, 8, 18, 8, 0));

        BillingBreakdown breakdown = billingService.calculateActualCostDetail("m", 1L, context);

        assertThat(breakdown.getTotalCost()).isEqualByComparingTo("10.000000");
        assertThat(breakdown.getItems()).hasSize(1);
        assertThat(breakdown.getItems().get(0).getCoefficient()).isEqualByComparingTo("2.0");
        assertThat(breakdown.getItems().get(0).getAmount()).isEqualByComparingTo("10.000000");
    }

    @Test
    void detailStrategyWithoutRulesKeepsBaseItemsAndSetsActualSemantics() {
        TieredPricingFullDto dto = strategyConfig("single", Collections.emptyList());
        when(queryService.getFullPricingByModelNameAndChannel("m", null)).thenReturn(dto);
        when(strategyFactory.getStrategy(any())).thenReturn(strategy);
        when(strategy.calculateCostDetail(any(), any())).thenReturn(StrategyCostDetail.builder()
                .totalCost(new BigDecimal("10.00"))
                .items(List.of(item("文本输入", "4.00"), item("文本输出", "6.00")))
                .build());

        PricingContext context = new PricingContext();
        context.setPreEstimate(true); // 实际结算语义应被置为 false
        context.setRequestTime(at(2026, 8, 18, 8, 0));

        BillingBreakdown breakdown = billingService.calculateActualCostDetail("m", null, context);

        assertThat(context.isPreEstimate()).isFalse();
        assertThat(breakdown.getTotalCost()).isEqualByComparingTo("10.000000");
        assertThat(breakdown.getItems()).hasSize(2);
        assertThat(sumAmounts(breakdown.getItems())).isEqualByComparingTo(breakdown.getTotalCost());
    }

    @Test
    void detailStrategyAppliesDatePriorityDiscountRateRow() {
        // 命中 0.8 折扣：费率为负数增量行，保证 sum(items) == totalCost
        TieredPricingRateRule discount = datePriority("10-01", "10-07", "0.8");
        discount.setId(7L);
        discount.setRuleName("国庆折扣");
        TieredPricingFullDto dto = strategyConfig("single", List.of(discount));
        when(queryService.getFullPricingByModelNameAndChannel("m", null)).thenReturn(dto);
        when(strategyFactory.getStrategy(any())).thenReturn(strategy);
        when(strategy.calculateCostDetail(any(), any())).thenReturn(StrategyCostDetail.builder()
                .totalCost(new BigDecimal("10.00"))
                .items(List.of(item("文本输入", "4.00"), item("文本输出", "6.00")))
                .build());

        PricingContext context = new PricingContext();
        context.setRequestTime(at(2026, 10, 1, 8, 0));

        BillingBreakdown breakdown = billingService.calculateActualCostDetail("m", null, context);

        assertThat(breakdown.getTotalCost()).isEqualByComparingTo("8.000000");
        assertThat(breakdown.getItems()).hasSize(3);
        BillingDetailItem rateItem = breakdown.getItems().get(2);
        assertThat(rateItem.getFeeType()).isEqualTo("时段费率调整-国庆折扣");
        assertThat(rateItem.getSourceId()).isEqualTo("rate-7");
        assertThat(rateItem.getCoefficient()).isEqualByComparingTo("0.8");
        assertThat(rateItem.getAmount()).isEqualByComparingTo("-2.00");
        assertThat(sumAmounts(breakdown.getItems())).isEqualByComparingTo(breakdown.getTotalCost());
    }

    @Test
    void detailStrategyRateRowsRoundingAbsorptionKeepsSumInvariant() {
        // 多条费率规则同时命中：date_regular 1.1 × time_slot 2.0，最后一条费率行吸收舍入差额
        TieredPricingRateRule regular = dateRegular("06-01", "09-30", "1.1");
        regular.setId(11L);
        regular.setRuleName("夏季常规");
        TieredPricingRateRule slot = timeSlot("07:00", "11:30", "2.0");
        slot.setId(12L);
        slot.setRuleName("早高峰");
        TieredPricingFullDto dto = strategyConfig("tiered", List.of(regular, slot));
        when(queryService.getFullPricingByModelNameAndChannel("m", null)).thenReturn(dto);
        when(strategyFactory.getStrategy(any())).thenReturn(strategy);
        when(strategy.calculateCostDetail(any(), any())).thenReturn(StrategyCostDetail.builder()
                .totalCost(new BigDecimal("10.00"))
                .items(List.of(item("文本输入", "4.00"), item("文本输出", "6.00")))
                .build());

        PricingContext context = new PricingContext();
        context.setRequestTime(at(2026, 8, 18, 8, 0));

        BillingBreakdown breakdown = billingService.calculateActualCostDetail("m", null, context);

        assertThat(breakdown.getTotalCost()).isEqualByComparingTo("22.000000");
        assertThat(breakdown.getItems()).hasSize(4);
        assertThat(breakdown.getItems().get(2).getFeeType()).isEqualTo("时段费率调整-夏季常规");
        assertThat(breakdown.getItems().get(2).getSourceId()).isEqualTo("rate-11");
        assertThat(breakdown.getItems().get(2).getCoefficient()).isEqualByComparingTo("1.1");
        assertThat(breakdown.getItems().get(3).getSourceId()).isEqualTo("rate-12");
        assertThat(breakdown.getItems().get(3).getCoefficient()).isEqualByComparingTo("2.0");
        // 舍入吸收后各行金额之和必须等于总计
        assertThat(sumAmounts(breakdown.getItems())).isEqualByComparingTo(breakdown.getTotalCost());
    }

    @Test
    void detailStrategyExceptionReturnsNull() {
        TieredPricingFullDto dto = strategyConfig("single", Collections.emptyList());
        when(queryService.getFullPricingByModelNameAndChannel("m", null)).thenReturn(dto);
        when(strategyFactory.getStrategy(any())).thenReturn(strategy);
        when(strategy.calculateCostDetail(any(), any())).thenThrow(new IllegalStateException("boom"));

        PricingContext context = new PricingContext();
        context.setRequestTime(at(2026, 8, 18, 8, 0));

        assertThat(billingService.calculateActualCostDetail("m", null, context)).isNull();
    }

    // ==================== 辅助方法 ====================

    private BillingDetailItem item(String feeType, String amount) {
        return BillingDetailItem.builder()
                .feeType(feeType)
                .amount(new BigDecimal(amount))
                .build();
    }

    private BigDecimal sumAmounts(List<BillingDetailItem> items) {
        BigDecimal sum = BigDecimal.ZERO;
        for (BillingDetailItem item : items) {
            if (item != null && item.getAmount() != null) {
                sum = sum.add(item.getAmount());
            }
        }
        return sum;
    }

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
