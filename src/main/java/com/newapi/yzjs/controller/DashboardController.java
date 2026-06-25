package com.newapi.yzjs.controller;

import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.security.SecurityUtils;
import com.newapi.yzjs.service.IDashboardUsageStatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/dashboard/self")
@Tag(name = "数据看板", description = "数据看板接口")
public class DashboardController {

    private final IDashboardUsageStatsService dashboardUsageStatsService;

    @Operation(summary = "获取当前用户概览数据")
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview(
            @Parameter(description = "开始时间戳（秒），默认7天前") @RequestParam(required = false) Long startTime,
            @Parameter(description = "结束时间戳（秒），默认当前时间") @RequestParam(required = false) Long endTime
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }

        long[] timeRange = resolveTimeRange(startTime, endTime);
        startTime = timeRange[0];
        endTime = timeRange[1];

        Map<String, Object> data = dashboardUsageStatsService.getOverviewData(
                userId, startTime, endTime);

        return Result.ok(data);
    }

    @Operation(summary = "获取当前用户模型分析数据")
    @GetMapping("/models")
    public Result<Map<String, Object>> models(
            @Parameter(description = "开始时间戳（秒），默认7天前") @RequestParam(required = false) Long startTime,
            @Parameter(description = "结束时间戳（秒），默认当前时间") @RequestParam(required = false) Long endTime,
            @Parameter(description = "模型名称（筛选）") @RequestParam(required = false) String modelName,
            @Parameter(description = "页码") @RequestParam(required = false, defaultValue = "1") Integer page,
            @Parameter(description = "每页条数") @RequestParam(required = false, defaultValue = "20") Integer size
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }

        long[] timeRange = resolveTimeRange(startTime, endTime);
        startTime = timeRange[0];
        endTime = timeRange[1];

        Map<String, Object> data = dashboardUsageStatsService.getModelAnalysis(
                userId, startTime, endTime, modelName, page, size);

        return Result.ok(data);
    }

    @Operation(summary = "获取当前用户个人分析数据")
    @GetMapping("/user-analysis")
    public Result<Map<String, Object>> userAnalysis(
            @Parameter(description = "开始时间戳（秒），默认7天前") @RequestParam(required = false) Long startTime,
            @Parameter(description = "结束时间戳（秒），默认当前时间") @RequestParam(required = false) Long endTime
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }

        long[] timeRange = resolveTimeRange(startTime, endTime);
        startTime = timeRange[0];
        endTime = timeRange[1];

        Map<String, Object> data = dashboardUsageStatsService.getUserAnalysis(
                userId, startTime, endTime);

        return Result.ok(data);
    }

    /**
     * 解析时间范围，默认近 7 天
     */
    private long[] resolveTimeRange(Long startTimestamp, Long endTimestamp) {
        long now = System.currentTimeMillis() / 1000;
        if (endTimestamp == null) endTimestamp = now;
        if (startTimestamp == null) startTimestamp = endTimestamp - 7 * 86400;
        return new long[]{startTimestamp, endTimestamp};
    }
}
