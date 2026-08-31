
package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newapi.yzjs.constant.Constants;
import com.newapi.yzjs.dto.TextQuotaSummary;
import com.newapi.yzjs.dto.openai.InputTokenDetails;
import com.newapi.yzjs.dto.openai.Usage;
import com.newapi.yzjs.entity.Log;
import com.newapi.yzjs.entity.Token;
import com.newapi.yzjs.entity.User;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.mapper.LogMapper;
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
import java.util.Date;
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
    private LogMapper logMapper;

    @Autowired
    private ILogService logService;

    @Autowired
    private TokenMapper tokenMapper;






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
            logRecord.setCreatedAt(new Date());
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
        logRecord.setCreatedAt(new Date());
        logRecord.setType(Constants.LOG_TYPE_TOP_UP);
        logMapper.insert(logRecord);

        return true;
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
            if (token.getUnlimitedQuota() != null && !token.getUnlimitedQuota() && (token.getRemainQuota() == null || token.getRemainQuota().compareTo(quota) < 0)) {
                throw new BusinessException("Token配额不足");
            }
        }

        user.setQuota(userQuota.subtract(quota));
        user.setUsedQuota(user.getUsedQuota() == null ? BigDecimal.ZERO : user.getUsedQuota().add(quota));
        userMapper.updateById(user);

        if (token != null && token.getUnlimitedQuota() != null && !token.getUnlimitedQuota()) {
            tokenMapper.decreaseTokenQuota(tokenId, quota);
        }

        if (log != null) {
            log.setQuota(quota);
            log.setCreatedAt(new Date());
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
                    tokenMapper.decreaseTokenQuota(tokenId, delta);
                }
            }

            if (log != null) {
                log.setQuota(delta);
                log.setCreatedAt(new Date());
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
                    tokenMapper.increaseTokenQuota(tokenId, refundAmount);
                }
            }

            if (log != null) {
                log.setQuota(delta);
                log.setCreatedAt(new Date());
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
                tokenMapper.increaseTokenQuota(tokenId, quota);
            }
        }

        if (log != null) {
            log.setQuota(quota.negate());
            log.setCreatedAt(new Date());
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

        if (token.getUnlimitedQuota() != null && token.getUnlimitedQuota()) {
            return true;
        }

        BigDecimal remainQuota = token.getRemainQuota() != null ? token.getRemainQuota() : BigDecimal.ZERO;
        return remainQuota.compareTo(quota) >= 0;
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
