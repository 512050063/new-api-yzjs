package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.payment.entity.Recharge;
import com.newapi.payment.entity.enums.PayStatusEnum;
import com.newapi.payment.service.RechargeService;
import com.newapi.yzjs.constant.Constants;
import com.newapi.yzjs.entity.Redemption;
import com.newapi.yzjs.entity.User;
import com.newapi.yzjs.entity.dto.RedemptionDto;
import com.newapi.yzjs.entity.qo.RedemptionQo;
import com.newapi.yzjs.entity.vo.RedemptionVo;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.mapper.RedemptionMapper;
import com.newapi.yzjs.mapper.UserMapper;
import com.newapi.yzjs.service.ILogService;
import com.newapi.yzjs.service.IRedemptionService;

import com.newapi.yzjs.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RedemptionServiceImpl extends ServiceImpl<RedemptionMapper, Redemption> implements IRedemptionService {

    private final UserMapper userMapper;
    private final ILogService logService;
    private final RechargeService rechargeService;


    public RedemptionServiceImpl(UserMapper userMapper, ILogService logService, RechargeService rechargeService) {
        this.userMapper = userMapper;
        this.logService = logService;
        this.rechargeService = rechargeService;
    }

    @Override
    public List<RedemptionVo> getAllRedemptions(RedemptionQo qo, int pageNum, int pageSize) {
        Page<Redemption> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Redemption> wrapper = new LambdaQueryWrapper<>();
        
        if (qo.getId() != null) {
            wrapper.eq(Redemption::getId, qo.getId());
        }
        if (StringUtils.hasText(qo.getKey())) {
            wrapper.like(Redemption::getKey, qo.getKey());
        }
        if (StringUtils.hasText(qo.getName())) {
            wrapper.like(Redemption::getName, qo.getName());
        }
        if (qo.getStatus() != null) {
            wrapper.eq(Redemption::getStatus, qo.getStatus());
        }
        if (qo.getUserId() != null) {
            wrapper.eq(Redemption::getUserId, qo.getUserId());
        }
        if (qo.getUsedUserId() != null) {
            wrapper.eq(Redemption::getUsedUserId, qo.getUsedUserId());
        }
        
        wrapper.orderByDesc(Redemption::getId);
        
        Page<Redemption> resultPage = this.page(page, wrapper);
        return resultPage.getRecords().stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    @Override
    public long countRedemptions(RedemptionQo qo) {
        LambdaQueryWrapper<Redemption> wrapper = new LambdaQueryWrapper<>();
        
        if (qo.getId() != null) {
            wrapper.eq(Redemption::getId, qo.getId());
        }
        if (StringUtils.hasText(qo.getKey())) {
            wrapper.like(Redemption::getKey, qo.getKey());
        }
        if (StringUtils.hasText(qo.getName())) {
            wrapper.like(Redemption::getName, qo.getName());
        }
        if (qo.getStatus() != null) {
            wrapper.eq(Redemption::getStatus, qo.getStatus());
        }
        if (qo.getUserId() != null) {
            wrapper.eq(Redemption::getUserId, qo.getUserId());
        }
        if (qo.getUsedUserId() != null) {
            wrapper.eq(Redemption::getUsedUserId, qo.getUsedUserId());
        }
        
        return this.count(wrapper);
    }

    @Override
    public RedemptionVo getRedemptionById(Long id) {
        Redemption redemption = this.getById(id);
        return redemption != null ? convertToVo(redemption) : null;
    }

    @Override
    public RedemptionVo getRedemptionByKey(String key) {
        LambdaQueryWrapper<Redemption> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Redemption::getKey, key);
        Redemption redemption = this.getOne(wrapper);
        return redemption != null ? convertToVo(redemption) : null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<String> createRedemptions(RedemptionDto dto) {
        if (!StringUtils.hasText(dto.getName())) {
            throw new BusinessException("兑换码名称不能为空");
        }
        if (dto.getQuota() == null || dto.getQuota() <= 0) {
            throw new BusinessException("配额必须大于0");
        }
        
        int count = dto.getCount() != null && dto.getCount() > 0 ? dto.getCount() : 1;
        if (count > 100) {
            count = 100;
        }
        
        List<String> keys = new ArrayList<>();
        long now = System.currentTimeMillis() / 1000;
        
        for (int i = 0; i < count; i++) {
            String key = UUID.randomUUID().toString().replace("-", "");
            keys.add(key);
            
            Redemption redemption = new Redemption();
            redemption.setKey(key);
            redemption.setName(dto.getName());
            redemption.setQuota(dto.getQuota());
            redemption.setStatus(Constants.REDEMPTION_STATUS_UNUSED);
            redemption.setUserId(dto.getUserId());
            redemption.setExpiredTime(dto.getExpiredTime());
            redemption.setCreatedTime(now);
            
            this.save(redemption);
        }
        
        return keys;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateRedemption(RedemptionDto dto) {
        if (dto.getId() == null) {
            throw new BusinessException("无效的ID");
        }
        
        Redemption redemption = this.getById(dto.getId());
        if (redemption == null) {
            throw new BusinessException("兑换码不存在");
        }
        
        // 仅更新状态时的处理
        if (dto.getStatusOnly() != null && dto.getStatusOnly()) {
            redemption.setStatus(dto.getStatus());
            return this.updateById(redemption);
        }
        
        // 更新其他字段
        if (StringUtils.hasText(dto.getName())) {
            redemption.setName(dto.getName());
        }
        if (dto.getQuota() != null) {
            redemption.setQuota(dto.getQuota());
        }
        if (dto.getExpiredTime() != null) {
            redemption.setExpiredTime(dto.getExpiredTime());
        }
        
        return this.updateById(redemption);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRedemption(Long id) {
        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean redeemRedemption(String key, Long userId) {
        if (!StringUtils.hasText(key)) {
            throw new BusinessException("兑换码不能为空");
        }
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        
        LambdaQueryWrapper<Redemption> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Redemption::getKey, key);
        Redemption redemption = this.getOne(wrapper);
        
        if (redemption == null) {
            throw new BusinessException("兑换码不存在");
        }
        
        if (redemption.getStatus() == Constants.REDEMPTION_STATUS_USED) {
            throw new BusinessException("兑换码已使用");
        }
        
        if (redemption.getExpiredTime() != null
                && normalizeEpochSeconds(redemption.getExpiredTime()) < System.currentTimeMillis() / 1000) {
            throw new BusinessException("兑换码已过期");
        }
        
        // 更新用户配额
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        user.setQuota((user.getQuota() != null ? user.getQuota() : BigDecimal.ZERO).add(BigDecimal.valueOf(redemption.getQuota())) );
        userMapper.updateById(user);
        
        // 更新兑换码状态
        redemption.setStatus(Constants.REDEMPTION_STATUS_USED);
        redemption.setUsedUserId(userId);
        long now = System.currentTimeMillis() / 1000;
        redemption.setRedeemedTime(now);
        this.updateById(redemption);
        Recharge recharge = new Recharge();
        recharge.setRechargeSn("RC" + userId + System.currentTimeMillis() + StringUtil.generateRandomString(6));
        recharge.setUserId(String.valueOf(userId));
        recharge.setUserName(user.getUsername());
        recharge.setRechargeMoney(redemption.getQuota().doubleValue());
        recharge.setRechargeWay("\u5151\u6362\u7801");
        recharge.setPayStatus(PayStatusEnum.PAID.name());
        recharge.setPaymentPluginId("redemption_code");
        recharge.setReceivableNo("RC-" + key);
        recharge.setCreateTime(new Date());
        recharge.setPayTime(new Date());
        recharge.setCreatedAt(now);
        recharge.setUpdatedAt(now);
        recharge.setDeleted(0);
        rechargeService.save(recharge);
        // 记录日志
        logService.recordLog(userId, Constants.LOG_TYPE_SYSTEM, 
                "使用兑换码 " + key + " 获得配额 " + redemption.getQuota());
        
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteInvalidRedemptions() {
        LambdaQueryWrapper<Redemption> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Redemption::getStatus, Constants.REDEMPTION_STATUS_USED)
               .or(w -> w.lt(Redemption::getExpiredTime, System.currentTimeMillis() / 1000));
        
        List<Redemption> invalidList = this.list(wrapper);
        if (invalidList.isEmpty()) {
            return 0;
        }
        
        List<Long> ids = invalidList.stream().map(Redemption::getId).collect(Collectors.toList());
        this.removeByIds(ids);
        
        return ids.size();
    }

    private RedemptionVo convertToVo(Redemption redemption) {
        RedemptionVo vo = new RedemptionVo();
        BeanUtils.copyProperties(redemption, vo);
        return vo;
    }

    private long normalizeEpochSeconds(Long timestamp) {
        if (timestamp == null) {
            return 0L;
        }
        return timestamp > 10_000_000_000L ? timestamp / 1000 : timestamp;
    }
}
