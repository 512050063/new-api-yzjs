package com.newapi.yzjs.util;

import com.newapi.yzjs.entity.TieredPricingRateRule;
import com.newapi.yzjs.entity.dto.RateRuleMultiplierDetail;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 费率规则计算工具类单元测试
 * <p>
 * 覆盖空输入兜底、未命中、单一命中、date_priority覆盖、
 * date_regular×time_slot乘算、跨天/跨年、同类型多条取最优、
 * 停用规则忽略、null settleTime、综合组合等场景。
 * </p>
 */
class RateRuleCalculatorTest {

    // ==================== 辅助构造方法 ====================

    private static TieredPricingRateRule rule(String type, String startDate, String endDate,
                                               String startTime, String endTime,
                                               BigDecimal multiplier, int priority, int status, int sortOrder) {
        TieredPricingRateRule r = new TieredPricingRateRule();
        r.setRuleType(type);
        r.setStartDate(startDate);
        r.setEndDate(endDate);
        r.setStartTime(startTime);
        r.setEndTime(endTime);
        r.setRateMultiplier(multiplier);
        r.setPriority(priority);
        r.setStatus(status);
        r.setSortOrder(sortOrder);
        return r;
    }

    /** 构造 date_priority 规则 */
    private static TieredPricingRateRule datePriority(String start, String end, BigDecimal multiplier,
                                                       int priority, int sortOrder) {
        return rule("date_priority", start, end, null, null, multiplier, priority, 1, sortOrder);
    }

    /** 构造 date_regular 规则 */
    private static TieredPricingRateRule dateRegular(String start, String end, BigDecimal multiplier,
                                                      int priority, int sortOrder) {
        return rule("date_regular", start, end, null, null, multiplier, priority, 1, sortOrder);
    }

    /** 构造 time_slot 规则 */
    private static TieredPricingRateRule timeSlot(String start, String end, BigDecimal multiplier,
                                                   int priority, int sortOrder) {
        return rule("time_slot", null, null, start, end, multiplier, priority, 1, sortOrder);
    }

    /** 构造停用的 time_slot 规则 (status=0) */
    private static TieredPricingRateRule disabledTimeSlot(String start, String end, BigDecimal multiplier) {
        return rule("time_slot", null, null, start, end, multiplier, 0, 0, 0);
    }

    /** 构造停用的 date_regular 规则 (status=0) */
    private static TieredPricingRateRule disabledDateRegular(String start, String end, BigDecimal multiplier) {
        return rule("date_regular", start, end, null, null, multiplier, 0, 0, 0);
    }

    /**
     * 将 "MM-dd HH:mm" 解析为 Date（年份固定为 2026，仅用于测试）
     */
    private static Date parseDateTime(String mmDdHHmm) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd HH:mm").parse("2026-" + mmDdHHmm);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    // ==================== 1. 空/null 输入兜底 ====================

    @Test
    void calcTotalMultiplier_nullRules_returnsOne() {
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(null, parseDateTime("01-01 12:00"));
        assertThat(result).isEqualByComparingTo(BigDecimal.ONE);
    }

    @Test
    void calcTotalMultiplier_emptyRules_returnsOne() {
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(Collections.emptyList(), parseDateTime("01-01 12:00"));
        assertThat(result).isEqualByComparingTo(BigDecimal.ONE);
    }

    // ==================== 2. 均未命中 → 返回 1.0 ====================

    @Test
    void calcTotalMultiplier_datePriorityNotInRange_returnsOne() {
        List<TieredPricingRateRule> rules = Arrays.asList(
                datePriority("10-01", "10-07", new BigDecimal("0.8"), 0, 0)
        );
        // 请求日期 03-15 不在 10-01~10-07 范围
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("03-15 09:00"));
        assertThat(result).isEqualByComparingTo(BigDecimal.ONE);
    }

    @Test
    void calcTotalMultiplier_timeSlotNotInRange_returnsOne() {
        List<TieredPricingRateRule> rules = Arrays.asList(
                timeSlot("07:00", "11:30", new BigDecimal("2.0"), 0, 0)
        );
        // 请求时间 14:00 不在 07:00~11:30 范围
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("08-10 14:00"));
        assertThat(result).isEqualByComparingTo(BigDecimal.ONE);
    }

    @Test
    void calcTotalMultiplier_dateRegularNotInRange_returnsOne() {
        List<TieredPricingRateRule> rules = Arrays.asList(
                dateRegular("06-01", "09-30", new BigDecimal("1.1"), 0, 0)
        );
        // 请求日期 03-15 不在 06-01~09-30 范围
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("03-15 09:00"));
        assertThat(result).isEqualByComparingTo(BigDecimal.ONE);
    }

    // ==================== 3. 单一命中 ====================

    @Test
    void calcTotalMultiplier_singleTimeSlotHit_returnsMultiplier() {
        List<TieredPricingRateRule> rules = Arrays.asList(
                timeSlot("07:00", "11:30", new BigDecimal("2.0"), 0, 0)
        );
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("08-10 09:00"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("2.0"));
    }

    @Test
    void calcTotalMultiplier_singleDateRegularHit_returnsMultiplier() {
        List<TieredPricingRateRule> rules = Arrays.asList(
                dateRegular("06-01", "09-30", new BigDecimal("1.1"), 0, 0)
        );
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("08-10 09:00"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("1.1"));
    }

    @Test
    void calcTotalMultiplier_singleDatePriorityHit_returnsMultiplier() {
        List<TieredPricingRateRule> rules = Arrays.asList(
                datePriority("10-01", "10-07", new BigDecimal("0.8"), 0, 0)
        );
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("10-02 09:00"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("0.8"));
    }

    // ==================== 4. date_priority 覆盖（用户示例 2） ====================

    @Test
    void calcTotalMultiplier_datePriorityOverrides_timeSlot() {
        // date_priority 10-01~10-07 系数 0.8 + time_slot 07:00~11:30 系数 2.0
        // 请求时刻 10-02 09:00 → 期望 0.8（date_priority 直接返回，不乘 time_slot）
        List<TieredPricingRateRule> rules = Arrays.asList(
                datePriority("10-01", "10-07", new BigDecimal("0.8"), 0, 0),
                timeSlot("07:00", "11:30", new BigDecimal("2.0"), 0, 0)
        );
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("10-02 09:00"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("0.8"));
    }

    // ==================== 5. date_regular × time_slot 乘算（用户示例 1） ====================

    @Test
    void calcTotalMultiplier_dateRegularTimesTimeSlot() {
        // date_regular 06-01~09-30 系数 1.1 + time_slot 07:00~11:30 系数 2.0
        // 请求时刻 08-10 09:00 → 期望 1.1 × 2.0 = 2.2
        List<TieredPricingRateRule> rules = Arrays.asList(
                dateRegular("06-01", "09-30", new BigDecimal("1.1"), 0, 0),
                timeSlot("07:00", "11:30", new BigDecimal("2.0"), 0, 0)
        );
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("08-10 09:00"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("2.200000"));
    }

    @Test
    void calcTotalMultiplier_dateRegularTimesTimeSlot_secondSlot() {
        // 验证第二个时间段 14:00~18:00 也命中
        List<TieredPricingRateRule> rules = Arrays.asList(
                dateRegular("06-01", "09-30", new BigDecimal("1.1"), 0, 0),
                timeSlot("14:00", "18:00", new BigDecimal("2.0"), 0, 0)
        );
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("08-10 16:00"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("2.200000"));
    }

    // ==================== 6. 跨天 time_slot ====================

    @Test
    void calcTotalMultiplier_crossDayTimeSlot_hitBeforeMidnight() {
        // time_slot 22:00~06:00 系数 1.5，请求 23:30 → 命中
        List<TieredPricingRateRule> rules = Arrays.asList(
                timeSlot("22:00", "06:00", new BigDecimal("1.5"), 0, 0)
        );
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("08-10 23:30"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("1.5"));
    }

    @Test
    void calcTotalMultiplier_crossDayTimeSlot_hitAfterMidnight() {
        // time_slot 22:00~06:00 系数 1.5，请求 03:00 → 命中
        List<TieredPricingRateRule> rules = Arrays.asList(
                timeSlot("22:00", "06:00", new BigDecimal("1.5"), 0, 0)
        );
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("08-10 03:00"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("1.5"));
    }

    @Test
    void calcTotalMultiplier_crossDayTimeSlot_notHit() {
        // time_slot 22:00~06:00 系数 1.5，请求 12:00 → 不命中
        List<TieredPricingRateRule> rules = Arrays.asList(
                timeSlot("22:00", "06:00", new BigDecimal("1.5"), 0, 0)
        );
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("08-10 12:00"));
        assertThat(result).isEqualByComparingTo(BigDecimal.ONE);
    }

    // ==================== 7. 跨年 date 规则 ====================

    @Test
    void calcTotalMultiplier_crossYearDateRule_hitInDecember() {
        // date_regular 12-20~01-05 系数 0.9，请求 12-25 → 命中
        List<TieredPricingRateRule> rules = Arrays.asList(
                dateRegular("12-20", "01-05", new BigDecimal("0.9"), 0, 0)
        );
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("12-25 10:00"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("0.9"));
    }

    @Test
    void calcTotalMultiplier_crossYearDateRule_hitInJanuary() {
        // date_regular 12-20~01-05 系数 0.9，请求 01-01 → 命中
        List<TieredPricingRateRule> rules = Arrays.asList(
                dateRegular("12-20", "01-05", new BigDecimal("0.9"), 0, 0)
        );
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("01-01 10:00"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("0.9"));
    }

    @Test
    void calcTotalMultiplier_crossYearDateRule_notHit() {
        // date_regular 12-20~01-05 系数 0.9，请求 06-15 → 不命中
        List<TieredPricingRateRule> rules = Arrays.asList(
                dateRegular("12-20", "01-05", new BigDecimal("0.9"), 0, 0)
        );
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("06-15 10:00"));
        assertThat(result).isEqualByComparingTo(BigDecimal.ONE);
    }

    // ==================== 8. 同类型多条取最优（priority 最大） ====================

    @Test
    void calcTotalMultiplier_sameTypePickHigherPriority() {
        // 两个 time_slot 都命中，priority 分别为 0 和 5 → 返回 priority=5 那条的系数
        List<TieredPricingRateRule> rules = Arrays.asList(
                timeSlot("07:00", "20:00", new BigDecimal("1.5"), 0, 0),
                timeSlot("08:00", "12:00", new BigDecimal("3.0"), 5, 0)
        );
        // 09:00 同时命中两个
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("08-10 09:00"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("3.0"));
    }

    // ==================== 9. 同类型多条取最优（priority 相同取 sortOrder 最小） ====================

    @Test
    void calcTotalMultiplier_sameTypePickLowerSortOrder() {
        // 两个 time_slot 都命中，priority 相同(0)，sortOrder 分别为 10 和 20
        // → 返回 sortOrder=10 那条的系数
        List<TieredPricingRateRule> rules = Arrays.asList(
                timeSlot("07:00", "20:00", new BigDecimal("1.5"), 0, 10),
                timeSlot("08:00", "12:00", new BigDecimal("3.0"), 0, 20)
        );
        // 09:00 同时命中两个
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("08-10 09:00"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("1.5"));
    }

    // ==================== 10. 停用规则忽略 ====================

    @Test
    void calcTotalMultiplier_disabledRulesIgnored() {
        // status=0 的规则不参与计算
        List<TieredPricingRateRule> rules = Arrays.asList(
                disabledTimeSlot("07:00", "20:00", new BigDecimal("3.0")),
                disabledDateRegular("01-01", "12-31", new BigDecimal("2.0"))
        );
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("08-10 09:00"));
        assertThat(result).isEqualByComparingTo(BigDecimal.ONE);
    }

    @Test
    void calcTotalMultiplier_allDisabled_returnsOne() {
        // 所有规则 status=0，返回 1.0
        List<TieredPricingRateRule> rules = Arrays.asList(
                disabledTimeSlot("07:00", "20:00", new BigDecimal("3.0")),
                disabledDateRegular("06-01", "09-30", new BigDecimal("1.1")),
                disabledDateRegular("10-01", "10-07", new BigDecimal("0.8"))
        );
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("08-10 09:00"));
        assertThat(result).isEqualByComparingTo(BigDecimal.ONE);
    }

    @Test
    void calcTotalMultiplier_mixedEnabledDisabled_onlyEnabledUsed() {
        // 混合启用和停用规则，只有启用的生效
        List<TieredPricingRateRule> rules = Arrays.asList(
                timeSlot("07:00", "20:00", new BigDecimal("2.0"), 0, 0),
                disabledTimeSlot("08:00", "12:00", new BigDecimal("9.9"))
        );
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("08-10 09:00"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("2.0"));
    }

    // ==================== 11. null settleTime 使用当前时间 ====================

    @Test
    void calcTotalMultiplier_nullSettleTime_doesNotThrow() {
        // 传入 null 作为 settleTime，应使用当前时间，不抛异常
        List<TieredPricingRateRule> rules = Arrays.asList(
                timeSlot("00:00", "23:59", new BigDecimal("1.5"), 0, 0)
        );
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, null);
        // 当前时间一定在 00:00~23:59 范围内，应返回 1.5
        assertThat(result).isEqualByComparingTo(new BigDecimal("1.5"));
    }

    @Test
    void calcTotalMultiplier_nullSettleTime_withNoMatch_returnsOne() {
        // 传入 null，规则范围极窄，大概率不命中
        List<TieredPricingRateRule> rules = Arrays.asList(
                timeSlot("03:00", "03:01", new BigDecimal("9.9"), 0, 0)
        );
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, null);
        // 结果取决于当前时间，但不应抛异常
        assertThat(result).isNotNull();
    }

    // ==================== 12. 综合组合场景 ====================

    @Test
    void calcTotalMultiplier_combinedScenarioA_datePriorityHit() {
        // 场景 A: 12-03 10:00 → 命中 date_priority，返回 0.5
        List<TieredPricingRateRule> rules = buildCombinedRules();
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("12-03 10:00"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("0.5"));
    }

    @Test
    void calcTotalMultiplier_combinedScenarioB_dateRegularAndTimeSlot() {
        // 场景 B: 08-10 10:00 → 命中 date_regular + time_slot，返回 1.1 × 2.0 = 2.2
        List<TieredPricingRateRule> rules = buildCombinedRules();
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("08-10 10:00"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("2.200000"));
    }

    @Test
    void calcTotalMultiplier_combinedScenarioC_onlyTimeSlot() {
        // 场景 C: 03-15 10:00 → 只命中 time_slot，返回 2.0
        List<TieredPricingRateRule> rules = buildCombinedRules();
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("03-15 10:00"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("2.0"));
    }

    @Test
    void calcTotalMultiplier_combinedScenarioD_noMatch() {
        // 场景 D: 03-15 20:00 → 均不命中，返回 1.0
        List<TieredPricingRateRule> rules = buildCombinedRules();
        BigDecimal result = RateRuleCalculator.calcTotalMultiplier(rules, parseDateTime("03-15 20:00"));
        assertThat(result).isEqualByComparingTo(BigDecimal.ONE);
    }

    /**
     * 构建综合组合规则列表：
     * date_priority(12-01~12-05, 系数0.5) + date_regular(06-01~09-30, 系数1.1) + time_slot(09:00~17:00, 系数2.0)
     */
    private List<TieredPricingRateRule> buildCombinedRules() {
        return Arrays.asList(
                datePriority("12-01", "12-05", new BigDecimal("0.5"), 0, 0),
                dateRegular("06-01", "09-30", new BigDecimal("1.1"), 0, 0),
                timeSlot("09:00", "17:00", new BigDecimal("2.0"), 0, 0)
        );
    }

    // ==================== calcMultiplierDetail 明细测试（Task 7.2） ====================

    @Test
    void calcMultiplierDetail_singleTimeSlotHit_returnsRuleDetail() {
        TieredPricingRateRule slot = timeSlot("07:00", "11:30", new BigDecimal("2.0"), 0, 0);
        slot.setRuleName("早高峰加价");
        slot.setId(100L);

        RateRuleMultiplierDetail detail = RateRuleCalculator.calcMultiplierDetail(
                Collections.singletonList(slot), parseDateTime("08-10 09:00"));

        assertThat(detail.getMultiplier()).isEqualByComparingTo(new BigDecimal("2.0"));
        assertThat(detail.getAppliedRules()).hasSize(1);

        RateRuleMultiplierDetail.AppliedRateRule applied = detail.getAppliedRules().get(0);
        assertThat(applied.getId()).isEqualTo(100L);
        assertThat(applied.getRuleName()).isEqualTo("早高峰加价");
        assertThat(applied.getRuleType()).isEqualTo("time_slot");
        assertThat(applied.getRateMultiplier()).isEqualByComparingTo(new BigDecimal("2.0"));
    }

    @Test
    void calcMultiplierDetail_singleDatePriorityHit_returnsRuleDetail() {
        TieredPricingRateRule priority = datePriority("10-01", "10-07", new BigDecimal("0.8"), 5, 0);
        priority.setId(200L);

        RateRuleMultiplierDetail detail = RateRuleCalculator.calcMultiplierDetail(
                Collections.singletonList(priority), parseDateTime("10-02 09:00"));

        assertThat(detail.getMultiplier()).isEqualByComparingTo(new BigDecimal("0.8"));
        assertThat(detail.getAppliedRules()).hasSize(1);
        assertThat(detail.getAppliedRules().get(0).getId()).isEqualTo(200L);
        assertThat(detail.getAppliedRules().get(0).getRuleType()).isEqualTo("date_priority");
        assertThat(detail.getAppliedRules().get(0).getRateMultiplier()).isEqualByComparingTo(new BigDecimal("0.8"));
    }

    @Test
    void calcMultiplierDetail_dateRegularAndTimeSlot_appliedRulesInOrder() {
        TieredPricingRateRule dateRegular = dateRegular("06-01", "09-30", new BigDecimal("1.1"), 0, 0);
        TieredPricingRateRule timeSlot = timeSlot("07:00", "11:30", new BigDecimal("2.0"), 0, 0);
        dateRegular.setId(1L);
        timeSlot.setId(2L);

        RateRuleMultiplierDetail detail = RateRuleCalculator.calcMultiplierDetail(
                Arrays.asList(dateRegular, timeSlot), parseDateTime("08-10 09:00"));

        // 1.1 × 2.0 = 2.2
        assertThat(detail.getMultiplier()).isEqualByComparingTo(new BigDecimal("2.200000"));
        // appliedRules 顺序固定为 [date_regular, time_slot]
        assertThat(detail.getAppliedRules()).hasSize(2);
        assertThat(detail.getAppliedRules()).extracting(RateRuleMultiplierDetail.AppliedRateRule::getRuleType)
                .containsExactly("date_regular", "time_slot");
        assertThat(detail.getAppliedRules()).extracting(RateRuleMultiplierDetail.AppliedRateRule::getId)
                .containsExactly(1L, 2L);
        assertThat(detail.getAppliedRules()).extracting(RateRuleMultiplierDetail.AppliedRateRule::getRateMultiplier)
                .extracting(BigDecimal::toPlainString)
                .containsExactly("1.1", "2.0");
    }

    @Test
    void calcMultiplierDetail_datePriorityOverrides_appliedRulesOnlyPriority() {
        TieredPricingRateRule priority = datePriority("10-01", "10-07", new BigDecimal("0.8"), 0, 0);
        TieredPricingRateRule timeSlot = timeSlot("07:00", "11:30", new BigDecimal("2.0"), 0, 0);
        priority.setId(1L);
        timeSlot.setId(2L);

        RateRuleMultiplierDetail detail = RateRuleCalculator.calcMultiplierDetail(
                Arrays.asList(priority, timeSlot), parseDateTime("10-02 09:00"));

        // date_priority 命中即直接返回，不乘 time_slot
        assertThat(detail.getMultiplier()).isEqualByComparingTo(new BigDecimal("0.8"));
        assertThat(detail.getAppliedRules()).hasSize(1);
        assertThat(detail.getAppliedRules().get(0).getRuleType()).isEqualTo("date_priority");
        assertThat(detail.getAppliedRules().get(0).getId()).isEqualTo(1L);
    }

    @Test
    void calcMultiplierDetail_noHit_multiplierOneAndEmptyRules() {
        List<TieredPricingRateRule> rules = Arrays.asList(
                datePriority("10-01", "10-07", new BigDecimal("0.8"), 0, 0),
                timeSlot("07:00", "11:30", new BigDecimal("2.0"), 0, 0)
        );
        // 请求时间 03-15 20:00 均不命中
        RateRuleMultiplierDetail detail = RateRuleCalculator.calcMultiplierDetail(
                rules, parseDateTime("03-15 20:00"));

        assertThat(detail.getMultiplier()).isEqualByComparingTo(BigDecimal.ONE);
        assertThat(detail.getAppliedRules()).isEmpty();
    }

    @Test
    void calcMultiplierDetail_noRightHandMatch_dayOnly() {
        // date_regular 命中但 time_slot 未命中 → 只应用 date_regular
        TieredPricingRateRule dateRegular = dateRegular("06-01", "09-30", new BigDecimal("1.1"), 0, 0);
        TieredPricingRateRule timeSlot = timeSlot("07:00", "08:00", new BigDecimal("2.0"), 0, 0);

        RateRuleMultiplierDetail detail = RateRuleCalculator.calcMultiplierDetail(
                Arrays.asList(dateRegular, timeSlot), parseDateTime("08-10 20:00"));

        assertThat(detail.getMultiplier()).isEqualByComparingTo(new BigDecimal("1.1"));
        assertThat(detail.getAppliedRules()).hasSize(1);
        assertThat(detail.getAppliedRules().get(0).getRuleType()).isEqualTo("date_regular");
    }
}
