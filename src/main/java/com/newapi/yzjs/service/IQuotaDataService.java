package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.QuotaData;

import java.math.BigDecimal;
import java.util.List;

public interface IQuotaDataService extends IService<QuotaData> {

    List<QuotaData> getAllQuotaData(Long startTimestamp, Long endTimestamp, String username);

    List<QuotaData> getQuotaDataByUser(Long startTimestamp, Long endTimestamp);

    List<QuotaData> getUserQuotaData(Long userId, Long startTimestamp, Long endTimestamp);
    
    void logQuotaData(Integer userId, String username, String modelName, BigDecimal quota, Long createdAt, Integer tokenUsed);
}
