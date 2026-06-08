
package com.newapi.yzjs.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.User;
import com.newapi.yzjs.entity.dto.PricingDto;
import com.newapi.yzjs.entity.qo.PricingQo;
import com.newapi.yzjs.entity.vo.PricingResponse;
import com.newapi.yzjs.entity.vo.PricingVo;
import com.newapi.yzjs.service.IMigrationService;
import com.newapi.yzjs.service.IPricingService;
import com.newapi.yzjs.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@Tag(name = "定价管理", description = "定价管理接口")
public class PricingController {

    private final IPricingService pricingService;
    private final IUserService userService;
    private final IMigrationService migrationService;

    @Operation(summary = "获取定价信息")
    @GetMapping("/pricing")
    public Result<PricingResponse> getPricing() {
        String userGroup = getUserGroup();
        PricingResponse response = pricingService.getPricingResponse(userGroup);
        return Result.ok(response);
    }

    @Operation(summary = "获取定价信息")
    @GetMapping("/pricing/")
    public Result<PricingResponse> getPricingWithTrailingSlash() {
        return getPricing();
    }

    @Operation(summary = "创建定价")
    @PostMapping("/pricing")
    public Result<PricingVo> createPricing(@RequestBody PricingDto pricingDto) {
        PricingVo pricingVo = pricingService.createPricing(pricingDto);
        return Result.ok(pricingVo);
    }

    @Operation(summary = "更新定价")
    @PutMapping("/pricing/{id}")
    public Result<PricingVo> updatePricing(@PathVariable Long id, @RequestBody PricingDto pricingDto) {
        pricingDto.setId(id);
        PricingVo pricingVo = pricingService.updatePricing(pricingDto);
        return Result.ok(pricingVo);
    }

    @Operation(summary = "根据ID获取定价")
    @GetMapping("/pricing/{id}")
    public Result<PricingVo> getPricingById(@PathVariable Long id) {
        PricingVo pricingVo = pricingService.getPricingById(id);
        return Result.ok(pricingVo);
    }

    @Operation(summary = "删除定价")
    @DeleteMapping("/pricing/{id}")
    public Result<Boolean> deletePricing(@PathVariable Long id) {
        boolean success = pricingService.deletePricing(id);
        return Result.ok(success);
    }

    @Operation(summary = "批量删除定价")
    @DeleteMapping("/pricing/batch")
    public Result<Boolean> batchDeletePricings(@RequestBody List<Long> ids) {
        boolean success = pricingService.batchDeletePricings(ids);
        return Result.ok(success);
    }

    @Operation(summary = "获取定价列表（分页）")
    @GetMapping("/pricing/list")
    public Result<Page<PricingVo>> getPricingList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String modelName) {
        PricingQo pricingQo = new PricingQo();
        pricingQo.setModelName(modelName);
        Page<PricingVo> pricingPage = pricingService.getPricingPage(pricingQo, page, size);
        return Result.ok(pricingPage);
    }

    @Operation(summary = "统计定价数量")
    @GetMapping("/pricing/count")
    public Result<Long> countPricings(PricingQo pricingQo) {
        long count = pricingService.countPricings(pricingQo);
        return Result.ok(count);
    }

    @Operation(summary = "根据模型名称获取定价")
    @GetMapping("/pricing/model/{modelName}")
    public Result<PricingVo> getPricingByModelName(@PathVariable String modelName) {
        PricingVo pricingVo = pricingService.getPricingByModelName(modelName);
        return Result.ok(pricingVo);
    }

    @Operation(summary = "搜索定价")
    @GetMapping("/pricing/search")
    public Result<List<PricingVo>> searchPricings(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String modelName,
            @RequestParam(required = false) Integer vendorId,
            @RequestParam(required = false) Integer quotaType) {
        List<PricingVo> pricingList = pricingService.searchPricings(keyword, modelName, vendorId, quotaType);
        return Result.ok(pricingList);
    }

    @Operation(summary = "获取所有启用的定价")
    @GetMapping("/pricing/all")
    public Result<List<PricingVo>> getAllEnabledPricings() {
        List<PricingVo> pricingList = pricingService.getAllEnabledPricings();
        return Result.ok(pricingList);
    }

    @Operation(summary = "数据迁移：从Option表迁移配置到Pricing表")
    @PostMapping("/pricing/migrate")
    public Result<Integer> migratePricing() {
        IMigrationService.MigrationResult result = migrationService.migrateFromOptions(true);
        return Result.ok(result.getSuccessCount());
    }

    private String getUserGroup() {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal != null && !(principal instanceof String && "anonymousUser".equals(principal))) {
                if (principal instanceof String) {
                    Long userId = Long.parseLong((String) principal);
                    User user = userService.getById(userId);
                    if (user != null && user.getGroup() != null) {
                        return user.getGroup();
                    }
                }
            }
        } catch (Exception e) {
            log.error("获取用户分组失败", e);
        }
        return null;
    }
}
