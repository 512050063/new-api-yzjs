package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.DashboardUsageStats;

import java.util.Date;
import java.util.Map;

public interface IDashboardUsageStatsService extends IService<DashboardUsageStats> {

    /**
     * 获取概览数据
     *
     * @param userId    用户ID
     * @param startTime 开始时间戳（秒）
     * @param endTime   结束时间戳（秒）
     * @return 概览数据Map
     */
    Map<String, Object> getOverviewData(Long userId, Date startTime, Date endTime);

    /**
     * 获取模型分析数据
     *
     * @param userId    用户ID
     * @param startTime 开始时间戳（秒）
     * @param endTime   结束时间戳（秒）
     * @param modelName 模型名称（可选）
     * @param page      页码
     * @param size      每页大小
     * @return 模型分析数据Map
     */
    Map<String, Object> getModelAnalysis(Long userId, Date startTime, Date endTime,
                                          String modelName, Integer page, Integer size);

    /**
     * 获取用户分析数据
     *
     * @param userId    用户ID
     * @param startTime 开始时间戳（秒）
     * @param endTime   结束时间戳（秒）
     * @return 用户分析数据Map
     */
    Map<String, Object> getUserAnalysis(Long userId, Date startTime, Date endTime);

    /**
     * 聚合指定日期的 quota_data 数据到 dashboard_usage_stats
     *
     * @param statDate 统计日期（yyyy-MM-dd）
     */
    void aggregateDailyData(String statDate);
}
