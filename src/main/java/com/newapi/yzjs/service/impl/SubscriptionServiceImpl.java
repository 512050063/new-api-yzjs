package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.entity.SubscriptionPlan;
import com.newapi.yzjs.entity.UserSubscription;
import com.newapi.yzjs.mapper.SubscriptionPlanMapper;
import com.newapi.yzjs.mapper.UserSubscriptionMapper;
import com.newapi.yzjs.service.ISubscriptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class SubscriptionServiceImpl implements ISubscriptionService {

    private final SubscriptionPlanMapper planMapper;
    private final UserSubscriptionMapper subscriptionMapper;

    public SubscriptionServiceImpl(SubscriptionPlanMapper planMapper, UserSubscriptionMapper subscriptionMapper) {
        this.planMapper = planMapper;
        this.subscriptionMapper = subscriptionMapper;
    }

    @Override
    public List<SubscriptionPlan> listAvailablePlans() {
        return planMapper.selectList(new LambdaQueryWrapper<SubscriptionPlan>()
                .eq(SubscriptionPlan::getEnabled, 1)
                .eq(SubscriptionPlan::getDeleted, 0)
                .orderByAsc(SubscriptionPlan::getSortOrder));
    }

    @Override
    public SubscriptionPlan getPlan(Long planId) {
        return planMapper.selectById(planId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserSubscription activate(Long userId, Long planId, String source) {
        SubscriptionPlan plan = planMapper.selectById(planId);
        if (plan == null || plan.getEnabled() == null || plan.getEnabled() != 1) {
            throw new BusinessException("套餐不存在或已禁用");
        }
        long now = System.currentTimeMillis() / 1000;
        long duration = calculateDuration(plan);

        UserSubscription sub = new UserSubscription();
        sub.setUserId(userId);
        sub.setPlanId(planId);
        sub.setAmountTotal(plan.getTotalAmount() == null ? 0L : plan.getTotalAmount());
        sub.setAmountUsed(0L);
        sub.setStartTime(now);
        sub.setEndTime(now + duration);
        sub.setStatus("active");
        sub.setSource(source == null ? "order" : source);
        sub.setLastResetTime(now);
        sub.setNextResetTime(calculateNextReset(now, plan));
        sub.setUpgradeGroup(plan.getUpgradeGroup());
        sub.setCreatedAt(new java.util.Date(now * 1000));
        sub.setUpdatedAt(new java.util.Date(now * 1000));
        subscriptionMapper.insert(sub);

        log.info("用户 {} 激活订阅套餐 {}，时长 {} 秒，额度 {}", userId, planId, duration, sub.getAmountTotal());
        return sub;
    }

    @Override
    public UserSubscription getActiveSubscription(Long userId) {
        long now = System.currentTimeMillis() / 1000;
        List<UserSubscription> list = subscriptionMapper.selectList(new LambdaQueryWrapper<UserSubscription>()
                .eq(UserSubscription::getUserId, userId)
                .eq(UserSubscription::getStatus, "active")
                .gt(UserSubscription::getEndTime, now)
                .orderByDesc(UserSubscription::getEndTime));
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean consumeQuota(Long userId, long amount) {
        UserSubscription sub = getActiveSubscription(userId);
        if (sub == null) return false;
        long used = sub.getAmountUsed() == null ? 0 : sub.getAmountUsed();
        long total = sub.getAmountTotal() == null ? 0 : sub.getAmountTotal();
        if (used + amount > total) return false;
        return subscriptionMapper.update(null, new LambdaUpdateWrapper<UserSubscription>()
                .eq(UserSubscription::getId, sub.getId())
                .set(UserSubscription::getAmountUsed, used + amount)
                .set(UserSubscription::getUpdatedAt, new java.util.Date())) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int resetExpiredQuotas() {
        long now = System.currentTimeMillis() / 1000;
        List<UserSubscription> list = subscriptionMapper.selectList(new LambdaQueryWrapper<UserSubscription>()
                .eq(UserSubscription::getStatus, "active")
                .le(UserSubscription::getNextResetTime, now)
                .gt(UserSubscription::getEndTime, now));
        int count = 0;
        for (UserSubscription sub : list) {
            SubscriptionPlan plan = planMapper.selectById(sub.getPlanId());
            if (plan == null || !"cycle".equals(plan.getQuotaResetPeriod())) continue;
            subscriptionMapper.update(null, new LambdaUpdateWrapper<UserSubscription>()
                    .eq(UserSubscription::getId, sub.getId())
                    .set(UserSubscription::getAmountUsed, 0)
                    .set(UserSubscription::getLastResetTime, now)
                    .set(UserSubscription::getNextResetTime, calculateNextReset(now, plan))
                    .set(UserSubscription::getUpdatedAt, new java.util.Date()));
            count++;
        }
        return count;
    }

    private long calculateDuration(SubscriptionPlan plan) {
        String unit = plan.getDurationUnit();
        long value = plan.getDurationValue() == null ? 1 : plan.getDurationValue();
        if ("custom".equals(unit)) return plan.getCustomSeconds() == null ? 0 : plan.getCustomSeconds();
        if ("year".equals(unit)) return value * 365L * 24 * 3600;
        if ("day".equals(unit)) return value * 24 * 3600;
        if ("week".equals(unit)) return value * 7 * 24 * 3600;
        return value * 30L * 24 * 3600; // month 默认
    }

    private long calculateNextReset(long now, SubscriptionPlan plan) {
        String period = plan.getQuotaResetPeriod();
        if ("daily".equals(period)) return now + 24 * 3600;
        if ("weekly".equals(period)) return now + 7 * 24 * 3600;
        if ("monthly".equals(period)) return now + 30L * 24 * 3600;
        if ("cycle".equals(period)) return now + (plan.getQuotaResetCustomSeconds() == null ? 30L * 24 * 3600 : plan.getQuotaResetCustomSeconds());
        return 0; // never
    }
}
