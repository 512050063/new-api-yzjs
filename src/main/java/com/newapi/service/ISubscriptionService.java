package com.newapi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.entity.SubscriptionPlan;
import com.newapi.entity.SubscriptionOrder;
import com.newapi.entity.UserSubscription;
import com.newapi.entity.SubscriptionPreConsumeRecord;
import com.newapi.entity.dto.SubscriptionPlanDto;
import com.newapi.entity.qo.SubscriptionPlanQo;
import com.newapi.entity.vo.SubscriptionPlanVo;

import java.util.List;

public interface ISubscriptionService extends IService<SubscriptionPlan> {

    List<SubscriptionPlanVo> getEnabledPlans();

    SubscriptionPlanVo getPlanById(Long id);

    List<SubscriptionPlanVo> getAllPlans(SubscriptionPlanQo qo, int pageNum, int pageSize);

    long countPlans(SubscriptionPlanQo qo);

    boolean createPlan(SubscriptionPlanDto dto);

    boolean updatePlan(SubscriptionPlanDto dto);

    boolean updatePlanStatus(Long id, Boolean enabled);

    boolean deletePlan(Long id);

    boolean createOrder(SubscriptionOrder order);

    SubscriptionOrder getOrderByTradeNo(String tradeNo);

    boolean updateOrder(SubscriptionOrder order);

    boolean createUserSubscription(UserSubscription subscription);

    UserSubscription getUserSubscriptionById(Long id);

    List<UserSubscription> getUserSubscriptions(Long userId);

    List<UserSubscription> getActiveUserSubscriptions(Long userId);

    boolean updateUserSubscription(UserSubscription subscription);

    boolean invalidateUserSubscription(Long id);

    boolean deleteUserSubscription(Long id);

    boolean adminBindSubscription(Long userId, Long planId);

    boolean createPreConsumeRecord(SubscriptionPreConsumeRecord record);

    SubscriptionPreConsumeRecord getPreConsumeRecordByRequestId(String requestId);

    boolean updatePreConsumeRecord(SubscriptionPreConsumeRecord record);
}
