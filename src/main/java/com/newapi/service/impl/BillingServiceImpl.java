
package com.newapi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newapi.constant.Constants;
import com.newapi.entity.Log;
import com.newapi.entity.Pricing;
import com.newapi.entity.User;
import com.newapi.exception.BusinessException;
import com.newapi.mapper.LogMapper;
import com.newapi.mapper.PricingMapper;
import com.newapi.mapper.UserMapper;
import com.newapi.service.IBillingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class BillingServiceImpl implements IBillingService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PricingMapper pricingMapper;

    @Autowired
    private LogMapper logMapper;

    @Override
    public int calculateQuota(String modelName, int promptTokens, int completionTokens, int imageCount, int audioSeconds, boolean isCached, boolean cacheCreated) {
        Pricing pricing = getPricing(modelName);
        return calculateQuotaWithPricing(pricing, promptTokens, completionTokens, imageCount, audioSeconds, isCached, cacheCreated);
    }

    @Override
    public int calculateQuotaWithPricing(Pricing pricing, int promptTokens, int completionTokens, int imageCount, int audioSeconds, boolean isCached, boolean cacheCreated) {
        if (pricing == null) {
            return calculateDefaultQuota(promptTokens, completionTokens, imageCount, audioSeconds);
        }

        double modelRatio = pricing.getModelRatio() != null ? pricing.getModelRatio() : 1.0;
        double completionRatio = pricing.getCompletionRatio() != null ? pricing.getCompletionRatio() : 1.0;
        double cacheRatio = pricing.getCacheRatio() != null ? pricing.getCacheRatio() : 1.0;
        double createCacheRatio = pricing.getCreateCacheRatio() != null ? pricing.getCreateCacheRatio() : 1.0;
        double imageRatio = pricing.getImageRatio() != null ? pricing.getImageRatio() : 1.0;
        double audioRatio = pricing.getAudioRatio() != null ? pricing.getAudioRatio() : 1.0;
        double audioCompletionRatio = pricing.getAudioCompletionRatio() != null ? pricing.getAudioCompletionRatio() : 1.0;

        double promptCost;
        if (isCached) {
            promptCost = promptTokens * modelRatio * cacheRatio;
        } else if (cacheCreated) {
            promptCost = promptTokens * modelRatio * createCacheRatio;
        } else {
            promptCost = promptTokens * modelRatio;
        }

        double completionCost = completionTokens * modelRatio * completionRatio;
        double imageCost = imageCount * modelRatio * imageRatio * 1000; 
        double audioCost = audioSeconds * modelRatio * audioRatio * 10;

        double totalCost = promptCost + completionCost + imageCost + audioCost;
        
        return (int) Math.ceil(totalCost);
    }

    private int calculateDefaultQuota(int promptTokens, int completionTokens, int imageCount, int audioSeconds) {
        double promptCost = promptTokens * 1.0;
        double completionCost = completionTokens * 1.0;
        double imageCost = imageCount * 1000.0;
        double audioCost = audioSeconds * 10.0;
        return (int) Math.ceil(promptCost + completionCost + imageCost + audioCost);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean consumeQuota(Long userId, int quota, Log logRecord) {
        if (quota <= 0) {
            return true;
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (user.getQuota() == null || user.getQuota() < quota) {
            throw new BusinessException("配额不足");
        }

        user.setQuota(user.getQuota() - quota);
        user.setUsedQuota(user.getUsedQuota() == null ? quota : user.getUsedQuota() + quota);
        userMapper.updateById(user);

        if (logRecord != null) {
            logRecord.setQuota(quota);
            logRecord.setCreatedAt(System.currentTimeMillis() / 1000);
            logRecord.setType(Constants.LOG_TYPE_CONSUME);
            logMapper.insert(logRecord);
        }

        return true;
    }

    @Override
    public boolean checkQuota(Long userId, int quota) {
        if (quota <= 0) {
            return true;
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            return false;
        }

        return user.getQuota() != null && user.getQuota() >= quota;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean checkAndConsumeQuota(Long userId, int quota, Log logRecord) {
        if (!checkQuota(userId, quota)) {
            return false;
        }
        return consumeQuota(userId, quota, logRecord);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refundQuota(Long userId, int quota, Log logRecord) {
        if (quota <= 0) {
            return;
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        user.setQuota(user.getQuota() == null ? quota : user.getQuota() + quota);
        if (user.getUsedQuota() != null && user.getUsedQuota() >= quota) {
            user.setUsedQuota(user.getUsedQuota() - quota);
        }
        userMapper.updateById(user);

        if (logRecord != null) {
            logRecord.setQuota(-quota);
            logRecord.setCreatedAt(System.currentTimeMillis() / 1000);
            logRecord.setType(Constants.LOG_TYPE_REFUND);
            logMapper.insert(logRecord);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean topUp(Long userId, int quota, String reason) {
        if (quota <= 0) {
            return false;
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        user.setQuota(user.getQuota() == null ? quota : user.getQuota() + quota);
        userMapper.updateById(user);

        Log logRecord = new Log();
        logRecord.setUserId(Math.toIntExact(userId));
        logRecord.setUsername(user.getUsername());
        logRecord.setQuota(quota);
        logRecord.setContent(reason);
        logRecord.setCreatedAt(System.currentTimeMillis() / 1000);
        logRecord.setType(Constants.LOG_TYPE_TOP_UP);
        logMapper.insert(logRecord);

        return true;
    }

    @Override
    public int getUserQuota(Long userId) {
        User user = userMapper.selectById(userId);
        return user != null && user.getQuota() != null ? user.getQuota() : 0;
    }

    @Override
    public int getUserUsedQuota(Long userId) {
        User user = userMapper.selectById(userId);
        return user != null && user.getUsedQuota() != null ? user.getUsedQuota() : 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createLog(Log log) {
        if (log.getCreatedAt() == null) {
            log.setCreatedAt(System.currentTimeMillis() / 1000);
        }
        logMapper.insert(log);
    }

    @Override
    public Pricing getPricing(String modelName) {
        if (!StringUtils.hasText(modelName)) {
            return null;
        }

        LambdaQueryWrapper<Pricing> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Pricing::getModelName, modelName);
        return pricingMapper.selectOne(wrapper);
    }

    @Override
    public Map<String, Object> getBillingInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        Map<String, Object> info = new HashMap<>();
        info.put("userId", user.getId());
        info.put("username", user.getUsername());
        info.put("quota", user.getQuota() != null ? user.getQuota() : 0);
        info.put("usedQuota", user.getUsedQuota() != null ? user.getUsedQuota() : 0);
        info.put("currency", quotaToCurrency(user.getQuota() != null ? user.getQuota() : 0));
        
        return info;
    }

    @Override
    public double quotaToCurrency(int quota) {
        return quota / 500000.0; 
    }

    @Override
    public int currencyToQuota(double amount) {
        return (int) Math.ceil(amount * 500000);
    }
}

