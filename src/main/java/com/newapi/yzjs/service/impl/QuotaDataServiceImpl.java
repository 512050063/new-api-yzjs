package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.entity.QuotaData;
import com.newapi.yzjs.mapper.QuotaDataMapper;
import com.newapi.yzjs.service.IQuotaDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class QuotaDataServiceImpl extends ServiceImpl<QuotaDataMapper, QuotaData> implements IQuotaDataService {

    private final QuotaDataMapper quotaDataMapper;

    public QuotaDataServiceImpl(QuotaDataMapper quotaDataMapper) {
        this.quotaDataMapper = quotaDataMapper;
    }

    @Override
    public List<QuotaData> getAllQuotaData(Long startTimestamp, Long endTimestamp, String username) {
        return quotaDataMapper.selectAllQuotaData(startTimestamp, endTimestamp, username);
    }

    @Override
    public List<QuotaData> getQuotaDataByUser(Long startTimestamp, Long endTimestamp) {
        return quotaDataMapper.selectQuotaDataGroupByUser(startTimestamp, endTimestamp);
    }

    @Override
    public List<QuotaData> getUserQuotaData(Long userId, Long startTimestamp, Long endTimestamp) {
        return quotaDataMapper.selectQuotaDataByUserId(userId, startTimestamp, endTimestamp);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logQuotaData(Integer userId, String username, String modelName, BigDecimal quota, Long createdAt, Integer tokenUsed) {
        // 将时间戳精确到小时
        long hourTimestamp = createdAt - (createdAt % 3600);

        // 查找是否已存在对应记录
        LambdaQueryWrapper<QuotaData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QuotaData::getUserId, userId)
               .eq(QuotaData::getUsername, username)
               .eq(QuotaData::getModelName, modelName)
               .eq(QuotaData::getCreatedAt, hourTimestamp);

        QuotaData existingData = this.getOne(wrapper);

        if (existingData != null) {
            // 更新现有记录
            LambdaUpdateWrapper<QuotaData> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(QuotaData::getId, existingData.getId())
                        .setSql("count = count + 1")
                        .setSql("quota = quota + " + quotaValue(quota).toPlainString())
                        .setSql("token_used = token_used + " + (tokenUsed != null ? tokenUsed : 0));
            this.update(updateWrapper);
        } else {
            // 创建新记录
            QuotaData newData = new QuotaData();
            newData.setUserId(userId);
            newData.setUsername(username);
            newData.setModelName(modelName);
            newData.setCreatedAt(hourTimestamp);
            newData.setCount(1);
            newData.setQuota(quotaValue(quota));
            newData.setTokenUsed(tokenUsed != null ? tokenUsed : 0);
            this.save(newData);
        }
    }

    private BigDecimal quotaValue(BigDecimal quota) {
        return quota != null ? quota : BigDecimal.ZERO;
    }
}
