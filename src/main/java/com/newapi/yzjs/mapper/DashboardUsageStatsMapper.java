package com.newapi.yzjs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newapi.yzjs.dto.dashboard.DashboardAdminRows;
import com.newapi.yzjs.entity.DashboardUsageStats;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface DashboardUsageStatsMapper extends BaseMapper<DashboardUsageStats> {

    /**
     * 按用户和时间范围查询模型分布聚合数据
     */
    List<DashboardUsageStats> selectByUserIdAndDateRange(@Param("userId") Long userId,
                                                          @Param("startDate") String startDate,
                                                          @Param("endDate") String endDate);

    /**
     * 按用户和时间范围查询趋势数据（按日期和模型分组）
     */
    List<DashboardUsageStats> selectTrendByUserId(@Param("userId") Long userId,
                                                   @Param("startDate") String startDate,
                                                   @Param("endDate") String endDate,
                                                   @Param("modelName") String modelName);

    /**
     * 分页查询明细数据
     */
    List<DashboardUsageStats> selectDetailsByUserId(@Param("userId") Long userId,
                                                     @Param("startDate") String startDate,
                                                     @Param("endDate") String endDate,
                                                     @Param("modelName") String modelName,
                                                     @Param("offset") Integer offset,
                                                     @Param("limit") Integer limit);

    /**
     * 统计明细总数
     */
    Long countDetailsByUserId(@Param("userId") Long userId,
                               @Param("startDate") String startDate,
                               @Param("endDate") String endDate,
                               @Param("modelName") String modelName);

    /**
     * 从 quota_data 聚合指定日期的数据到 dashboard_usage_stats
     */
    void aggregateFromQuotaData(@Param("statDate") String statDate);

    List<DashboardAdminRows.AggregateRow> selectAdminAggregate(@Param("startDate") String startDate,
                                                               @Param("endDate") String endDate,
                                                               @Param("todayDate") String todayDate);

    List<DashboardAdminRows.TrendRow> selectAdminTrend(@Param("startDate") String startDate,
                                                       @Param("endDate") String endDate,
                                                       @Param("todayDate") String todayDate,
                                                       @Param("modelName") String modelName);

    List<DashboardAdminRows.TrendRow> selectAdminUserTrend(@Param("startDate") String startDate,
                                                           @Param("endDate") String endDate,
                                                           @Param("todayDate") String todayDate);

    List<DashboardAdminRows.ModelRow> selectAdminTopModels(@Param("startDate") String startDate,
                                                           @Param("endDate") String endDate,
                                                           @Param("todayDate") String todayDate,
                                                           @Param("metric") String metric,
                                                           @Param("offset") Integer offset,
                                                           @Param("limit") Integer limit);

    Long countAdminTopModels(@Param("startDate") String startDate,
                             @Param("endDate") String endDate,
                             @Param("todayDate") String todayDate);

    List<DashboardAdminRows.UserRow> selectAdminTopUsers(@Param("startDate") String startDate,
                                                         @Param("endDate") String endDate,
                                                         @Param("todayDate") String todayDate,
                                                         @Param("username") String username,
                                                         @Param("role") Integer role,
                                                         @Param("status") Integer status,
                                                         @Param("metric") String metric,
                                                         @Param("offset") Integer offset,
                                                         @Param("limit") Integer limit);

    Long countAdminTopUsers(@Param("startDate") String startDate,
                            @Param("endDate") String endDate,
                            @Param("todayDate") String todayDate,
                            @Param("username") String username,
                            @Param("role") Integer role,
                            @Param("status") Integer status);

    List<DashboardAdminRows.ModelRow> selectAdminModelDetails(@Param("startDate") String startDate,
                                                              @Param("endDate") String endDate,
                                                              @Param("todayDate") String todayDate,
                                                              @Param("modelName") String modelName,
                                                              @Param("username") String username,
                                                              @Param("metric") String metric,
                                                              @Param("offset") Integer offset,
                                                              @Param("limit") Integer limit);

    Long countAdminModelDetails(@Param("startDate") String startDate,
                                @Param("endDate") String endDate,
                                @Param("todayDate") String todayDate,
                                @Param("modelName") String modelName,
                                @Param("username") String username);

    List<DashboardAdminRows.RecentCallRow> selectAdminRecentCalls(@Param("startTime") Date startTime,
                                                                  @Param("endTime") Date endTime,
                                                                  @Param("offset") Integer offset,
                                                                  @Param("limit") Integer limit);

    Long countAdminRecentCalls(@Param("startTime") Date startTime,
                               @Param("endTime") Date endTime);

    Long countAdminTotalUsers();

    java.math.BigDecimal sumAdminUsedQuotaAmount();

    java.math.BigDecimal sumAdminRemainingQuotaAmount();

    Long countAdminActiveUsers(@Param("startDate") String startDate,
                               @Param("endDate") String endDate,
                               @Param("todayDate") String todayDate);

    Long countAdminConsumingUsers(@Param("startDate") String startDate,
                                  @Param("endDate") String endDate,
                                  @Param("todayDate") String todayDate);

    Long countAdminNewUsers(@Param("startTime") Date startTime,
                            @Param("endTime") Date endTime);

    Long countAdminUsedModels(@Param("startDate") String startDate,
                              @Param("endDate") String endDate,
                              @Param("todayDate") String todayDate);

    Long countAdminTotalTokens();

    Long countAdminEnabledTokens();

    Long countAdminEnabledChannels();
}
