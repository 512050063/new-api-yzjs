package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.QuotaData;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public interface IQuotaDataService extends IService<QuotaData> {

    List<QuotaData> getAllQuotaData(Date startTimestamp, Date endTimestamp, String username);

    List<QuotaData> getQuotaDataByUser(Date startTimestamp, Date endTimestamp);

    List<QuotaData> getUserQuotaData(Long userId, Date startTimestamp, Date endTimestamp);
    
    void logQuotaData(Integer userId, String username, String modelName, BigDecimal quota, Date createdAt, Integer tokenUsed);
}
