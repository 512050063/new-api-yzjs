package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.entity.StrategyStatistics;
import com.newapi.yzjs.mapper.StrategyStatisticsMapper;
import com.newapi.yzjs.service.IStrategyStatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class StrategyStatisticsServiceImpl extends ServiceImpl<StrategyStatisticsMapper, StrategyStatistics> implements IStrategyStatisticsService {

    @Override
    public List<StrategyStatistics> listByModelAndStrategy(String modelId, String strategyEnum) {
        LambdaQueryWrapper<StrategyStatistics> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StrategyStatistics::getModelId, modelId)
                .eq(StrategyStatistics::getStrategyEnum, strategyEnum)
                .orderByAsc(StrategyStatistics::getPriorityOrder);
        return this.list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void replaceAll(List<StrategyStatistics> statsList) {
        // 先清空表
        this.baseMapper.delete(null);
        
        if (statsList == null || statsList.isEmpty()) {
            log.info("strategy_statistics data cleared, no new data to insert");
            return;
        }

        Date now = new Date();
        for (StrategyStatistics stat : statsList) {
            if (stat.getCreatedAt() == null) {
                stat.setCreatedAt(now);
            }
            stat.setUpdatedAt(now);
        }

        // 批量插入
        this.saveBatch(statsList, 500);
        log.info("strategy_statistics replaced, total records: {}", statsList.size());
    }
}
