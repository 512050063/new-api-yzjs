package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.constant.Constants;
import com.newapi.yzjs.entity.SubscriptionPlan;
import com.newapi.yzjs.entity.SubscriptionOrder;
import com.newapi.yzjs.entity.UserSubscription;
import com.newapi.yzjs.entity.SubscriptionPreConsumeRecord;
import com.newapi.yzjs.entity.dto.SubscriptionPlanDto;
import com.newapi.yzjs.entity.qo.SubscriptionPlanQo;
import com.newapi.yzjs.entity.vo.SubscriptionPlanVo;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.mapper.SubscriptionPlanMapper;
import com.newapi.yzjs.mapper.SubscriptionOrderMapper;
import com.newapi.yzjs.mapper.UserSubscriptionMapper;
import com.newapi.yzjs.mapper.SubscriptionPreConsumeRecordMapper;
import com.newapi.yzjs.service.ISubscriptionService;
import com.newapi.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SubscriptionServiceImpl extends ServiceImpl<SubscriptionPlanMapper, SubscriptionPlan> implements ISubscriptionService {

    private final SubscriptionOrderMapper orderMapper;
    private final UserSubscriptionMapper userSubscriptionMapper;
    private final SubscriptionPreConsumeRecordMapper preConsumeRecordMapper;

    public SubscriptionServiceImpl(
            SubscriptionOrderMapper orderMapper,
            UserSubscriptionMapper userSubscriptionMapper,
            SubscriptionPreConsumeRecordMapper preConsumeRecordMapper) {
        this.orderMapper = orderMapper;
        this.userSubscriptionMapper = userSubscriptionMapper;
        this.preConsumeRecordMapper = preConsumeRecordMapper;
    }

    @Override
    public List<SubscriptionPlanVo> getEnabledPlans() {
        LambdaQueryWrapper<SubscriptionPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SubscriptionPlan::getEnabled, true)
               .orderByDesc(SubscriptionPlan::getSortOrder)
               .orderByDesc(SubscriptionPlan::getId);
        return this.list(wrapper).stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    @Override
    public SubscriptionPlanVo getPlanById(Long id) {
        SubscriptionPlan plan = this.getById(id);
        if (plan == null) {
            throw new BusinessException("订阅计划不存在");
        }
        return convertToVo(plan);
    }

    @Override
    public List<SubscriptionPlanVo> getAllPlans(SubscriptionPlanQo qo, int pageNum, int pageSize) {
        Page<SubscriptionPlan> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SubscriptionPlan> wrapper = new LambdaQueryWrapper<>();
        
        if (qo.getId() != null) {
            wrapper.eq(SubscriptionPlan::getId, qo.getId());
        }
        if (StringUtils.hasText(qo.getTitle())) {
            wrapper.like(SubscriptionPlan::getTitle, qo.getTitle());
        }
        if (qo.getEnabled() != null) {
            wrapper.eq(SubscriptionPlan::getEnabled, qo.getEnabled());
        }
        if (StringUtils.hasText(qo.getCurrency())) {
            wrapper.eq(SubscriptionPlan::getCurrency, qo.getCurrency());
        }
        if (StringUtils.hasText(qo.getDurationUnit())) {
            wrapper.eq(SubscriptionPlan::getDurationUnit, qo.getDurationUnit());
        }
        if (StringUtils.hasText(qo.getQuotaResetPeriod())) {
            wrapper.eq(SubscriptionPlan::getQuotaResetPeriod, qo.getQuotaResetPeriod());
        }
        
        wrapper.orderByDesc(SubscriptionPlan::getSortOrder)
               .orderByDesc(SubscriptionPlan::getId);
        
        Page<SubscriptionPlan> resultPage = this.page(page, wrapper);
        return resultPage.getRecords().stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    @Override
    public long countPlans(SubscriptionPlanQo qo) {
        LambdaQueryWrapper<SubscriptionPlan> wrapper = new LambdaQueryWrapper<>();
        
        if (qo.getId() != null) {
            wrapper.eq(SubscriptionPlan::getId, qo.getId());
        }
        if (StringUtils.hasText(qo.getTitle())) {
            wrapper.like(SubscriptionPlan::getTitle, qo.getTitle());
        }
        if (qo.getEnabled() != null) {
            wrapper.eq(SubscriptionPlan::getEnabled, qo.getEnabled());
        }
        if (StringUtils.hasText(qo.getCurrency())) {
            wrapper.eq(SubscriptionPlan::getCurrency, qo.getCurrency());
        }
        if (StringUtils.hasText(qo.getDurationUnit())) {
            wrapper.eq(SubscriptionPlan::getDurationUnit, qo.getDurationUnit());
        }
        if (StringUtils.hasText(qo.getQuotaResetPeriod())) {
            wrapper.eq(SubscriptionPlan::getQuotaResetPeriod, qo.getQuotaResetPeriod());
        }
        
        return this.count(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createPlan(SubscriptionPlanDto dto) {
        if (!StringUtils.hasText(dto.getTitle())) {
            throw new BusinessException("套餐标题不能为空");
        }
        if (dto.getPriceAmount() != null && dto.getPriceAmount() < 0) {
            throw new BusinessException("价格不能为负数");
        }
        if (dto.getTotalAmount() != null && dto.getTotalAmount() < 0) {
            throw new BusinessException("总额度不能为负数");
        }
        
        SubscriptionPlan plan = new SubscriptionPlan();
        BeanUtils.copyProperties(dto, plan);
        
        if (!StringUtils.hasText(plan.getCurrency())) {
            plan.setCurrency("USD");
        }
        if (!StringUtils.hasText(plan.getDurationUnit())) {
            plan.setDurationUnit("month");
        }
        if (plan.getDurationValue() == null && !"custom".equals(plan.getDurationUnit())) {
            plan.setDurationValue(1);
        }
        if (plan.getEnabled() == null) {
            plan.setEnabled(false);
        }
        if (plan.getSortOrder() == null) {
            plan.setSortOrder(0);
        }
        
        long now = System.currentTimeMillis() / 1000;
        plan.setCreatedAt(now);
        plan.setUpdatedAt(now);
        
        return this.save(plan);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePlan(SubscriptionPlanDto dto) {
        if (dto.getId() == null) {
            throw new BusinessException("无效的ID");
        }
        if (!StringUtils.hasText(dto.getTitle())) {
            throw new BusinessException("套餐标题不能为空");
        }
        if (dto.getPriceAmount() != null && dto.getPriceAmount() < 0) {
            throw new BusinessException("价格不能为负数");
        }
        if (dto.getTotalAmount() != null && dto.getTotalAmount() < 0) {
            throw new BusinessException("总额度不能为负数");
        }
        
        SubscriptionPlan plan = this.getById(dto.getId());
        if (plan == null) {
            throw new BusinessException("订阅计划不存在");
        }
        
        BeanUtils.copyProperties(dto, plan);
        
        if (!StringUtils.hasText(plan.getCurrency())) {
            plan.setCurrency("USD");
        }
        if (!StringUtils.hasText(plan.getDurationUnit())) {
            plan.setDurationUnit("month");
        }
        if (plan.getDurationValue() == null && !"custom".equals(plan.getDurationUnit())) {
            plan.setDurationValue(1);
        }
        
        plan.setUpdatedAt(System.currentTimeMillis() / 1000);
        
        return this.updateById(plan);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePlanStatus(Long id, Boolean enabled) {
        SubscriptionPlan plan = this.getById(id);
        if (plan == null) {
            throw new BusinessException("订阅计划不存在");
        }
        plan.setEnabled(enabled);
        plan.setUpdatedAt(System.currentTimeMillis() / 1000);
        return this.updateById(plan);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deletePlan(Long id) {
        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createOrder(SubscriptionOrder order) {
        return orderMapper.insert(order) > 0;
    }

    @Override
    public SubscriptionOrder getOrderByTradeNo(String tradeNo) {
        LambdaQueryWrapper<SubscriptionOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SubscriptionOrder::getTradeNo, tradeNo);
        return orderMapper.selectOne(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOrder(SubscriptionOrder order) {
        return orderMapper.updateById(order) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createUserSubscription(UserSubscription subscription) {
        long now = System.currentTimeMillis() / 1000;
        subscription.setCreatedAt(now);
        subscription.setUpdatedAt(now);
        return userSubscriptionMapper.insert(subscription) > 0;
    }

    @Override
    public UserSubscription getUserSubscriptionById(Long id) {
        return userSubscriptionMapper.selectById(id);
    }

    @Override
    public List<UserSubscription> getUserSubscriptions(Long userId) {
        LambdaQueryWrapper<UserSubscription> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserSubscription::getUserId, userId)
               .orderByDesc(UserSubscription::getId);
        return userSubscriptionMapper.selectList(wrapper);
    }

    @Override
    public List<UserSubscription> getActiveUserSubscriptions(Long userId) {
        LambdaQueryWrapper<UserSubscription> wrapper = new LambdaQueryWrapper<>();
        long now = System.currentTimeMillis() / 1000;
        wrapper.eq(UserSubscription::getUserId, userId)
               .eq(UserSubscription::getStatus, "active")
               .gt(UserSubscription::getEndTime, now)
               .orderByDesc(UserSubscription::getId);
        return userSubscriptionMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUserSubscription(UserSubscription subscription) {
        subscription.setUpdatedAt(System.currentTimeMillis() / 1000);
        return userSubscriptionMapper.updateById(subscription) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean invalidateUserSubscription(Long id) {
        UserSubscription subscription = userSubscriptionMapper.selectById(id);
        if (subscription == null) {
            throw new BusinessException("订阅不存在");
        }
        subscription.setStatus("inactive");
        subscription.setUpdatedAt(System.currentTimeMillis() / 1000);
        return userSubscriptionMapper.updateById(subscription) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteUserSubscription(Long id) {
        return userSubscriptionMapper.deleteById(id) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean adminBindSubscription(Long userId, Long planId) {
        SubscriptionPlan plan = this.getById(planId);
        if (plan == null) {
            throw new BusinessException("订阅计划不存在");
        }
        
        UserSubscription subscription = new UserSubscription();
        subscription.setUserId(userId);
        subscription.setPlanId(planId);
        subscription.setAmountTotal(plan.getTotalAmount());
        subscription.setAmountUsed(0L);
        subscription.setStatus("active");
        subscription.setSource("admin");
        subscription.setUpgradeGroup(plan.getUpgradeGroup());
        
        long now = System.currentTimeMillis() / 1000;
        subscription.setStartTime(now);
        
        long durationSeconds = calculateDurationSeconds(plan);
        subscription.setEndTime(now + durationSeconds);
        
        subscription.setLastResetTime(now);
        subscription.setNextResetTime(calculateNextResetTime(now, plan));
        
        return createUserSubscription(subscription);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createPreConsumeRecord(SubscriptionPreConsumeRecord record) {
        long now = System.currentTimeMillis() / 1000;
        record.setCreatedAt(now);
        record.setUpdatedAt(now);
        return preConsumeRecordMapper.insert(record) > 0;
    }

    @Override
    public SubscriptionPreConsumeRecord getPreConsumeRecordByRequestId(String requestId) {
        LambdaQueryWrapper<SubscriptionPreConsumeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SubscriptionPreConsumeRecord::getRequestId, requestId);
        return preConsumeRecordMapper.selectOne(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePreConsumeRecord(SubscriptionPreConsumeRecord record) {
        record.setUpdatedAt(System.currentTimeMillis() / 1000);
        return preConsumeRecordMapper.updateById(record) > 0;
    }

    private SubscriptionPlanVo convertToVo(SubscriptionPlan plan) {
        SubscriptionPlanVo vo = new SubscriptionPlanVo();
        BeanUtils.copyProperties(plan, vo);
        return vo;
    }

    private long calculateDurationSeconds(SubscriptionPlan plan) {
        if ("custom".equals(plan.getDurationUnit()) && plan.getCustomSeconds() != null) {
            return plan.getCustomSeconds();
        }
        
        int value = plan.getDurationValue() != null ? plan.getDurationValue() : 1;
        
        switch (plan.getDurationUnit()) {
            case "day":
                return value * 86400L;
            case "week":
                return value * 604800L;
            case "month":
                return value * 2592000L;
            case "year":
                return value * 31536000L;
            default:
                return 2592000L;
        }
    }

    private long calculateNextResetTime(long now, SubscriptionPlan plan) {
        if (plan.getQuotaResetPeriod() == null || "none".equals(plan.getQuotaResetPeriod())) {
            return 0;
        }
        
        if ("custom".equals(plan.getQuotaResetPeriod()) && plan.getQuotaResetCustomSeconds() != null) {
            return now + plan.getQuotaResetCustomSeconds();
        }
        
        switch (plan.getQuotaResetPeriod()) {
            case "daily":
                return now + 86400L;
            case "weekly":
                return now + 604800L;
            case "monthly":
                return now + 2592000L;
            default:
                return 0;
        }
    }
}
