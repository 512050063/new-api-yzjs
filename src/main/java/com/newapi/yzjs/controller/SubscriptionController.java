package com.newapi.yzjs.controller;

import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.SubscriptionPlan;
import com.newapi.yzjs.entity.UserSubscription;
import com.newapi.yzjs.service.ISubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
@Tag(name = "订阅套餐", description = "订阅套餐查询与管理")
public class SubscriptionController {

    private final ISubscriptionService subscriptionService;

    @Operation(summary = "获取可用套餐列表")
    @GetMapping("/subscription/plans")
    public Result<List<SubscriptionPlan>> listPlans() {
        return Result.ok(subscriptionService.listAvailablePlans());
    }

    @Operation(summary = "获取我的有效订阅")
    @GetMapping("/subscription/my")
    public Result<UserSubscription> mySubscription(@RequestAttribute("user_id") Long userId) {
        return Result.ok(subscriptionService.getActiveSubscription(userId));
    }

    @Operation(summary = "管理员：激活订阅")
    @PostMapping("/subscription/admin/activate")
    public Result<UserSubscription> activate(@RequestParam Long userId, @RequestParam Long planId) {
        return Result.ok(subscriptionService.activate(userId, planId, "admin"));
    }
}
