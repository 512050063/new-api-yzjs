package com.newapi.yzjs.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

@Slf4j
@Component
@RequiredArgsConstructor
public class DashboardAggregationService {

    private final IDashboardUsageStatsService dashboardUsageStatsService;

    /**
     * 每日凌晨 1:00 执行，聚合前一日 quota_data 到 dashboard_usage_stats
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void aggregateDaily() {
        // 计算前一日日期
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -1);
        String yesterday = new SimpleDateFormat("yyyy-MM-dd").format(cal.getTime());

        log.info("[DashboardAggregation] 开始聚合前一日数据: {}", yesterday);
        long start = System.currentTimeMillis();

        try {
            dashboardUsageStatsService.aggregateDailyData(yesterday);
            long elapsed = System.currentTimeMillis() - start;
            log.info("[DashboardAggregation] 聚合完成: {}，耗时: {}ms", yesterday, elapsed);
        } catch (Exception e) {
            log.error("[DashboardAggregation] 聚合失败: {}", yesterday, e);
        }
    }

    /**
     * 手动触发聚合指定日期（可通过 JMX 或其他方式调用）
     */
    public void triggerAggregation(String statDate) {
        log.info("[DashboardAggregation] 手动触发聚合: {}", statDate);
        dashboardUsageStatsService.aggregateDailyData(statDate);
    }
}
