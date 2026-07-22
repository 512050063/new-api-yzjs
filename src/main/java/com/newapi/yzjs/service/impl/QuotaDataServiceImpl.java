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
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class QuotaDataServiceImpl extends ServiceImpl<QuotaDataMapper, QuotaData> implements IQuotaDataService {

    private final QuotaDataMapper quotaDataMapper;

    public QuotaDataServiceImpl(QuotaDataMapper quotaDataMapper) {
        this.quotaDataMapper = quotaDataMapper;
    }

    @Override
    public List<QuotaData> getAllQuotaData(Date startTimestamp, Date endTimestamp, String username) {
        return quotaDataMapper.selectAllQuotaData(startTimestamp, endTimestamp, username);
    }

    @Override
    public List<QuotaData> getQuotaDataByUser(Date startTimestamp, Date endTimestamp) {
        return quotaDataMapper.selectQuotaDataGroupByUser(startTimestamp, endTimestamp);
    }

    @Override
    public List<QuotaData> getUserQuotaData(Long userId, Date startTimestamp, Date endTimestamp) {
        return quotaDataMapper.selectQuotaDataByUserId(userId, startTimestamp, endTimestamp);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logQuotaData(Integer userId, String username, String modelName, BigDecimal quota, Date createdAt, Integer tokenUsed) {
        // 创建新记录
        QuotaData newData = new QuotaData();
        newData.setUserId(userId);
        newData.setUsername(username);
        newData.setModelName(modelName);
        newData.setCreatedAt(new Date());
        newData.setCount(1);
        newData.setQuota(quotaValue(quota));
        newData.setTokenUsed(tokenUsed != null ? tokenUsed : 0);
        this.save(newData);
    }

    private BigDecimal quotaValue(BigDecimal quota) {
        return quota != null ? quota : BigDecimal.ZERO;
    }
}
