package com.newapi.yzjs.service.impl;

import com.newapi.yzjs.dto.dashboard.DashboardAdminQuery;
import com.newapi.yzjs.dto.dashboard.DashboardAdminRows;
import com.newapi.yzjs.dto.dashboard.DashboardPageResult;
import com.newapi.yzjs.mapper.DashboardUsageStatsMapper;
import com.newapi.yzjs.service.DashboardAdminUsageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardAdminUsageServiceImpl implements DashboardAdminUsageService {

    private final DashboardUsageStatsMapper mapper;

    public static BigDecimal amountFromRmbQuota(BigDecimal quotaValue) {
        return quotaValue == null ? BigDecimal.ZERO : quotaValue;
    }

    @Override
    public Map<String, Object> getOverview(DashboardAdminQuery query) {
        query.validateTimeRange();
        DashboardAdminRows.AggregateRow aggregate = firstOrEmpty(
                mapper.selectAdminAggregate(query.startDate(), query.endDate(), query.todayDate())
        );
        List<DashboardAdminRows.ModelRow> topModels = mapper.selectAdminTopModels(
                query.startDate(), query.endDate(), query.todayDate(), query.getMetric(), 0, 5
        );
        List<DashboardAdminRows.UserRow> topUsers = mapper.selectAdminTopUsers(
                query.startDate(), query.endDate(), query.todayDate(), null, null, null, query.getMetric(), 0, 5
        );
        List<DashboardAdminRows.RecentCallRow> recentCalls = mapper.selectAdminRecentCalls(
                query.getStartTime(), query.getEndTime(), 0, 5
        );
        enrichAmounts(topModels);
        enrichUserAmounts(topUsers);
        enrichRecentCallAmounts(recentCalls);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("summary", buildOverviewSummary(aggregate, query));
        data.put("platformTrend", mapper.selectAdminTrend(query.startDate(), query.endDate(), query.todayDate(), null));
        data.put("modelDistribution", topModels);
        data.put("recentCalls", recentCalls);
        data.put("topModels", topModels);
        data.put("topUsers", topUsers);
        return data;
    }

    @Override
    public Map<String, Object> getModels(DashboardAdminQuery query) {
        query.validateTimeRange();
        DashboardAdminRows.AggregateRow aggregate = firstOrEmpty(
                mapper.selectAdminAggregate(query.startDate(), query.endDate(), query.todayDate())
        );
        List<DashboardAdminRows.ModelRow> distribution = mapper.selectAdminTopModels(
                query.startDate(), query.endDate(), query.todayDate(), query.getMetric(), 0, 10
        );
        List<DashboardAdminRows.ModelRow> details = mapper.selectAdminModelDetails(
                query.startDate(), query.endDate(), query.todayDate(), query.getModelName(), query.getUsername(), query.getMetric(), 0, 5
        );
        enrichAmounts(distribution);
        enrichAmounts(details);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("summary", buildPeriodSummary(aggregate, query));
        data.put("trend", mapper.selectAdminTrend(query.startDate(), query.endDate(), query.todayDate(), query.getModelName()));
        data.put("distribution", distribution);
        data.put("details", details);
        return data;
    }

    @Override
    public Map<String, Object> getUsers(DashboardAdminQuery query) {
        query.validateTimeRange();
        DashboardAdminRows.AggregateRow aggregate = firstOrEmpty(
                mapper.selectAdminAggregate(query.startDate(), query.endDate(), query.todayDate())
        );
        List<DashboardAdminRows.UserRow> distribution = mapper.selectAdminTopUsers(
                query.startDate(), query.endDate(), query.todayDate(), query.getUsername(), query.getRole(), query.getStatus(), query.getMetric(), 0, 5
        );
        List<DashboardAdminRows.UserRow> ranking = mapper.selectAdminTopUsers(
                query.startDate(), query.endDate(), query.todayDate(), query.getUsername(), query.getRole(), query.getStatus(), query.getMetric(), 0, 5
        );
        enrichUserAmounts(distribution);
        enrichUserAmounts(ranking);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("summary", buildPeriodSummary(aggregate, query));
        data.put("activityTrend", mapper.selectAdminUserTrend(query.startDate(), query.endDate(), query.todayDate()));
        data.put("distribution", distribution);
        data.put("ranking", ranking);
        return data;
    }

    @Override
    public DashboardPageResult<?> getRecentCalls(DashboardAdminQuery query) {
        query.validateTimeRange();
        List<DashboardAdminRows.RecentCallRow> items = mapper.selectAdminRecentCalls(
                query.getStartTime(), query.getEndTime(), query.offset(), query.getSize()
        );
        enrichRecentCallAmounts(items);
        long total = number(mapper.countAdminRecentCalls(query.getStartTime(), query.getEndTime()));
        return DashboardPageResult.of(items, total, query.getPage(), query.getSize());
    }

    @Override
    public DashboardPageResult<?> getTopModels(DashboardAdminQuery query) {
        query.validateTimeRange();
        List<DashboardAdminRows.ModelRow> items = mapper.selectAdminTopModels(
                query.startDate(), query.endDate(), query.todayDate(), query.getMetric(), query.offset(), query.getSize()
        );
        enrichAmounts(items);
        long total = number(mapper.countAdminTopModels(query.startDate(), query.endDate(), query.todayDate()));
        return DashboardPageResult.of(items, total, query.getPage(), query.getSize());
    }

    @Override
    public DashboardPageResult<?> getTopUsers(DashboardAdminQuery query) {
        return getUserPage(query);
    }

    @Override
    public DashboardPageResult<?> getModelDetails(DashboardAdminQuery query) {
        query.validateTimeRange();
        List<DashboardAdminRows.ModelRow> items = mapper.selectAdminModelDetails(
                query.startDate(), query.endDate(), query.todayDate(),
                query.getModelName(), query.getUsername(), query.getMetric(), query.offset(), query.getSize()
        );
        enrichAmounts(items);
        long total = number(mapper.countAdminModelDetails(
                query.startDate(), query.endDate(), query.todayDate(), query.getModelName(), query.getUsername()
        ));
        return DashboardPageResult.of(items, total, query.getPage(), query.getSize());
    }

    @Override
    public DashboardPageResult<?> getUserDistribution(DashboardAdminQuery query) {
        return getUserPage(query);
    }

    @Override
    public DashboardPageResult<?> getUserRanking(DashboardAdminQuery query) {
        return getUserPage(query);
    }

    private DashboardPageResult<?> getUserPage(DashboardAdminQuery query) {
        query.validateTimeRange();
        List<DashboardAdminRows.UserRow> items = mapper.selectAdminTopUsers(
                query.startDate(), query.endDate(), query.todayDate(),
                query.getUsername(), query.getRole(), query.getStatus(), query.getMetric(), query.offset(), query.getSize()
        );
        enrichUserAmounts(items);
        long total = number(mapper.countAdminTopUsers(
                query.startDate(), query.endDate(), query.todayDate(), query.getUsername(), query.getRole(), query.getStatus()
        ));
        return DashboardPageResult.of(items, total, query.getPage(), query.getSize());
    }

    private Map<String, Object> buildOverviewSummary(DashboardAdminRows.AggregateRow aggregate, DashboardAdminQuery query) {
        return buildSummary(aggregate, query, amount(mapper.sumAdminUsedQuotaAmount()), "按全平台用户历史已用金额汇总，当前业务口径为人民币额度");
    }

    private Map<String, Object> buildPeriodSummary(DashboardAdminRows.AggregateRow aggregate, DashboardAdminQuery query) {
        return buildSummary(aggregate, query, zero(aggregate.getQuotaUsed()), "按当前筛选期用量汇总，当前业务口径为人民币额度");
    }

    private Map<String, Object> buildSummary(
            DashboardAdminRows.AggregateRow aggregate,
            DashboardAdminQuery query,
            BigDecimal amount,
            String amountNote
    ) {
        BigDecimal totalQuota = zero(aggregate.getQuotaUsed());
        long totalRequests = number(aggregate.getRequestCount());
        long activeUsers = number(mapper.countAdminActiveUsers(query.startDate(), query.endDate(), query.todayDate()));
        long consumingUsers = number(mapper.countAdminConsumingUsers(query.startDate(), query.endDate(), query.todayDate()));
        BigDecimal avgQuotaPerActiveUser = activeUsers > 0
                ? totalQuota.divide(BigDecimal.valueOf(activeUsers), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        BigDecimal avgAmountPerActiveUser = avgQuotaPerActiveUser;
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalRequests", totalRequests);
        summary.put("totalQuota", totalQuota);
        summary.put("amountEstimate", amount);
        summary.put("amountEstimateUnit", "元");
        summary.put("amountEstimateNote", amountNote);
        summary.put("totalBalance", amount(mapper.sumAdminRemainingQuotaAmount()));
        summary.put("totalTokens", number(aggregate.getTokenUsed()));
        summary.put("promptTokens", number(aggregate.getPromptTokens()));
        summary.put("completionTokens", number(aggregate.getCompletionTokens()));
        summary.put("successCount", number(aggregate.getSuccessCount()));
        summary.put("failCount", number(aggregate.getFailCount()));
        summary.put("avgResponseTime", aggregate.getAvgResponseTime());
        summary.put("activeUsers", activeUsers);
        summary.put("newUsers", number(mapper.countAdminNewUsers(query.getStartTime(), query.getEndTime())));
        summary.put("consumingUsers", consumingUsers);
        summary.put("usedModels", number(mapper.countAdminUsedModels(query.startDate(), query.endDate(), query.todayDate())));
        summary.put("avgRequestsPerActiveUser", activeUsers > 0 ? BigDecimal.valueOf(totalRequests).divide(BigDecimal.valueOf(activeUsers), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        summary.put("avgQuotaPerActiveUser", avgQuotaPerActiveUser);
        summary.put("avgAmountPerActiveUser", avgAmountPerActiveUser);
        summary.put("totalUsers", number(mapper.countAdminTotalUsers()));
        summary.put("totalApiKeys", number(mapper.countAdminTotalTokens()));
        summary.put("enabledApiKeys", number(mapper.countAdminEnabledTokens()));
        summary.put("enabledChannels", number(mapper.countAdminEnabledChannels()));
        return summary;
    }

    private DashboardAdminRows.AggregateRow firstOrEmpty(List<DashboardAdminRows.AggregateRow> rows) {
        return rows != null && !rows.isEmpty() ? rows.get(0) : new DashboardAdminRows.AggregateRow();
    }

    private void enrichAmounts(List<DashboardAdminRows.ModelRow> rows) {
        if (rows == null) {
            return;
        }
        for (DashboardAdminRows.ModelRow row : rows) {
            row.setAmountEstimate(amount(row.getQuotaUsed()));
        }
    }

    private void enrichUserAmounts(List<DashboardAdminRows.UserRow> rows) {
        if (rows == null) {
            return;
        }
        for (DashboardAdminRows.UserRow row : rows) {
            row.setAmountEstimate(amount(row.getQuotaUsed()));
        }
    }

    private void enrichRecentCallAmounts(List<DashboardAdminRows.RecentCallRow> rows) {
        if (rows == null) {
            return;
        }
        for (DashboardAdminRows.RecentCallRow row : rows) {
            row.setAmountEstimate(amount(row.getQuota()));
        }
    }

    private BigDecimal amount(BigDecimal quota) {
        return amountFromRmbQuota(quota);
    }

    private static long number(Long value) {
        return value == null ? 0L : value;
    }

    private static BigDecimal zero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
