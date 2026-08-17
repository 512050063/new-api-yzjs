package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.StrategyStatistics;

import java.util.List;

public interface IStrategyStatisticsService extends IService<StrategyStatistics> {

    /**
     * 按模型和策略查询，按优先级升序返回
     */
    List<StrategyStatistics> listByModelAndStrategy(String modelId, String strategyEnum);

    /**
     * 全量替换所有统计数据（事务内先删后插）
     */
    void replaceAll(List<StrategyStatistics> statsList);
}
