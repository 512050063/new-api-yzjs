
package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newapi.yzjs.constant.Constants;
import com.newapi.yzjs.dto.TextQuotaSummary;
import com.newapi.yzjs.dto.openai.InputTokenDetails;
import com.newapi.yzjs.dto.openai.Usage;
import com.newapi.yzjs.entity.Log;
import com.newapi.yzjs.entity.Pricing;
import com.newapi.yzjs.entity.Token;
import com.newapi.yzjs.entity.User;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.mapper.LogMapper;
import com.newapi.yzjs.mapper.PricingMapper;
import com.newapi.yzjs.mapper.TokenMapper;
import com.newapi.yzjs.mapper.UserMapper;
import com.newapi.yzjs.service.IBillingService;
import com.newapi.yzjs.service.ILogService;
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


    private static final BigDecimal ONE_THOUSAND = BigDecimal.valueOf(1000);
    private static final BigDecimal ONE_MILLION = BigDecimal.valueOf(1000000);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PricingMapper pricingMapper;

    @Autowired
    private LogMapper logMapper;

    @Autowired
    private ILogService logService;

    @Autowired
    private TokenMapper tokenMapper;


    @Override
    public BigDecimal calculateQuotaWithPricing(Pricing pricing, int promptTokens, int completionTokens, int imageCount, int audioSeconds, boolean isCached, boolean cacheCreated) {
        if (pricing == null) {
            return calculateDefaultQuota(promptTokens, completionTokens, imageCount, audioSeconds);
        }
        
        Usage usage = new Usage();
        usage.setPromptTokens(promptTokens);
        usage.setCompletionTokens(completionTokens);
        usage.setTotalTokens(promptTokens + completionTokens);
        
        InputTokenDetails inputTokenDetails = new InputTokenDetails();
        if (isCached) {
            inputTokenDetails.setCachedTokens(promptTokens);
        } else if (cacheCreated) {
            inputTokenDetails.setCachedCreationTokens(promptTokens);
        }
        if (imageCount > 0) {
            inputTokenDetails.setImageTokens(imageCount * 1000);
        }
        if (audioSeconds > 0) {
            inputTokenDetails.setAudioTokens(audioSeconds * 10);
        }
        usage.setPromptTokensDetails(inputTokenDetails);
        
        TextQuotaSummary summary = calculateTextQuotaSummary(pricing, usage, BigDecimal.ONE);
        return summary.getQuota();
    }

    public TextQuotaSummary calculateTextQuotaSummary(Pricing pricing, Usage usage, BigDecimal groupRatio) {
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
            summary.setModelRatio(pricing.getModelRatio() != null ? pricing.getModelRatio().divide(BigDecimal.valueOf(1000*1000)) : BigDecimal.ONE);
            summary.setCompletionRatio(pricing.getCompletionRatio() != null ? pricing.getCompletionRatio().divide(BigDecimal.valueOf(1000*1000)) : BigDecimal.ONE);
            summary.setCacheRatio(pricing.getCacheRatio() != null ? pricing.getCacheRatio().divide(BigDecimal.valueOf(1000*1000)) : BigDecimal.ONE);
            summary.setCacheCreationRatio(pricing.getCreateCacheRatio() != null ? pricing.getCreateCacheRatio().divide(BigDecimal.valueOf(1000*1000)) : BigDecimal.ONE);
            summary.setImageRatio(pricing.getImageRatio() != null ? pricing.getImageRatio().divide(BigDecimal.valueOf(1000*1000)) : BigDecimal.ONE);
            summary.setAudioRatio(pricing.getAudioRatio() != null ? pricing.getAudioRatio().divide(BigDecimal.valueOf(1000*1000)) : BigDecimal.ONE);
            summary.setModelPrice(pricing.getModelPrice() != null ? pricing.getModelPrice().divide(BigDecimal.valueOf(1000*1000)) : BigDecimal.ONE);
        } else {
            summary.setModelRatio(BigDecimal.ONE);
            summary.setCompletionRatio(BigDecimal.ONE);
            summary.setCacheRatio(BigDecimal.ONE);
            summary.setCacheCreationRatio(BigDecimal.ONE);
            summary.setImageRatio(BigDecimal.ONE);
            summary.setAudioRatio(BigDecimal.ONE);
            summary.setModelPrice(BigDecimal.ONE);
        }

        summary.setGroupRatio(groupRatio != null ? groupRatio : BigDecimal.ZERO);
        summary.setToolCallSurchargeQuota(BigDecimal.ZERO);

        BigDecimal dPromptTokens = BigDecimal.valueOf(summary.getPromptTokens());
        BigDecimal dCacheTokens = BigDecimal.valueOf(summary.getCacheTokens());
        BigDecimal dImageTokens = BigDecimal.valueOf(summary.getImageTokens());
        BigDecimal dAudioTokens = BigDecimal.valueOf(summary.getAudioTokens());
        BigDecimal dCompletionTokens = BigDecimal.valueOf(summary.getCompletionTokens());
        BigDecimal dCachedCreationTokens = BigDecimal.valueOf(summary.getCacheCreationTokens());
        BigDecimal dCompletionRatio = summary.getCompletionRatio();
        BigDecimal dCacheRatio = summary.getCacheRatio();
        BigDecimal dImageRatio = summary.getImageRatio();
        BigDecimal dModelRatio = summary.getModelRatio();
        BigDecimal dGroupRatio = summary.getGroupRatio();
        BigDecimal dModelPrice = summary.getModelPrice();
        BigDecimal dCacheCreationRatio = summary.getCacheCreationRatio();

        BigDecimal ratio = dModelRatio.multiply(dGroupRatio);
        
        // 根据 billingMode 判断计费模式
        boolean isPerCallMode = false;
        boolean isPerUsageMode = false;
        boolean useLegacyMode = false;
        
        if (pricing != null && pricing.getBillingMode() != null) {
            if ("per_call".equals(pricing.getBillingMode())) {
                isPerCallMode = true;
            } else if ("per_usage".equals(pricing.getBillingMode())) {
                isPerUsageMode = true;
            } else {
                // 其他未知值，使用旧模式
                useLegacyMode = true;
            }
        } else {
            // billingMode 为空，使用旧模式
            useLegacyMode = true;
        }

        BigDecimal quotaCalculateDecimal;
        if (isPerUsageMode || (useLegacyMode && !(pricing != null && pricing.getModelPrice() != null && pricing.getModelPrice().intValue() > 0))) {
            // 按量收费模式，或者旧模式且没有 modelPrice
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
            // 按次收费模式，或者旧模式且有 modelPrice
            quotaCalculateDecimal = dModelPrice;
        }

        quotaCalculateDecimal = quotaCalculateDecimal.add(summary.getToolCallSurchargeQuota());

        if (ratio.compareTo(BigDecimal.ZERO) > 0 && quotaCalculateDecimal.compareTo(BigDecimal.ZERO) <= 0) {
            quotaCalculateDecimal = BigDecimal.ONE;
        }

        BigDecimal quota = quotaCalculateDecimal;

        if (summary.getTotalTokens() == 0) {
            quota = BigDecimal.ZERO;
        } else if (ratio.compareTo(BigDecimal.ZERO) > 0 && quota.compareTo(BigDecimal.ZERO) == 0) {
            quota = BigDecimal.ONE;
        }

        summary.setQuota(quota);
        return summary;
    }

    private BigDecimal calculateDefaultQuota(int promptTokens, int completionTokens, int imageCount, int audioSeconds) {
        BigDecimal promptCost = BigDecimal.valueOf(promptTokens);
        BigDecimal completionCost = BigDecimal.valueOf(completionTokens);
        BigDecimal imageCost = BigDecimal.valueOf(imageCount).multiply(BigDecimal.valueOf(1000));
        BigDecimal audioCost = BigDecimal.valueOf(audioSeconds).multiply(BigDecimal.valueOf(10));
        BigDecimal totalCost = promptCost.add(completionCost).add(imageCost).add(audioCost);
        return totalCost.setScale(0, RoundingMode.CEILING);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean consumeQuota(Long userId, BigDecimal quota, Log logRecord) {
        if (quota.compareTo(BigDecimal.ZERO) <= 0) {
            return true;
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        BigDecimal userQuota = user.getQuota() != null ? user.getQuota() : BigDecimal.ZERO;
        if (userQuota.compareTo(quota) < 0) {
            throw new BusinessException("配额不足");
        }

        user.setQuota(userQuota.subtract(quota));
        user.setUsedQuota(user.getUsedQuota() == null ? BigDecimal.ZERO : user.getUsedQuota().add(quota));
        userMapper.updateById(user);

        if (logRecord != null) {
            logRecord.setQuota(quota);
            logRecord.setCreatedAt(System.currentTimeMillis() / 1000);
            logRecord.setType(Constants.LOG_TYPE_CONSUME);
            logService.recordConsumeLog(logRecord);
        }

        return true;
    }

    @Override
    public boolean checkQuota(Long userId, BigDecimal quota) {
        if (quota.compareTo(BigDecimal.ZERO) <= 0) {
            return true;
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            return false;
        }

        BigDecimal userQuota = user.getQuota() != null ? user.getQuota() : BigDecimal.ZERO;
        return userQuota.compareTo(quota) >= 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean topUp(Long userId, BigDecimal quota, String reason) {
        if (quota.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        BigDecimal currentQuota = user.getQuota() == null ? BigDecimal.ZERO : user.getQuota();
        user.setQuota(currentQuota.add(quota));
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
        info.put("quota", user.getQuota() != null ? user.getQuota() : BigDecimal.ZERO);
        info.put("usedQuota", user.getUsedQuota() != null ? user.getUsedQuota() : BigDecimal.ZERO);
        info.put("currency", (user.getQuota() != null ? user.getQuota() : BigDecimal.ZERO));
        
        return info;
    }




    @Override
    @Transactional(rollbackFor = Exception.class)
    public BigDecimal preConsume(Long userId, Long tokenId, BigDecimal quota, Log log) {
        if (quota.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        BigDecimal userQuota = user.getQuota() != null ? user.getQuota() : BigDecimal.ZERO;
        if (userQuota.compareTo(quota) < 0) {
            throw new BusinessException("用户配额不足");
        }

        Token token = null;
        if (tokenId != null) {
            token = tokenMapper.selectById(tokenId);
            if (token == null) {
                throw new BusinessException("Token不存在");
            }
            if (token.getUnlimitedQuota() != null && !token.getUnlimitedQuota() && (token.getRemainQuota() == null || token.getRemainQuota() < quota.longValue())) {
                throw new BusinessException("Token配额不足");
            }
        }

        user.setQuota(userQuota.subtract(quota));
        userMapper.updateById(user);

        if (token != null && token.getUnlimitedQuota() != null && !token.getUnlimitedQuota()) {
            tokenMapper.decreaseTokenQuota(tokenId, quota.intValue());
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
    public BigDecimal settle(Long userId, Long tokenId, BigDecimal actualQuota, BigDecimal preConsumedQuota, Log log) {
        BigDecimal delta = actualQuota.subtract(preConsumedQuota);

        if (delta.compareTo(BigDecimal.ZERO) > 0) {
            User user = userMapper.selectById(userId);
            if (user == null) {
                throw new BusinessException("用户不存在");
            }
            BigDecimal userQuota = user.getQuota() != null ? user.getQuota() : BigDecimal.ZERO;
            if (userQuota.compareTo(delta) < 0) {
                throw new BusinessException("用户配额不足，无法补扣");
            }

            user.setQuota(userQuota.subtract(delta));
            user.setUsedQuota(user.getUsedQuota() == null ? delta : user.getUsedQuota().add(delta));
            userMapper.updateById(user);

            if (tokenId != null) {
                Token token = tokenMapper.selectById(tokenId);
                if (token != null && token.getUnlimitedQuota() != null && !token.getUnlimitedQuota()) {
                    tokenMapper.decreaseTokenQuota(tokenId, delta.intValue());
                }
            }

            if (log != null) {
                log.setQuota(delta);
                log.setCreatedAt(System.currentTimeMillis() / 1000);
                log.setType(Constants.LOG_TYPE_CONSUME);
                log.setContent("结算补扣");
                logMapper.insert(log);
            }
        } else if (delta.compareTo(BigDecimal.ZERO) < 0) {
            BigDecimal refundAmount = delta.negate();
            User user = userMapper.selectById(userId);
            if (user == null) {
                throw new BusinessException("用户不存在");
            }
            BigDecimal userQuota = user.getQuota() == null ? BigDecimal.ZERO : user.getQuota();
            user.setQuota(userQuota.add(refundAmount));
            BigDecimal usedQuota = user.getUsedQuota() != null ? user.getUsedQuota() : BigDecimal.ZERO;
            if (usedQuota.compareTo(refundAmount) >= 0) {
                user.setUsedQuota(usedQuota.subtract(refundAmount));
            }
            userMapper.updateById(user);

            if (tokenId != null) {
                Token token = tokenMapper.selectById(tokenId);
                if (token != null && token.getUnlimitedQuota() != null && !token.getUnlimitedQuota()) {
                    tokenMapper.increaseTokenQuota(tokenId, refundAmount.intValue());
                }
            }

            if (log != null) {
                log.setQuota(delta);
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
    public void refund(Long userId, Long tokenId, BigDecimal quota, Log log) {
        if (quota.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        BigDecimal currentQuota = user.getQuota() == null ? BigDecimal.ZERO : user.getQuota();
        user.setQuota(currentQuota.add(quota));
        BigDecimal usedQuota = user.getUsedQuota() != null ? user.getUsedQuota() : BigDecimal.ZERO;
        if (usedQuota.compareTo(quota) >= 0) {
            user.setUsedQuota(usedQuota.subtract(quota));
        }
        userMapper.updateById(user);

        if (tokenId != null) {
            Token token = tokenMapper.selectById(tokenId);
            if (token != null && token.getUnlimitedQuota() != null && !token.getUnlimitedQuota()) {
                tokenMapper.increaseTokenQuota(tokenId, quota.intValue());
            }
        }

        if (log != null) {
            log.setQuota(quota.negate());
            log.setCreatedAt(System.currentTimeMillis() / 1000);
            log.setType(Constants.LOG_TYPE_REFUND);
            logMapper.insert(log);
        }
    }

    @Override
    public boolean checkTokenQuota(Long tokenId, BigDecimal quota) {
        if (quota.compareTo(BigDecimal.ZERO) <= 0 || tokenId == null) {
            return true;
        }

        Token token = tokenMapper.selectById(tokenId);
        if (token == null) {
            return false;
        }

        if (token.getUnlimitedQuota() != null && !token.getUnlimitedQuota()) {
            return true;
        }

        long remainQuota = token.getRemainQuota() != null ? token.getRemainQuota() : 0;
        return remainQuota >= quota.longValue();
    }

    @Override
    public boolean checkUserAndTokenQuota(Long userId, Long tokenId, BigDecimal quota) {
        if (!checkQuota(userId, quota)) {
            return false;
        }
        if (checkQuota(userId, quota) && tokenId == null) {
            return true;
        }

        return checkTokenQuota(tokenId, quota);
    }
}
