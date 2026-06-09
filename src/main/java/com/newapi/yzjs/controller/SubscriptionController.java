
package com.newapi.yzjs.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.yzjs.common.PageEntity;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.SubscriptionPlan;
import com.newapi.yzjs.entity.SubscriptionOrder;
import com.newapi.yzjs.entity.UserSubscription;
import com.newapi.yzjs.entity.dto.SubscriptionPlanDto;
import com.newapi.yzjs.entity.qo.SubscriptionPlanQo;
import com.newapi.yzjs.entity.qo.SubscriptionOrderQo;
import com.newapi.yzjs.entity.qo.UserSubscriptionQo;
import com.newapi.yzjs.entity.vo.SubscriptionPlanVo;

import com.newapi.yzjs.mapper.SubscriptionOrderMapper;
import com.newapi.yzjs.mapper.UserSubscriptionMapper;
import com.newapi.yzjs.mapper.SubscriptionPlanMapper;
import com.newapi.yzjs.security.SecurityUtils;
import com.newapi.yzjs.service.ISubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/subscription")
@Tag(name = "订阅管理", description = "订阅管理接口")
public class SubscriptionController {

    private final ISubscriptionService subscriptionService;
    private final SubscriptionOrderMapper subscriptionOrderMapper;
    private final UserSubscriptionMapper userSubscriptionMapper;
    private final SubscriptionPlanMapper subscriptionPlanMapper;

    @Operation(summary = "创建订阅套餐")
    @PostMapping("/plan/create")
    public Result<Boolean> createPlan(@RequestBody SubscriptionPlanDto dto) {
        boolean success = subscriptionService.createPlan(dto);
        return Result.ok(success);
    }

    @Operation(summary = "更新订阅套餐")
    @PutMapping("/plan/update")
    public Result<Boolean> updatePlan(@RequestBody SubscriptionPlanDto dto) {
        boolean success = subscriptionService.updatePlan(dto);
        return Result.ok(success);
    }

    @Operation(summary = "根据ID获取订阅套餐")
    @GetMapping("/plan/{id}")
    public Result<SubscriptionPlanVo> getPlanById(@PathVariable Long id) {
        SubscriptionPlanVo vo = subscriptionService.getPlanById(id);
        return Result.ok(vo);
    }

    @Operation(summary = "删除订阅套餐")
    @DeleteMapping("/plan/{id}")
    public Result<Boolean> deletePlan(@PathVariable Long id) {
        boolean success = subscriptionService.deletePlan(id);
        return Result.ok(success);
    }

    @Operation(summary = "获取启用的订阅套餐")
    @GetMapping("/plan/enabled")
    public Result<List<SubscriptionPlanVo>> getEnabledPlans() {
        List<SubscriptionPlanVo> plans = subscriptionService.getEnabledPlans();
        return Result.ok(plans);
    }

    @Operation(summary = "分页查询订阅套餐列表")
    @PostMapping("/plan/list")
    public Result<Page<SubscriptionPlanVo>> getPlanList(@RequestBody PageEntity<SubscriptionPlanQo> page) {
        SubscriptionPlanQo qo = page.getEntity();
        
        LambdaQueryWrapper<SubscriptionPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ObjectUtil.isNotNull(qo.getId()), SubscriptionPlan::getId, qo.getId());
        wrapper.like(StrUtil.isNotBlank(qo.getTitle()), SubscriptionPlan::getTitle, qo.getTitle());
        wrapper.eq(ObjectUtil.isNotNull(qo.getEnabled()), SubscriptionPlan::getEnabled, qo.getEnabled());
        wrapper.eq(StrUtil.isNotBlank(qo.getCurrency()), SubscriptionPlan::getCurrency, qo.getCurrency());
        wrapper.eq(StrUtil.isNotBlank(qo.getDurationUnit()), SubscriptionPlan::getDurationUnit, qo.getDurationUnit());
        wrapper.eq(StrUtil.isNotBlank(qo.getQuotaResetPeriod()), SubscriptionPlan::getQuotaResetPeriod, qo.getQuotaResetPeriod());
        wrapper.orderByDesc(SubscriptionPlan::getSortOrder)
               .orderByDesc(SubscriptionPlan::getId);
        
        Page<SubscriptionPlan> resultPage = subscriptionService.page(Page.of(page.getPageNum(), page.getPageSize()), wrapper);
        
        Page<SubscriptionPlanVo> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        voPage.setRecords(resultPage.getRecords().stream().map(plan -> {
            SubscriptionPlanVo vo = new SubscriptionPlanVo();
            BeanUtils.copyProperties(plan, vo);
            return vo;
        }).collect(Collectors.toList()));
        
        return Result.ok(voPage);
    }

    @Operation(summary = "创建用户订阅")
    @PostMapping("/user/create")
    public Result<Boolean> createUserSubscription(@RequestBody UserSubscription userSubscription) {
        boolean success = subscriptionService.createUserSubscription(userSubscription);
        return Result.ok(success);
    }

    @Operation(summary = "更新用户订阅")
    @PutMapping("/user/update")
    public Result<Boolean> updateUserSubscription(@RequestBody UserSubscription userSubscription) {
        boolean success = subscriptionService.updateUserSubscription(userSubscription);
        return Result.ok(success);
    }

    @Operation(summary = "根据ID获取用户订阅")
    @GetMapping("/user/{id}")
    public Result<UserSubscription> getUserSubscriptionById(@PathVariable Long id) {
        UserSubscription subscription = subscriptionService.getUserSubscriptionById(id);
        return Result.ok(subscription);
    }

    @Operation(summary = "删除用户订阅")
    @DeleteMapping("/user/{id}")
    public Result<Boolean> deleteUserSubscription(@PathVariable Long id) {
        boolean success = subscriptionService.deleteUserSubscription(id);
        return Result.ok(success);
    }

    @Operation(summary = "获取当前用户的订阅列表")
    @GetMapping("/user/my")
    public Result<List<UserSubscription>> getMySubscriptions() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<UserSubscription> subscriptions = subscriptionService.getUserSubscriptions(userId);
        return Result.ok(subscriptions);
    }

    @Operation(summary = "分页查询用户订阅列表")
    @PostMapping("/user/list")
    public Result<Page<UserSubscription>> getUserSubscriptionList(@RequestBody PageEntity<UserSubscriptionQo> page) {
        UserSubscriptionQo qo = page.getEntity();
        
        LambdaQueryWrapper<UserSubscription> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ObjectUtil.isNotNull(qo.getId()), UserSubscription::getId, qo.getId());
        wrapper.eq(ObjectUtil.isNotNull(qo.getUserId()), UserSubscription::getUserId, qo.getUserId());
        wrapper.eq(ObjectUtil.isNotNull(qo.getPlanId()), UserSubscription::getPlanId, qo.getPlanId());
        wrapper.eq(StrUtil.isNotBlank(qo.getStatus()), UserSubscription::getStatus, qo.getStatus());
        wrapper.eq(StrUtil.isNotBlank(qo.getSource()), UserSubscription::getSource, qo.getSource());
        wrapper.eq(StrUtil.isNotBlank(qo.getUpgradeGroup()), UserSubscription::getUpgradeGroup, qo.getUpgradeGroup());
        wrapper.orderByDesc(UserSubscription::getId);
        
        Page<UserSubscription> resultPage = new Page<>(page.getPageNum(), page.getPageSize());
        resultPage = userSubscriptionMapper.selectPage(resultPage, wrapper);
        
        return Result.ok(resultPage);
    }

    @Operation(summary = "创建订阅订单")
    @PostMapping("/order/create")
    public Result<Boolean> createSubscriptionOrder(@RequestBody SubscriptionOrder order) {
        boolean success = subscriptionService.createOrder(order);
        return Result.ok(success);
    }

    @Operation(summary = "更新订阅订单")
    @PutMapping("/order/update")
    public Result<Boolean> updateSubscriptionOrder(@RequestBody SubscriptionOrder order) {
        boolean success = subscriptionService.updateOrder(order);
        return Result.ok(success);
    }

    @Operation(summary = "根据ID获取订阅订单")
    @GetMapping("/order/{id}")
    public Result<SubscriptionOrder> getSubscriptionOrderById(@PathVariable Long id) {
        SubscriptionOrder order = subscriptionOrderMapper.selectById(id);
        return Result.ok(order);
    }

    @Operation(summary = "删除订阅订单")
    @DeleteMapping("/order/{id}")
    public Result<Boolean> deleteSubscriptionOrder(@PathVariable Long id) {
        return Result.ok(subscriptionOrderMapper.deleteById(id) > 0);
    }

    @Operation(summary = "分页查询订阅订单列表")
    @PostMapping("/order/list")
    public Result<Page<SubscriptionOrder>> getSubscriptionOrderList(@RequestBody PageEntity<SubscriptionOrderQo> page) {
        SubscriptionOrderQo qo = page.getEntity();
        
        LambdaQueryWrapper<SubscriptionOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ObjectUtil.isNotNull(qo.getId()), SubscriptionOrder::getId, qo.getId());
        wrapper.eq(ObjectUtil.isNotNull(qo.getUserId()), SubscriptionOrder::getUserId, qo.getUserId());
        wrapper.eq(ObjectUtil.isNotNull(qo.getPlanId()), SubscriptionOrder::getPlanId, qo.getPlanId());
        wrapper.eq(StrUtil.isNotBlank(qo.getTradeNo()), SubscriptionOrder::getTradeNo, qo.getTradeNo());
        wrapper.eq(StrUtil.isNotBlank(qo.getStatus()), SubscriptionOrder::getStatus, qo.getStatus());
        wrapper.eq(StrUtil.isNotBlank(qo.getPaymentMethod()), SubscriptionOrder::getPaymentMethod, qo.getPaymentMethod());
        wrapper.eq(StrUtil.isNotBlank(qo.getPaymentProvider()), SubscriptionOrder::getPaymentProvider, qo.getPaymentProvider());
        wrapper.orderByDesc(SubscriptionOrder::getId);
        
        Page<SubscriptionOrder> resultPage = new Page<>(page.getPageNum(), page.getPageSize());
        resultPage = subscriptionOrderMapper.selectPage(resultPage, wrapper);
        
        return Result.ok(resultPage);
    }
}
