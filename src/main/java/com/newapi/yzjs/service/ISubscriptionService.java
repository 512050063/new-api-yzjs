package com.newapi.yzjs.service;

import com.newapi.yzjs.entity.SubscriptionPlan;
import com.newapi.yzjs.entity.UserSubscription;

import java.util.List;

public interface ISubscriptionService {

    List<SubscriptionPlan> listAvailablePlans();

    SubscriptionPlan getPlan(Long planId);

    /** 购买/激活订阅（订单支付成功后调用） */
    UserSubscription activate(Long userId, Long planId, String source);

    /** 获取当前有效订阅 */
    UserSubscription getActiveSubscription(Long userId);

    /** 扣减订阅额度，返回是否成功 */
    boolean consumeQuota(Long userId, long amount);

    /** 重置到期订阅的额度，返回重置数量 */
    int resetExpiredQuotas();
}
