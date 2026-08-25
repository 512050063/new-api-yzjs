package com.newapi.yzjs.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@Tag(name = "策略统计", description = "渠道转发策略统计查询接口")
public class StrategyStatisticsController {

    private final IStrategyStatisticsService strategyStatisticsService;

    @Operation(summary = "查询策略统计数据")
    @GetMapping("/strategy-statistics")
    public Result<List<StrategyStatistics>> listStrategyStatistics(
            @RequestParam(required = false) String modelId,
            @RequestParam(required = false) String strategyEnum) {
        LambdaQueryWrapper<StrategyStatistics> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(modelId)) {
            wrapper.eq(StrategyStatistics::getModelId, modelId);
        }
        if (StringUtils.hasText(strategyEnum)) {
            wrapper.eq(StrategyStatistics::getStrategyEnum, strategyEnum);
        }
        wrapper.orderByAsc(StrategyStatistics::getModelId, StrategyStatistics::getPriorityOrder);
        List<StrategyStatistics> list = strategyStatisticsService.list(wrapper);
        return Result.ok(list);
    }
}
