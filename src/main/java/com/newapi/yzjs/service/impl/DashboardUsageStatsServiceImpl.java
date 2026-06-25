package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.entity.DashboardUsageStats;
import com.newapi.yzjs.entity.QuotaData;
import com.newapi.yzjs.entity.User;
import com.newapi.yzjs.mapper.DashboardUsageStatsMapper;
import com.newapi.yzjs.mapper.QuotaDataMapper;
import com.newapi.yzjs.service.IDashboardUsageStatsService;
import com.newapi.yzjs.service.ITokenService;
import com.newapi.yzjs.service.IUserService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardUsageStatsServiceImpl
        extends ServiceImpl<DashboardUsageStatsMapper, DashboardUsageStats>
        implements IDashboardUsageStatsService {

    private final DashboardUsageStatsMapper dashboardUsageStatsMapper;
    private final QuotaDataMapper quotaDataMapper;
    private final IUserService userService;
    private final ITokenService tokenService;
    private final DataSource dataSource;

    @PostConstruct
    public void initTable() {
        String ddl = "CREATE TABLE IF NOT EXISTS `dashboard_usage_stats` ("
                + "  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',"
                + "  `user_id` bigint(20) NOT NULL COMMENT '用户ID',"
                + "  `username` varchar(64) DEFAULT NULL COMMENT '用户名',"
                + "  `model_name` varchar(128) DEFAULT NULL COMMENT '模型名称',"
                + "  `stat_date` date NOT NULL COMMENT '统计日期',"
                + "  `stat_year` int(11) DEFAULT NULL COMMENT '年',"
                + "  `stat_month` int(11) DEFAULT NULL COMMENT '月',"
                + "  `stat_day` int(11) DEFAULT NULL COMMENT '日',"
                + "  `granularity` varchar(16) NOT NULL DEFAULT 'day' COMMENT '聚合粒度：day',"
                + "  `request_count` bigint(20) DEFAULT '0' COMMENT '请求次数',"
                + "  `quota_used` decimal(20, 8) DEFAULT '0.00000000' COMMENT '消耗额度',"
                + "  `token_used` bigint(20) DEFAULT '0' COMMENT 'Token总量',"
                + "  `prompt_tokens` bigint(20) DEFAULT '0' COMMENT '输入Token',"
                + "  `completion_tokens` bigint(20) DEFAULT '0' COMMENT '输出Token',"
                + "  `success_count` bigint(20) DEFAULT '0' COMMENT '成功次数',"
                + "  `fail_count` bigint(20) DEFAULT '0' COMMENT '失败次数',"
                + "  `avg_response_time` decimal(10, 2) DEFAULT '0.00' COMMENT '平均响应时间(ms)',"
                + "  `created_at` bigint(20) DEFAULT NULL COMMENT '创建时间',"
                + "  `updated_at` bigint(20) DEFAULT NULL COMMENT '更新时间',"
                + "  PRIMARY KEY (`id`),"
                + "  UNIQUE KEY `uk_user_model_date_gran` (`user_id`, `model_name`, `stat_date`, `granularity`),"
                + "  KEY `idx_user_date` (`user_id`, `stat_date`),"
                + "  KEY `idx_user_model` (`user_id`, `model_name`)"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='数据看板用量统计表'";
        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(ddl);
            log.info("[Dashboard] Table 'dashboard_usage_stats' initialized successfully");
        } catch (Exception e) {
            log.warn("[Dashboard] Could not initialize table (may already exist): {}", e.getMessage());
        }
        // 一次性回填历史数据
        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("SET sql_mode=(SELECT REPLACE(@@sql_mode,'ONLY_FULL_GROUP_BY',''))");
            int rows = stmt.executeUpdate("INSERT INTO dashboard_usage_stats ("
                    + "  user_id, username, model_name, stat_date, stat_year, stat_month, stat_day,"
                    + "  granularity, request_count, quota_used, token_used, created_at, updated_at"
                    + ") SELECT"
                    + "  q.user_id, MAX(q.username), q.model_name,"
                    + "  DATE_FORMAT(FROM_UNIXTIME(q.created_at), '%Y-%m-%d'),"
                    + "  YEAR(FROM_UNIXTIME(q.created_at)),"
                    + "  MONTH(FROM_UNIXTIME(q.created_at)),"
                    + "  DAY(FROM_UNIXTIME(q.created_at)),"
                    + "  'day', SUM(q.count), SUM(q.quota), SUM(q.token_used),"
                    + "  UNIX_TIMESTAMP(), UNIX_TIMESTAMP()"
                    + " FROM quota_data q WHERE q.user_id IS NOT NULL"
                    + " GROUP BY q.user_id, q.model_name, DATE_FORMAT(FROM_UNIXTIME(q.created_at), '%Y-%m-%d')"
                    + " ON DUPLICATE KEY UPDATE"
                    + "  request_count = VALUES(request_count), quota_used = VALUES(quota_used),"
                    + "  token_used = VALUES(token_used), updated_at = UNIX_TIMESTAMP()");
            log.info("[Dashboard] Backfilled {} rows of historical data", rows);
        } catch (Exception e) {
            log.warn("[Dashboard] Could not backfill historical data: {}", e.getMessage());
        }
    }

    private static final long SECONDS_PER_DAY = 86400L;
    private static final ZoneId DEFAULT_ZONE = ZoneId.systemDefault();
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    public Map<String, Object> getOverviewData(Long userId, Long startTime, Long endTime) {
        String startDate = epochSecondToDateStr(startTime);
        String endDate = epochSecondToDateStr(endTime);

        // 1. 从 dashboard_usage_stats 查询历史趋势，并用 quota_data 覆盖今天的实时数据。
        List<QuotaData> realtimeData = selectRealtimeData(userId, startTime, endTime);
        List<Map<String, Object>> trendByModel = buildModelTrend(userId, startDate, endDate, null, realtimeData);
        List<Map<String, Object>> modelDistribution = buildModelDistribution(trendByModel);

        // 2. 查询用户余额和已用额度
        User user = userService.getById(userId);
        BigDecimal balance = user != null && user.getQuota() != null ? user.getQuota() : BigDecimal.ZERO;
        BigDecimal usedQuota = user != null && user.getUsedQuota() != null ? user.getUsedQuota() : BigDecimal.ZERO;

        // 3. 查询 API Key 数量
        long tokenCount = tokenService.countUserTokens(userId);
        long enabledTokenCount = tokenService.countEnabledUserTokens(userId);

        List<Map<String, Object>> tokenTrend = buildTokenTrend(trendByModel);
        List<Map<String, Object>> recentUsage = buildRecentUsage(userId, startTime, endTime);
        QuotaAggregate overviewTotal = sumDistribution(modelDistribution);

        // 6. 组装返回数据
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalRequests", overviewTotal.requestCount);
        result.put("totalQuota", overviewTotal.quotaUsed);
        result.put("totalTokens", overviewTotal.tokenUsed);
        result.put("balance", balance);
        result.put("usedQuota", usedQuota);
        result.put("tokenCount", tokenCount);
        result.put("enabledTokenCount", enabledTokenCount);
        result.put("modelDistribution", modelDistribution);
        result.put("tokenTrend", tokenTrend);
        result.put("recentUsage", recentUsage);
        result.put("startDate", startDate);
        result.put("endDate", endDate);

        return result;
    }

    @Override
    public Map<String, Object> getModelAnalysis(Long userId, Long startTime, Long endTime,
                                                  String modelName, Integer page, Integer size) {
        String startDate = epochSecondToDateStr(startTime);
        String endDate = epochSecondToDateStr(endTime);
        int pageNum = (page != null && page > 0) ? page : 1;
        int pageSize = (size != null && size > 0) ? size : 20;
        int offset = (pageNum - 1) * pageSize;

        // 1. 从 dashboard_usage_stats 查询历史趋势，并用 quota_data 覆盖今天的实时数据。
        List<QuotaData> realtimeData = selectRealtimeData(userId, startTime, endTime);
        List<Map<String, Object>> trend = buildModelTrend(userId, startDate, endDate, modelName, realtimeData);
        List<Map<String, Object>> distribution = buildModelDistribution(trend);

        // 5. 查询分页明细（仅历史表，quota_data 无 promptTokens/completionTokens 等详细字段）
        List<DashboardUsageStats> detailsStats = dashboardUsageStatsMapper
                .selectDetailsByUserId(userId, startDate, endDate, modelName, offset, pageSize);

        List<Map<String, Object>> details = new ArrayList<>();
        for (DashboardUsageStats stat : detailsStats) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", stat.getId());
            item.put("modelName", stat.getModelName());
            item.put("statDate", stat.getStatDate());
            item.put("requestCount", getLongValue(stat.getRequestCount()));
            item.put("quotaUsed", getBigDecimalValue(stat.getQuotaUsed()));
            item.put("tokenUsed", getLongValue(stat.getTokenUsed()));
            item.put("promptTokens", getLongValue(stat.getPromptTokens()));
            item.put("completionTokens", getLongValue(stat.getCompletionTokens()));
            item.put("successCount", getLongValue(stat.getSuccessCount()));
            item.put("failCount", getLongValue(stat.getFailCount()));
            item.put("avgResponseTime", getBigDecimalValue(stat.getAvgResponseTime()));
            details.add(item);
        }

        // 6. 统计总数（仅历史表明细）
        Long totalCount = dashboardUsageStatsMapper
                .countDetailsByUserId(userId, startDate, endDate, modelName);
        long total = totalCount != null ? totalCount : 0L;
        QuotaAggregate modelTotal = sumDistribution(distribution);

        // 7. 组装返回
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("summary", Map.of(
                "totalRequests", modelTotal.requestCount,
                "totalQuota", modelTotal.quotaUsed,
                "totalTokens", modelTotal.tokenUsed
        ));
        result.put("distribution", distribution);
        result.put("trend", trend);
        result.put("details", details);
        result.put("total", total);
        result.put("page", pageNum);
        result.put("size", pageSize);

        return result;
    }

    @Override
    public Map<String, Object> getUserAnalysis(Long userId, Long startTime, Long endTime) {
        String startDate = epochSecondToDateStr(startTime);
        String endDate = epochSecondToDateStr(endTime);

        // 1. 从 quota_data 查询今日实时数据，用于覆盖聚合表里的今天数据。
        List<QuotaData> realtimeData = selectRealtimeData(userId, startTime, endTime);

        // 3. 合并统计数据
        int totalDays = 0;

        long totalRequests;
        BigDecimal totalQuota;
        long totalTokens;

        List<Map<String, Object>> trendByModel = buildModelTrend(userId, startDate, endDate, null, realtimeData);
        List<Map<String, Object>> activityTrend = buildTokenTrend(trendByModel);
        totalDays = activityTrend.size();

        QuotaAggregate userTotal = sumDistribution(activityTrend);
        totalRequests = userTotal.requestCount;
        totalQuota = userTotal.quotaUsed;
        totalTokens = userTotal.tokenUsed;

        // 5. 模型偏好（与活动趋势共用同一套合并口径）
        List<Map<String, Object>> modelPreference = new ArrayList<>();
        for (Map<String, Object> modelItem : buildModelDistribution(trendByModel)) {
            long reqCount = getNumberValue(modelItem.get("requestCount"));
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("modelName", modelItem.get("modelName"));
            item.put("requestCount", reqCount);
            item.put("quotaUsed", modelItem.get("quotaUsed"));
            item.put("tokenUsed", modelItem.get("tokenUsed"));
            if (totalRequests > 0) {
                double pct = BigDecimal.valueOf(reqCount)
                        .multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(totalRequests), 1, RoundingMode.HALF_UP)
                        .doubleValue();
                item.put("percentage", pct);
            } else {
                item.put("percentage", 0.0);
            }
            modelPreference.add(item);
        }

        // 6. 计算日平均值（基于合并后的总数据）
        long avgDailyRequests = totalDays > 0 ? totalRequests / totalDays : 0;
        BigDecimal avgDailyQuota = totalDays > 0
                ? totalQuota.divide(BigDecimal.valueOf(totalDays), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        BigDecimal avgQuotaPerRequest = totalRequests > 0
                ? totalQuota.divide(BigDecimal.valueOf(totalRequests), 4, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // 7. 生成行为摘要（基于合并后的数据）
        long days = (endTime - startTime) / SECONDS_PER_DAY;
        List<String> insights = new ArrayList<>();
        if (totalRequests > 0) {
            insights.add("近 " + days + " 天您共调用 " + formatNumber(totalRequests) + " 次，消耗 "
                    + totalQuota.setScale(2, RoundingMode.HALF_UP) + " 额度");
        }

        // 主要使用的模型（基于合并后的模型偏好列表）
        if (!modelPreference.isEmpty()) {
            Map<String, Object> topModel = modelPreference.get(0);
            long topCount = (Long) topModel.get("requestCount");
            if (totalRequests > 0) {
                String percentage = BigDecimal.valueOf(topCount)
                        .multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(totalRequests), 1, RoundingMode.HALF_UP)
                        .toString();
                insights.add("主要使用 " + topModel.get("modelName") + "，占总调用量 " + percentage + "%");
            }
        }

        // 余额估算
        User user = userService.getById(userId);
        BigDecimal balance = user != null && user.getQuota() != null ? user.getQuota() : BigDecimal.ZERO;
        if (avgQuotaPerRequest.compareTo(BigDecimal.ZERO) > 0 && balance.compareTo(BigDecimal.ZERO) > 0) {
            long estimatedCalls = balance.divide(avgQuotaPerRequest, 0, RoundingMode.DOWN).longValue();
            insights.add("当前余额可继续支持约 " + formatNumber(estimatedCalls) + " 次平均调用");
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("summary", Map.of(
                "totalRequests", totalRequests,
                "totalQuota", totalQuota,
                "totalTokens", totalTokens,
                "activeDays", totalDays,
                "avgDailyRequests", avgDailyRequests,
                "avgDailyQuota", avgDailyQuota
        ));
        result.put("activityTrend", activityTrend);
        result.put("modelPreference", modelPreference);
        result.put("insights", insights);

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void aggregateDailyData(String statDate) {
        log.info("开始聚合日期 {} 的 quota_data 数据到 dashboard_usage_stats", statDate);
        dashboardUsageStatsMapper.aggregateFromQuotaData(statDate);
        log.info("日期 {} 的聚合完成", statDate);
    }

    // ==================== 内部辅助方法 ====================

    /**
     * 将纪元秒时间戳转换为 yyyy-MM-dd 格式日期字符串
     */
    private String epochSecondToDateStr(Long epochSecond) {
        if (epochSecond == null) {
            return null;
        }
        return Instant.ofEpochSecond(epochSecond)
                .atZone(DEFAULT_ZONE)
                .toLocalDate()
                .format(DATE_FMT);
    }

    /**
     * 获取今天 00:00:00 的纪元秒
     */
    private long getTodayStartEpochSecond() {
        return LocalDate.now(DEFAULT_ZONE)
                .atStartOfDay(DEFAULT_ZONE)
                .toEpochSecond();
    }

    private List<QuotaData> selectRealtimeData(Long userId, Long startTime, Long endTime) {
        long todayStart = getTodayStartEpochSecond();
        long todayEnd = todayStart + SECONDS_PER_DAY;
        if (endTime == null || endTime < todayStart || startTime == null || startTime >= todayEnd) {
            return List.of();
        }
        long queryStart = Math.max(startTime, todayStart);
        long queryEnd = Math.min(endTime, todayEnd - 1);
        return quotaDataMapper.selectQuotaDataByUserId(userId, queryStart, queryEnd);
    }

    private List<Map<String, Object>> buildModelTrend(Long userId, String startDate, String endDate,
                                                       String modelName, List<QuotaData> realtimeData) {
        List<DashboardUsageStats> trendStats = dashboardUsageStatsMapper
                .selectTrendByUserId(userId, startDate, endDate, modelName);

        List<Map<String, Object>> trend = new ArrayList<>();
        for (DashboardUsageStats stat : trendStats) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("date", stat.getStatDate());
            item.put("modelName", stat.getModelName());
            item.put("requestCount", getLongValue(stat.getRequestCount()));
            item.put("quotaUsed", getBigDecimalValue(stat.getQuotaUsed()));
            item.put("tokenUsed", getLongValue(stat.getTokenUsed()));
            trend.add(item);
        }

        Map<String, QuotaAggregate> realtimeModelMap = groupRealtimeByModel(realtimeData, modelName);
        if (!realtimeModelMap.isEmpty()) {
            String todayStr = epochSecondToDateStr(getTodayStartEpochSecond());
            for (Map.Entry<String, QuotaAggregate> entry : realtimeModelMap.entrySet()) {
                Map<String, Object> todayItem = findTrendItem(trend, todayStr, entry.getKey());
                if (todayItem == null) {
                    todayItem = new LinkedHashMap<>();
                    todayItem.put("date", todayStr);
                    todayItem.put("modelName", entry.getKey());
                    trend.add(todayItem);
                }
                todayItem.put("requestCount", entry.getValue().requestCount);
                todayItem.put("quotaUsed", entry.getValue().quotaUsed);
                todayItem.put("tokenUsed", entry.getValue().tokenUsed);
            }
        }

        return trend;
    }

    private List<Map<String, Object>> buildTokenTrend(List<Map<String, Object>> trendByModel) {
        Map<String, QuotaAggregate> trendByDate = new LinkedHashMap<>();
        for (Map<String, Object> item : trendByModel) {
            String date = String.valueOf(item.get("date"));
            QuotaAggregate agg = trendByDate.computeIfAbsent(date, key -> new QuotaAggregate());
            agg.requestCount += getNumberValue(item.get("requestCount"));
            agg.quotaUsed = agg.quotaUsed.add(getBigDecimalObjectValue(item.get("quotaUsed")));
            agg.tokenUsed += getNumberValue(item.get("tokenUsed"));
        }

        List<Map<String, Object>> tokenTrend = new ArrayList<>();
        for (Map.Entry<String, QuotaAggregate> entry : trendByDate.entrySet()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("date", entry.getKey());
            item.put("requestCount", entry.getValue().requestCount);
            item.put("quotaUsed", entry.getValue().quotaUsed);
            item.put("tokenUsed", entry.getValue().tokenUsed);
            tokenTrend.add(item);
        }
        return tokenTrend;
    }

    private List<Map<String, Object>> buildModelDistribution(List<Map<String, Object>> trendByModel) {
        Map<String, QuotaAggregate> distributionMap = new LinkedHashMap<>();
        for (Map<String, Object> item : trendByModel) {
            String modelName = String.valueOf(item.get("modelName"));
            QuotaAggregate agg = distributionMap.computeIfAbsent(modelName, key -> new QuotaAggregate());
            agg.requestCount += getNumberValue(item.get("requestCount"));
            agg.quotaUsed = agg.quotaUsed.add(getBigDecimalObjectValue(item.get("quotaUsed")));
            agg.tokenUsed += getNumberValue(item.get("tokenUsed"));
        }

        List<Map<String, Object>> distribution = new ArrayList<>();
        for (Map.Entry<String, QuotaAggregate> entry : distributionMap.entrySet()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("modelName", entry.getKey());
            item.put("requestCount", entry.getValue().requestCount);
            item.put("quotaUsed", entry.getValue().quotaUsed);
            item.put("tokenUsed", entry.getValue().tokenUsed);
            distribution.add(item);
        }
        return distribution;
    }

    private Map<String, QuotaAggregate> groupRealtimeByModel(List<QuotaData> realtimeData, String modelName) {
        Map<String, QuotaAggregate> realtimeModelMap = new LinkedHashMap<>();
        for (QuotaData qd : realtimeData) {
            String model = qd.getModelName();
            if (modelName != null && !modelName.isEmpty() && !modelName.equals(model)) {
                continue;
            }
            QuotaAggregate agg = realtimeModelMap.computeIfAbsent(model, k -> new QuotaAggregate());
            agg.requestCount += getIntValue(qd.getCount());
            agg.quotaUsed = agg.quotaUsed.add(getBigDecimalValue(qd.getQuota()));
            agg.tokenUsed += getIntValue(qd.getTokenUsed());
        }
        return realtimeModelMap;
    }

    private List<Map<String, Object>> buildRecentUsage(Long userId, Long startTime, Long endTime) {
        List<QuotaData> usageData = quotaDataMapper.selectQuotaDataByUserId(userId, startTime, endTime);
        return usageData.stream()
                .limit(10)
                .map(item -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", item.getId());
                    row.put("modelName", item.getModelName());
                    row.put("createdAt", formatEpochSecond(item.getCreatedAt()));
                    row.put("quota", getBigDecimalValue(item.getQuota()));
                    row.put("tokenUsed", getIntValue(item.getTokenUsed()));
                    return row;
                })
                .collect(Collectors.toList());
    }

    private Map<String, Object> findTrendItem(List<Map<String, Object>> trend, String date, String modelName) {
        for (Map<String, Object> item : trend) {
            if (date.equals(item.get("date")) && modelName.equals(item.get("modelName"))) {
                return item;
            }
        }
        return null;
    }

    private String formatEpochSecond(Long epochSecond) {
        if (epochSecond == null) {
            return "";
        }
        return Instant.ofEpochSecond(epochSecond)
                .atZone(DEFAULT_ZONE)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    private long getLongValue(Long value) {
        return value != null ? value : 0L;
    }

    private int getIntValue(Integer value) {
        return value != null ? value : 0;
    }

    private BigDecimal getBigDecimalValue(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private long getNumberValue(Object value) {
        return value instanceof Number ? ((Number) value).longValue() : 0L;
    }

    private BigDecimal getBigDecimalObjectValue(Object value) {
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        if (value instanceof Number) {
            return BigDecimal.valueOf(((Number) value).doubleValue());
        }
        return BigDecimal.ZERO;
    }

    private QuotaAggregate sumDistribution(List<Map<String, Object>> distribution) {
        QuotaAggregate total = new QuotaAggregate();
        for (Map<String, Object> item : distribution) {
            total.requestCount += getNumberValue(item.get("requestCount"));
            total.quotaUsed = total.quotaUsed.add(getBigDecimalObjectValue(item.get("quotaUsed")));
            total.tokenUsed += getNumberValue(item.get("tokenUsed"));
        }
        return total;
    }

    /**
     * 格式化大数字（如 1234567 -> "1,234,567"）
     */
    private String formatNumber(long number) {
        return String.format("%,d", number);
    }

    /**
     * 实时数据聚合辅助类
     */
    private static class QuotaAggregate {
        long requestCount;
        BigDecimal quotaUsed = BigDecimal.ZERO;
        long tokenUsed;
    }
}
