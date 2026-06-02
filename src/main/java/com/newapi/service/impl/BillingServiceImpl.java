
package com.newapi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newapi.constant.Constants;
import com.newapi.dto.TextQuotaSummary;
import com.newapi.dto.openai.InputTokenDetails;
import com.newapi.dto.openai.OutputTokenDetails;
import com.newapi.dto.openai.Usage;
import com.newapi.entity.Log;
import com.newapi.entity.Pricing;
import com.newapi.entity.Token;
import com.newapi.entity.User;
import com.newapi.exception.BusinessException;
import com.newapi.mapper.LogMapper;
import com.newapi.mapper.PricingMapper;
import com.newapi.mapper.TokenMapper;
import com.newapi.mapper.UserMapper;
import com.newapi.service.IBillingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class BillingServiceImpl implements IBillingService {

    private static final BigDecimal QUOTA_PER_UNIT = BigDecimal.valueOf(500000);
    private static final BigDecimal ONE_THOUSAND = BigDecimal.valueOf(1000);
    private static final BigDecimal ONE_MILLION = BigDecimal.valueOf(1000000);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PricingMapper pricingMapper;

    @Autowired
    private LogMapper logMapper;

    @Autowired
    private TokenMapper tokenMapper;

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

        Usage usage = new Usage();
        usage.setPromptTokens(promptTokens);
        usage.setCompletionTokens(completionTokens);
        usage.setTotalTokens(promptTokens + completionTokens);

        InputTokenDetails promptTokensDetails = new InputTokenDetails();
        if (isCached) {
            promptTokensDetails.setCachedTokens(promptTokens);
        } else if (cacheCreated) {
            promptTokensDetails.setCachedCreationTokens(promptTokens);
        }
        promptTokensDetails.setImageTokens(imageCount > 0 ? imageCount * 1000 : 0);
        promptTokensDetails.setAudioTokens(audioSeconds > 0 ? audioSeconds * 10 : 0);
        usage.setPromptTokensDetails(promptTokensDetails);

        TextQuotaSummary summary = calculateTextQuotaSummary(pricing, usage, 1.0);
        return summary.getQuota();
    }

    public TextQuotaSummary calculateTextQuotaSummary(Pricing pricing, Usage usage, Double groupRatio) {
        TextQuotaSummary summary = new TextQuotaSummary();

        if (usage == null) {
            usage = new Usage();
            usage.setPromptTokens(0);
            usage.setCompletionTokens(0);
            usage.setTotalTokens(0);
        }

        summary.setModelName(pricing != null ? pricing.getModelName() : null);
        summary.setPromptTokens(usage.getPromptTokens() != null ? usage.getPromptTokens() : 0);
        summary.setCompletionTokens(usage.getCompletionTokens() != null ? usage.getCompletionTokens() : 0);
        summary.setTotalTokens(usage.getTotalTokens() != null ? usage.getTotalTokens() : (summary.getPromptTokens() + summary.getCompletionTokens()));

        InputTokenDetails promptTokensDetails = usage.getPromptTokensDetails();
        if (promptTokensDetails != null) {
            summary.setCacheTokens(promptTokensDetails.getCachedTokens() != null ? promptTokensDetails.getCachedTokens() : 0);
            summary.setCacheCreationTokens(promptTokensDetails.getCachedCreationTokens() != null ? promptTokensDetails.getCachedCreationTokens() : 0);
            summary.setImageTokens(promptTokensDetails.getImageTokens() != null ? promptTokensDetails.getImageTokens() : 0);
            summary.setAudioTokens(promptTokensDetails.getAudioTokens() != null ? promptTokensDetails.getAudioTokens() : 0);
        } else {
            summary.setCacheTokens(0);
            summary.setCacheCreationTokens(0);
            summary.setImageTokens(0);
            summary.setAudioTokens(0);
        }

        summary.setClaudeCacheCreation5mTokens(usage.getClaudeCacheCreation5mTokens() != null ? usage.getClaudeCacheCreation5mTokens() : 0);
        summary.setClaudeCacheCreation1hTokens(usage.getClaudeCacheCreation1hTokens() != null ? usage.getClaudeCacheCreation1hTokens() : 0);
        summary.setUsageSemantic(usage.getUsageSemantic() != null ? usage.getUsageSemantic() : "openai");
        summary.setIsClaudeUsageSemantic("anthropic".equals(summary.getUsageSemantic()));

        if (pricing != null) {
            summary.setModelRatio(pricing.getModelRatio() != null ? pricing.getModelRatio() : 1.0);
            summary.setCompletionRatio(pricing.getCompletionRatio() != null ? pricing.getCompletionRatio() : 1.0);
            summary.setCacheRatio(pricing.getCacheRatio() != null ? pricing.getCacheRatio() : 1.0);
            summary.setCacheCreationRatio(pricing.getCreateCacheRatio() != null ? pricing.getCreateCacheRatio() : 1.0);
            summary.setImageRatio(pricing.getImageRatio() != null ? pricing.getImageRatio() : 1.0);
            summary.setAudioRatio(pricing.getAudioRatio() != null ? pricing.getAudioRatio() : 1.0);
            summary.setModelPrice(pricing.getModelPrice() != null ? pricing.getModelPrice() : 0.0);
        } else {
            summary.setModelRatio(1.0);
            summary.setCompletionRatio(1.0);
            summary.setCacheRatio(1.0);
            summary.setCacheCreationRatio(1.0);
            summary.setImageRatio(1.0);
            summary.setAudioRatio(1.0);
            summary.setModelPrice(0.0);
        }

        summary.setGroupRatio(groupRatio != null ? groupRatio : 1.0);
        summary.setToolCallSurchargeQuota(BigDecimal.ZERO);

        BigDecimal dPromptTokens = BigDecimal.valueOf(summary.getPromptTokens());
        BigDecimal dCacheTokens = BigDecimal.valueOf(summary.getCacheTokens());
        BigDecimal dImageTokens = BigDecimal.valueOf(summary.getImageTokens());
        BigDecimal dAudioTokens = BigDecimal.valueOf(summary.getAudioTokens());
        BigDecimal dCompletionTokens = BigDecimal.valueOf(summary.getCompletionTokens());
        BigDecimal dCachedCreationTokens = BigDecimal.valueOf(summary.getCacheCreationTokens());
        BigDecimal dCompletionRatio = BigDecimal.valueOf(summary.getCompletionRatio());
        BigDecimal dCacheRatio = BigDecimal.valueOf(summary.getCacheRatio());
        BigDecimal dImageRatio = BigDecimal.valueOf(summary.getImageRatio());
        BigDecimal dModelRatio = BigDecimal.valueOf(summary.getModelRatio());
        BigDecimal dGroupRatio = BigDecimal.valueOf(summary.getGroupRatio());
        BigDecimal dModelPrice = BigDecimal.valueOf(summary.getModelPrice());
        BigDecimal dCacheCreationRatio = BigDecimal.valueOf(summary.getCacheCreationRatio());

        BigDecimal ratio = dModelRatio.multiply(dGroupRatio);
        boolean usePrice = pricing != null && pricing.getModelPrice() != null && pricing.getModelPrice() > 0;

        BigDecimal quotaCalculateDecimal;
        if (!usePrice) {
            BigDecimal baseTokens = dPromptTokens;
            BigDecimal cachedTokensWithRatio = BigDecimal.ZERO;
            BigDecimal cachedCreationTokensWithRatio = BigDecimal.ZERO;
            BigDecimal imageTokensWithRatio = BigDecimal.ZERO;

            if (dCacheTokens.compareTo(BigDecimal.ZERO) > 0) {
                if (!summary.getIsClaudeUsageSemantic()) {
                    baseTokens = baseTokens.subtract(dCacheTokens);
                }
                cachedTokensWithRatio = dCacheTokens.multiply(dCacheRatio);
            }

            if (dCachedCreationTokens.compareTo(BigDecimal.ZERO) > 0) {
                if (!summary.getIsClaudeUsageSemantic()) {
                    baseTokens = baseTokens.subtract(dCachedCreationTokens);
                }
                cachedCreationTokensWithRatio = dCachedCreationTokens.multiply(dCacheCreationRatio);
            }

            if (dImageTokens.compareTo(BigDecimal.ZERO) > 0) {
                baseTokens = baseTokens.subtract(dImageTokens);
                imageTokensWithRatio = dImageTokens.multiply(dImageRatio);
            }

            BigDecimal promptQuota = baseTokens.add(cachedTokensWithRatio).add(imageTokensWithRatio).add(cachedCreationTokensWithRatio);
            BigDecimal completionQuota = dCompletionTokens.multiply(dCompletionRatio);
            quotaCalculateDecimal = promptQuota.add(completionQuota).multiply(ratio);
        } else {
            quotaCalculateDecimal = dModelPrice.multiply(QUOTA_PER_UNIT).multiply(dGroupRatio);
        }

        quotaCalculateDecimal = quotaCalculateDecimal.add(summary.getToolCallSurchargeQuota());

        if (ratio.compareTo(BigDecimal.ZERO) > 0 && quotaCalculateDecimal.compareTo(BigDecimal.ZERO) <= 0) {
            quotaCalculateDecimal = BigDecimal.ONE;
        }

        int quota = quotaCalculateDecimal.setScale(0, RoundingMode.HALF_UP).intValue();

        if (summary.getTotalTokens() == 0) {
            quota = 0;
        } else if (ratio.compareTo(BigDecimal.ZERO) > 0 && quota == 0) {
            quota = 1;
        }

        summary.setQuota(quota);
        return summary;
    }

    private int calculateDefaultQuota(int promptTokens, int completionTokens, int imageCount, int audioSeconds) {
        BigDecimal promptCost = BigDecimal.valueOf(promptTokens);
        BigDecimal completionCost = BigDecimal.valueOf(completionTokens);
        BigDecimal imageCost = BigDecimal.valueOf(imageCount).multiply(BigDecimal.valueOf(1000));
        BigDecimal audioCost = BigDecimal.valueOf(audioSeconds).multiply(BigDecimal.valueOf(10));
        BigDecimal totalCost = promptCost.add(completionCost).add(imageCost).add(audioCost);
        return totalCost.setScale(0, RoundingMode.CEILING).intValue();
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int preConsume(Long userId, Long tokenId, int quota, Log log) {
        if (quota <= 0) {
            return 0;
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (user.getQuota() == null || user.getQuota() < quota) {
            throw new BusinessException("用户配额不足");
        }

        Token token = null;
        if (tokenId != null ) {
            token = tokenMapper.selectById(tokenId);
            if (token == null) {
                throw new BusinessException("Token不存在");
            }
            if (token.getUnlimitedQuota() && (token.getRemainQuota() == null || token.getRemainQuota() < quota)) {
                throw new BusinessException("Token配额不足");
            }
        }

        user.setQuota(user.getQuota() - quota);
        userMapper.updateById(user);

        if (token != null && !token.getUnlimitedQuota()) {
            tokenMapper.decreaseTokenQuota(tokenId, quota);
        }

        if (log != null) {
            log.setQuota(quota);
            log.setCreatedAt(System.currentTimeMillis() / 1000);
            log.setType(Constants.LOG_TYPE_CONSUME);
            log.setContent("预扣费");
            logMapper.insert(log);
        }

        return quota;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int settle(Long userId, Long tokenId, int actualQuota, int preConsumedQuota, Log log) {
        int delta = actualQuota - preConsumedQuota;

        if (delta > 0) {
            User user = userMapper.selectById(userId);
            if (user == null) {
                throw new BusinessException("用户不存在");
            }
            if (user.getQuota() == null || user.getQuota() < delta) {
                throw new BusinessException("用户配额不足，无法补扣");
            }

            user.setQuota(user.getQuota() - delta);
            user.setUsedQuota(user.getUsedQuota() == null ? delta : user.getUsedQuota() + delta);
            userMapper.updateById(user);

            if (tokenId != null) {
                Token token = tokenMapper.selectById(tokenId);
                if (token != null && !token.getUnlimitedQuota()) {
                    tokenMapper.decreaseTokenQuota(tokenId, delta);
                }
            }

            if (log != null) {
                log.setQuota(delta);
                log.setCreatedAt(System.currentTimeMillis() / 1000);
                log.setType(Constants.LOG_TYPE_CONSUME);
                log.setContent("结算补扣");
                logMapper.insert(log);
            }
        } else if (delta < 0) {
            int refundAmount = -delta;
            User user = userMapper.selectById(userId);
            if (user == null) {
                throw new BusinessException("用户不存在");
            }
            user.setQuota(user.getQuota() == null ? refundAmount : user.getQuota() + refundAmount);
            if (user.getUsedQuota() != null && user.getUsedQuota() >= refundAmount) {
                user.setUsedQuota(user.getUsedQuota() - refundAmount);
            }
            userMapper.updateById(user);

            if (tokenId != null) {
                Token token = tokenMapper.selectById(tokenId);
                if (token != null && !token.getUnlimitedQuota()) {
                    tokenMapper.increaseTokenQuota(tokenId, refundAmount);
                }
            }

            if (log != null) {
                log.setQuota(-refundAmount);
                log.setCreatedAt(System.currentTimeMillis() / 1000);
                log.setType(Constants.LOG_TYPE_REFUND);
                log.setContent("结算返还");
                logMapper.insert(log);
            }
        }

        return delta;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refund(Long userId, Long tokenId, int quota, Log log) {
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

        if (tokenId != null) {
            Token token = tokenMapper.selectById(tokenId);
            if (token != null && !token.getUnlimitedQuota()) {
                tokenMapper.increaseTokenQuota(tokenId, quota);
            }
        }

        if (log != null) {
            log.setQuota(-quota);
            log.setCreatedAt(System.currentTimeMillis() / 1000);
            log.setType(Constants.LOG_TYPE_REFUND);
            logMapper.insert(log);
        }
    }

    @Override
    public boolean checkTokenQuota(Long tokenId, int quota) {
        if (quota <= 0 || tokenId == null) {
            return true;
        }

        Token token = tokenMapper.selectById(tokenId);
        if (token == null) {
            return false;
        }

        if (!token.getUnlimitedQuota()) {
            return true;
        }

        return token.getRemainQuota() != null && token.getRemainQuota() >= quota;
    }

    @Override
    public boolean checkUserAndTokenQuota(Long userId, Long tokenId, int quota) {
        if (!checkQuota(userId, quota)) {
            return false;
        }
        if (checkQuota(userId, quota) && tokenId == null) {
            return true;
        }

        return checkTokenQuota(tokenId, quota);
    }
}

