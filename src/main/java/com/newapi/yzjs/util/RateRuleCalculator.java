package com.newapi.yzjs.util;

import com.newapi.yzjs.entity.TieredPricingRateRule;
import com.newapi.yzjs.entity.dto.RateRuleMultiplierDetail;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

/**
 * 费率规则计算工具类
 * <p>
 * 根据费率规则（时段、日期优先、常规日期）计算总费率系数。
 * 支持跨天时间区间和跨年日期区间。
 * </p>
 * <p>
 * 设计原则：
 * <ul>
 *   <li>无状态工具类，所有方法均为静态方法，线程安全</li>
 *   <li>不依赖Spring容器，可独立单元测试</li>
 *   <li>防御式编程：null/空列表均安全返回，不抛出异常</li>
 *   <li>全程使用BigDecimal高精度计算，保留6位小数，四舍五入</li>
 * </ul>
 * </p>
 *
 * @author New API Team
 */
@Slf4j
public class RateRuleCalculator {

    /** 计算结果保留小数位数 */
    private static final int SCALE = 6;

    /** 舍入模式：四舍五入 */
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    /**
     * 私有构造函数，禁止实例化
     */
    private RateRuleCalculator() {
    }

    /**
     * 计算费率规则总系数
     * <p>
     * 委托 {@link #calcMultiplierDetail} 计算，仅返回其中的组合系数 multiplier，
     * 行为与历史实现完全一致（全程 BigDecimal、保留 6 位小数、异常降级返回 1.0）。
     * </p>
     *
     * @param rules      所有费率规则（包含停用的，方法内部过滤 status=1）
     * @param settleTime 结算时间，null 时用当前时间
     * @return 总费率系数
     */
    public static BigDecimal calcTotalMultiplier(List<TieredPricingRateRule> rules, Date settleTime) {
        return calcMultiplierDetail(rules, settleTime).getMultiplier();
    }

    /**
     * 计算费率规则组合系数与实际参与组合的命中规则明细
     * <p>
     * 与 {@link #calcTotalMultiplier}（历史实现）使用完全相同的命中判定逻辑：
     * <ul>
     *   <li>过滤 status=1 启用规则；settleTime 为 null 时使用当前时间</li>
     *   <li>date_priority 命中时，取 priority 最大（相同取 sortOrder 最小）的一条，
     *       appliedRules 仅含该条，multiplier 即该条 rateMultiplier</li>
     *   <li>否则取命中的 date_regular 最优与 time_slot 最优各至多一条（均未命中则为空），
     *       appliedRules 顺序为 [date_regular, time_slot]，multiplier 为这些规则
     *       rateMultiplier 的乘积（rateMultiplier 为 null 的规则按 1.0 处理，不参与相乘）</li>
     *   <li>无命中时 multiplier 为 1.0、appliedRules 为空列表</li>
     *   <li>结果均保留 6 位小数，四舍五入（HALF_UP）</li>
     * </ul>
     * </p>
     *
     * @param rules      所有费率规则（包含停用的，方法内部过滤 status=1）
     * @param settleTime 结算时间，null 时用当前时间
     * @return 组合系数与命中规则明细；null/空/异常时 multiplier=1.0、appliedRules 为空列表
     */
    public static RateRuleMultiplierDetail calcMultiplierDetail(List<TieredPricingRateRule> rules, Date settleTime) {
        try {
            // 防御：rules 为 null 或空，返回 multiplier=1.0、空列表
            if (rules == null || rules.isEmpty()) {
                return RateRuleMultiplierDetail.builder()
                        .multiplier(BigDecimal.ONE)
                        .appliedRules(Collections.emptyList())
                        .build();
            }

            // settleTime 为 null 时用当前时间
            Date effectiveTime = settleTime != null ? settleTime : new Date();

            // 提取日期和时间字符串
            String todayMMdd = formatDate(effectiveTime);
            String nowHHmm = formatTime(effectiveTime);

            // 1. 过滤 status=1 的启用规则
            List<TieredPricingRateRule> enabledRules = new ArrayList<>();
            for (TieredPricingRateRule rule : rules) {
                if (rule != null && Integer.valueOf(1).equals(rule.getStatus())) {
                    enabledRules.add(rule);
                }
            }
            if (enabledRules.isEmpty()) {
                return RateRuleMultiplierDetail.builder()
                        .multiplier(BigDecimal.ONE)
                        .appliedRules(Collections.emptyList())
                        .build();
            }

            // 2. 收集 date_priority 命中规则
            List<TieredPricingRateRule> hitDatePriority = new ArrayList<>();
            for (TieredPricingRateRule rule : enabledRules) {
                if ("date_priority".equals(rule.getRuleType()) && isDateHit(rule, todayMMdd)) {
                    hitDatePriority.add(rule);
                }
            }

            // 3. 如果有 date_priority 命中，取最优一条，appliedRules 仅含该条，multiplier 即其 rateMultiplier
            if (!hitDatePriority.isEmpty()) {
                TieredPricingRateRule best = pickBest(hitDatePriority);
                BigDecimal multiplier = best.getRateMultiplier() != null ? best.getRateMultiplier() : BigDecimal.ONE;
                return RateRuleMultiplierDetail.builder()
                        .multiplier(multiplier.setScale(SCALE, ROUNDING_MODE))
                        .appliedRules(Collections.singletonList(toAppliedRateRule(best)))
                        .build();
            }

            // 4. 否则收集命中的 date_regular 最优与 time_slot 最优各至多一条，顺序 [date_regular, time_slot]

            List<RateRuleMultiplierDetail.AppliedRateRule> appliedRules = new ArrayList<>();
            BigDecimal multiplier = BigDecimal.ONE;

            // dateRegularMp：找命中且 priority 最高的 date_regular，未命中跳过
            List<TieredPricingRateRule> hitDateRegular = filterHit(enabledRules, "date_regular", todayMMdd, nowHHmm);
            if (!hitDateRegular.isEmpty()) {
                TieredPricingRateRule best = pickBest(hitDateRegular);
                appliedRules.add(toAppliedRateRule(best));
                if (best.getRateMultiplier() != null) {
                    multiplier = multiplier.multiply(best.getRateMultiplier());
                }
            }

            // timeSlotMp：找命中且 priority 最高的 time_slot，未命中跳过
            List<TieredPricingRateRule> hitTimeSlot = filterHit(enabledRules, "time_slot", todayMMdd, nowHHmm);
            if (!hitTimeSlot.isEmpty()) {
                TieredPricingRateRule best = pickBest(hitTimeSlot);
                appliedRules.add(toAppliedRateRule(best));
                if (best.getRateMultiplier() != null) {
                    multiplier = multiplier.multiply(best.getRateMultiplier());
                }
            }

            // 5. 返回 multiplier，全程保留 6 位小数
            return RateRuleMultiplierDetail.builder()
                    .multiplier(multiplier.setScale(SCALE, ROUNDING_MODE))
                    .appliedRules(appliedRules)
                    .build();

        } catch (Exception e) {
            log.error("计算费率规则组合系数明细异常", e);
            return RateRuleMultiplierDetail.builder()
                    .multiplier(BigDecimal.ONE)
                    .appliedRules(Collections.emptyList())
                    .build();
        }
    }

    /**
     * 将费率规则实体转换为命中规则明细行
     *
     * @param rule 费率规则
     * @return 明细行
     */
    private static RateRuleMultiplierDetail.AppliedRateRule toAppliedRateRule(TieredPricingRateRule rule) {
        return RateRuleMultiplierDetail.AppliedRateRule.builder()
                .id(rule.getId())
                .ruleName(rule.getRuleName())
                .ruleType(rule.getRuleType())
                .rateMultiplier(rule.getRateMultiplier())
                .build();
    }

    /**
     * 判断日期是否命中 date 规则（date_priority 和 date_regular 共用）
     * <p>
     * 比较 todayMMdd 与 rule.getStartDate() 和 rule.getEndDate()：
     * - 若 endDate <= startDate（如 12-20~01-05），视为跨年：命中条件为 today >= startDate || today <= endDate
     * - 否则不跨年：命中条件为 startDate <= today <= endDate（闭区间）
     * - 日期格式 MM-dd，字符串比较即可
     * </p>
     *
     * @param rule      费率规则
     * @param todayMMdd 当前日期 MM-dd
     * @return 是否命中
     */
    static boolean isDateHit(TieredPricingRateRule rule, String todayMMdd) {
        if (rule == null || todayMMdd == null) {
            return false;
        }
        String startDate = rule.getStartDate();
        String endDate = rule.getEndDate();
        if (startDate == null || endDate == null) {
            return false;
        }

        if (endDate.compareTo(startDate) <= 0) {
            // 跨年：today >= startDate || today <= endDate
            return todayMMdd.compareTo(startDate) >= 0 || todayMMdd.compareTo(endDate) <= 0;
        } else {
            // 不跨年：startDate <= today <= endDate
            return todayMMdd.compareTo(startDate) >= 0 && todayMMdd.compareTo(endDate) <= 0;
        }
    }

    /**
     * 判断时间是否命中 time_slot 规则
     * <p>
     * 比较 nowHHmm 与 rule.getStartTime() 和 rule.getEndTime()：
     * - 若 endTime <= startTime（如 22:00~06:00），视为跨天：命中条件为 now >= startTime || now <= endTime
     * - 否则不跨天：命中条件为 startTime <= now <= endTime（闭区间）
     * - 时间格式 HH:mm，字符串比较即可
     * </p>
     *
     * @param rule    费率规则
     * @param nowHHmm 当前时间 HH:mm
     * @return 是否命中
     */
    static boolean isTimeHit(TieredPricingRateRule rule, String nowHHmm) {
        if (rule == null || nowHHmm == null) {
            return false;
        }
        String startTime = rule.getStartTime();
        String endTime = rule.getEndTime();
        if (startTime == null || endTime == null) {
            return false;
        }

        if (endTime.compareTo(startTime) <= 0) {
            // 跨天：now >= startTime || now <= endTime
            return nowHHmm.compareTo(startTime) >= 0 || nowHHmm.compareTo(endTime) <= 0;
        } else {
            // 不跨天：startTime <= now <= endTime
            return nowHHmm.compareTo(startTime) >= 0 && nowHHmm.compareTo(endTime) <= 0;
        }
    }

    /**
     * 同类型多条命中时选最优：priority DESC, sortOrder ASC，返回第一条
     *
     * @param candidates 候选规则列表（非空）
     * @return 最优规则
     */
    static TieredPricingRateRule pickBest(List<TieredPricingRateRule> candidates) {
        candidates.sort((a, b) -> {
            int pa = a.getPriority() != null ? a.getPriority() : 0;
            int pb = b.getPriority() != null ? b.getPriority() : 0;
            if (pb != pa) {
                return Integer.compare(pb, pa); // priority DESC
            }
            int sa = a.getSortOrder() != null ? a.getSortOrder() : 0;
            int sb = b.getSortOrder() != null ? b.getSortOrder() : 0;
            return Integer.compare(sa, sb); // sortOrder ASC
        });
        return candidates.get(0);
    }

    /**
     * 过滤出指定类型中命中的规则列表
     *
     * @param enabledRules 已启用的规则列表
     * @param type         规则类型（time_slot / date_regular）
     * @param todayMMdd    当前日期 MM-dd
     * @param nowHHmm      当前时间 HH:mm
     * @return 命中的规则列表
     */
    private static List<TieredPricingRateRule> filterHit(List<TieredPricingRateRule> enabledRules,
                                                          String type, String todayMMdd, String nowHHmm) {
        List<TieredPricingRateRule> hit = new ArrayList<>();
        for (TieredPricingRateRule rule : enabledRules) {
            if (!type.equals(rule.getRuleType())) {
                continue;
            }
            boolean matched;
            if ("time_slot".equals(type)) {
                matched = isTimeHit(rule, nowHHmm);
            } else {
                // date_regular 使用日期匹配
                matched = isDateHit(rule, todayMMdd);
            }
            if (matched) {
                hit.add(rule);
            }
        }
        return hit;
    }

    /**
     * 格式化日期为 MM-dd
     */
    private static String formatDate(Date date) {
        return new SimpleDateFormat("MM-dd").format(date);
    }

    /**
     * 格式化时间为 HH:mm
     */
    private static String formatTime(Date date) {
        return new SimpleDateFormat("HH:mm").format(date);
    }
}
