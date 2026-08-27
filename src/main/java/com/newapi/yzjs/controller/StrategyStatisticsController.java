package com.newapi.yzjs.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.StrategyStatistics;
import com.newapi.yzjs.service.IStrategyStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@Tag(name = "策略统计", description = "渠道转发策略统计查询接口")
public class StrategyStatisticsController {

    private final IStrategyStatisticsService strategyStatisticsService;

    @Operation(summary = "查询策略统计数据")
    @GetMapping("/strategy-statistics")
    public Result<Page<StrategyStatistics>> listStrategyStatistics(
            @RequestParam(required = false) String modelId,
            @RequestParam(required = false) String strategyEnum,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long pageSize) {
        LambdaQueryWrapper<StrategyStatistics> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(modelId)) {
            wrapper.eq(StrategyStatistics::getModelId, modelId);
        }
        if (StringUtils.hasText(strategyEnum)) {
            wrapper.eq(StrategyStatistics::getStrategyEnum, strategyEnum);
        }
        wrapper.orderByAsc(StrategyStatistics::getModelId, StrategyStatistics::getPriorityOrder);
        Page<StrategyStatistics> resultPage = strategyStatisticsService.page(Page.of(page, pageSize), wrapper);
        return Result.ok(resultPage);
    }

    @Operation(summary = "查询全部模型ID")
    @GetMapping("/strategy-statistics/model-ids")
    public Result<List<String>> listModelIds() {
        List<String> modelIds = strategyStatisticsService.list().stream()
                .map(StrategyStatistics::getModelId)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        return Result.ok(modelIds);
    }
}
