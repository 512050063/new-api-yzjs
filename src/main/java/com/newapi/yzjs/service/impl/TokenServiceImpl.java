
package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.constant.Constants;
import com.newapi.yzjs.entity.Token;
import com.newapi.yzjs.entity.dto.TokenDto;
import com.newapi.yzjs.entity.qo.TokenQo;
import com.newapi.yzjs.entity.vo.TokenVo;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.mapper.TokenMapper;

import com.newapi.yzjs.security.SecurityUtils;
import com.newapi.yzjs.service.ITokenService;
import com.newapi.util.CryptoUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TokenServiceImpl extends ServiceImpl<TokenMapper, Token> implements ITokenService {

    private static final String TOKEN_PREFIX = "sk-";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TokenVo createToken(TokenDto tokenDto) {
        Token token = new Token();
        BeanUtils.copyProperties(tokenDto, token);

        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (tokenDto.getUserId() == null) {
            token.setUserId(currentUserId);
        } else if (!tokenDto.getUserId().equals(currentUserId) && !SecurityUtils.isAdmin()) {
            throw new BusinessException("无权为其他用户创建令牌");
        }

        if (token.getStatus() == null) {
            token.setStatus(Constants.TOKEN_STATUS_ENABLED);
        }
        if (token.getCreatedTime() == null) {
            token.setCreatedTime(new Date());
        }
        if (token.getAccessedTime() == null) {
            token.setAccessedTime(new Date());
        }
        if (token.getExpiredTime() == null) {
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.DATE, 9999);
            token.setExpiredTime(calendar.getTime());
        }
        if (token.getRemainQuota() == null) {
            token.setRemainQuota(BigDecimal.ZERO);
        }
        if (token.getUnlimitedQuota() == null) {
            token.setUnlimitedQuota(false);
        }
        if (token.getModelLimitsEnabled() == null) {
            token.setModelLimitsEnabled(false);
        }
        if (token.getUsedQuota() == null) {
            token.setUsedQuota(BigDecimal.ZERO);
        }
        if (token.getCrossGroupRetry() == null) {
            token.setCrossGroupRetry(false);
        }

        token.setKey(generateTokenKey());

        this.save(token);
        return convertToVo(token, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TokenVo updateToken(TokenDto tokenDto) {
        if (tokenDto.getId() == null) {
            throw new BusinessException("令牌ID不能为空");
        }

        Token token = getTokenByIdAndCheckPermission(tokenDto.getId());

        if (tokenDto.getName() != null) {
            token.setName(tokenDto.getName());
        }
        if (tokenDto.getStatus() != null) {
            token.setStatus(tokenDto.getStatus());
        }
        if (tokenDto.getExpiredTime() != null) {
            token.setExpiredTime(tokenDto.getExpiredTime());
        }
        if (tokenDto.getRemainQuota() != null) {
            token.setRemainQuota(tokenDto.getRemainQuota());
        }
        if (tokenDto.getUnlimitedQuota() != null) {
            token.setUnlimitedQuota(tokenDto.getUnlimitedQuota());
        }
        if (tokenDto.getModelLimitsEnabled() != null) {
            token.setModelLimitsEnabled(tokenDto.getModelLimitsEnabled());
        }
        if (tokenDto.getModelLimits() != null) {
            token.setModelLimits(tokenDto.getModelLimits());
        }
        if (tokenDto.getAllowIps() != null) {
            token.setAllowIps(tokenDto.getAllowIps());
        }
        if (tokenDto.getGroup() != null) {
            token.setGroup(tokenDto.getGroup());
        }
        if (tokenDto.getCrossGroupRetry() != null) {
            token.setCrossGroupRetry(tokenDto.getCrossGroupRetry());
        }

        this.updateById(token);
        return convertToVo(token, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TokenVo updateTokenStatus(TokenDto tokenDto) {
        if (tokenDto.getId() == null) {
            throw new BusinessException("令牌ID不能为空");
        }
        if (tokenDto.getStatus() == null) {
            throw new BusinessException("状态不能为空");
        }

        Token token = getTokenByIdAndCheckPermission(tokenDto.getId());

        if (tokenDto.getStatus() == Constants.TOKEN_STATUS_ENABLED) {
            if (token.getStatus() == Constants.TOKEN_STATUS_EXPIRED  && token.getExpiredTime().before(new Date()) ) {
                throw new BusinessException("令牌已过期，无法启用");
            }
            if (token.getStatus() == Constants.TOKEN_STATUS_EXHAUSTED && !token.getUnlimitedQuota() && token.getRemainQuota().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException("令牌配额已用尽，无法启用");
            }
        }

        token.setStatus(tokenDto.getStatus());
        this.updateById(token);
        return convertToVo(token, false);
    }

    @Override
    public TokenVo getTokenById(Long id) {
        Token token = getTokenByIdAndCheckPermission(id);
        return convertToVo(token, false);
    }

    @Override
    public TokenVo getTokenByIdWithKey(Long id) {
        Token token = getTokenByIdAndCheckPermission(id);
        return convertToVo(token, true);
    }

    @Override
    public Token getTokenByKey(String key) {
        if (!StringUtils.hasText(key)) {
            return null;
        }
        return baseMapper.selectByKey(key);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteToken(Long id) {
        getTokenByIdAndCheckPermission(id);
        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteTokens(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }

        Long currentUserId = SecurityUtils.getCurrentUserId();
        boolean isAdmin = SecurityUtils.isAdmin();

        LambdaQueryWrapper<Token> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Token::getId, ids);
        if (!isAdmin) {
            wrapper.eq(Token::getUserId, currentUserId);
        }

        return this.remove(wrapper);
    }

    @Override
    public Map<Long, String> getTokenKeysByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Map.of();
        }

        Long currentUserId = SecurityUtils.getCurrentUserId();
        boolean isAdmin = SecurityUtils.isAdmin();

        LambdaQueryWrapper<Token> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(Token::getId, Token::getKey);
        wrapper.in(Token::getId, ids);
        if (!isAdmin) {
            wrapper.eq(Token::getUserId, currentUserId);
        }

        List<Token> tokens = this.list(wrapper);
        return tokens.stream()
                .collect(Collectors.toMap(Token::getId, Token::getKey));
    }

    @Override
    public List<TokenVo> getCurrentUserTokenList(TokenQo tokenQo, int pageNum, int pageSize) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (tokenQo == null) {
            tokenQo = new TokenQo();
        }
        tokenQo.setUserId(currentUserId);
        return getUserTokenList(currentUserId, pageNum, pageSize);
    }

    @Override
    public long countCurrentUserTokens(TokenQo tokenQo) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (tokenQo == null) {
            tokenQo = new TokenQo();
        }
        tokenQo.setUserId(currentUserId);
        return countUserTokens(currentUserId);
    }

    @Override
    public List<TokenVo> getUserTokenList(Long userId, int pageNum, int pageSize) {
        checkUserPermission(userId);

        int offset = (pageNum - 1) * pageSize;
        List<Token> tokens = baseMapper.selectUserTokensWithPagination(userId, offset, pageSize);
        return tokens.stream()
                .map(token -> convertToVo(token, false))
                .collect(Collectors.toList());
    }

    @Override
    public long countUserTokens(Long userId) {
        checkUserPermission(userId);
        return baseMapper.countUserTokens(userId);
    }

    @Override
    public long countEnabledUserTokens(Long userId) {
        checkUserPermission(userId);
        return baseMapper.countEnabledUserTokens(userId);
    }

    @Override
    public List<TokenVo> searchCurrentUserTokens(String keyword, String tokenKey, int offset, int limit) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        List<Token> tokens = baseMapper.searchUserTokens(currentUserId, keyword, tokenKey, offset, limit);
        return tokens.stream()
                .map(token -> convertToVo(token, false))
                .collect(Collectors.toList());
    }

    @Override
    public long countSearchCurrentUserTokens(String keyword, String tokenKey) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        return baseMapper.countSearchUserTokens(currentUserId, keyword, tokenKey);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean increaseTokenQuota(Long id, BigDecimal quota) {
        if (quota == null || quota.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("配额增量必须大于等于0");
        }

        Token token = getTokenByIdAndCheckPermission(id);
        token.setRemainQuota(token.getRemainQuota().add(quota) );
        if (token.getUsedQuota().compareTo(quota) >= 0) {
            token.setUsedQuota(token.getUsedQuota().subtract(quota));
        } else {
            token.setUsedQuota(BigDecimal.ZERO);
        }
        return this.updateById(token);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean decreaseTokenQuota(Long id, BigDecimal quota) {
        if (quota == null || quota.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("配额减量必须大于等于0");
        }

        Token token = getTokenByIdAndCheckPermission(id);
        if (token.getUnlimitedQuota() && token.getRemainQuota().compareTo(quota) <0 ) {
            throw new BusinessException("配额不足");
        }

        if (!token.getUnlimitedQuota()) {
            token.setRemainQuota(token.getRemainQuota().subtract(quota));
        }
        token.setUsedQuota(token.getUsedQuota().add(quota));
        token.setAccessedTime(new Date());
        return this.updateById(token);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean overrideTokenQuota(Long id, BigDecimal quota) {
        if (quota == null || quota.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("配额必须大于等于0");
        }

        Token token = getTokenByIdAndCheckPermission(id);
        token.setRemainQuota(quota);
        return this.updateById(token);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAccessedTime(Long id) {
        Token token = this.getById(id);
        if (token != null) {
            token.setAccessedTime(new Date());
            this.updateById(token);
        }
    }

    @Override
    public Token validateToken(String key) {
        if (!StringUtils.hasText(key)) {
            throw new BusinessException("密钥不能为空");
        }

        Token token = getTokenByKey(key);
        if (token == null) {
            throw new BusinessException("令牌无效");
        }

        if (token.getStatus() != Constants.TOKEN_STATUS_ENABLED) {
            throw new BusinessException("令牌状态无效");
        }

        if ( token.getExpiredTime().before(new Date()) ) {
            throw new BusinessException("令牌已过期");
        }

        if (!token.getUnlimitedQuota() && token.getRemainQuota().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("令牌配额已用尽");
        }

        return token;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean disableModelLimits(Long id) {
        Token token = getTokenByIdAndCheckPermission(id);
        token.setModelLimitsEnabled(false);
        token.setModelLimits(null);
        return this.updateById(token);
    }

    @Override
    public String generateTokenKey() {
        return TOKEN_PREFIX + CryptoUtil.generateRandomString(48);
    }

    @Override
    public String maskTokenKey(String key) {
        if (!StringUtils.hasText(key)) {
            return "";
        }
        if (key.length() <= 8) {
            return "*".repeat(key.length());
        }
        if (key.length() <= 16) {
            return key.substring(0, 4) + "****" + key.substring(key.length() - 4);
        }
        return key.substring(0, 8) + "********" + key.substring(key.length() - 8);
    }

    private Token getTokenByIdAndCheckPermission(Long id) {
        Token token = this.getById(id);
        if (token == null) {
            throw new BusinessException("令牌不存在");
        }

        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (!currentUserId.equals(token.getUserId()) && !SecurityUtils.isAdmin()) {
            throw new BusinessException("无权操作此令牌");
        }

        return token;
    }

    private void checkUserPermission(Long userId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (!currentUserId.equals(userId) && !SecurityUtils.isAdmin()) {
            throw new BusinessException("无权查看此用户的令牌");
        }
    }

    private TokenVo convertToVo(Token token, boolean showKey) {
        TokenVo vo = new TokenVo();
        BeanUtils.copyProperties(token, vo);
        if (!showKey && token.getKey() != null) {
            vo.setKey(maskTokenKey(token.getKey()));
        }
        return vo;
    }
}
