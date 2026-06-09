
package com.newapi.yzjs.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.yzjs.common.PageEntity;

import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.Redemption;
import com.newapi.yzjs.entity.dto.RedemptionDto;
import com.newapi.yzjs.entity.qo.RedemptionQo;
import com.newapi.yzjs.entity.vo.RedemptionVo;

import com.newapi.yzjs.security.SecurityUtils;
import com.newapi.yzjs.service.IRedemptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/redemption")
@Tag(name = "兑换码管理", description = "兑换码管理接口")
public class RedemptionController {

    private final IRedemptionService redemptionService;

    @Operation(summary = "获取所有兑换码（管理员）")
    @PostMapping("/list")
    public Result<Page<Redemption>> getAllRedemptions(@RequestBody PageEntity<RedemptionQo> page) {
        RedemptionQo qo = page.getEntity();

        LambdaQueryWrapper<Redemption> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ObjectUtil.isNotNull(qo.getId()), Redemption::getId, qo.getId());
        wrapper.like(StrUtil.isNotBlank(qo.getKey()), Redemption::getKey, qo.getKey());
        wrapper.like(StrUtil.isNotBlank(qo.getName()), Redemption::getName, qo.getName());
        wrapper.eq(ObjectUtil.isNotNull(qo.getStatus()), Redemption::getStatus, qo.getStatus());
        wrapper.eq(ObjectUtil.isNotNull(qo.getUserId()), Redemption::getUserId, qo.getUserId());
        wrapper.eq(ObjectUtil.isNotNull(qo.getUsedUserId()), Redemption::getUsedUserId, qo.getUsedUserId());
        wrapper.orderByDesc(Redemption::getId);

        Page<Redemption> resultPage = redemptionService.page(Page.of(page.getPageNum(), page.getPageSize()), wrapper);
        return Result.ok(resultPage);
    }

    @Operation(summary = "根据ID获取兑换码")
    @GetMapping("/{id}")
    public Result<RedemptionVo> getRedemptionById(@PathVariable Long id) {
        RedemptionVo redemption = redemptionService.getRedemptionById(id);
        return Result.ok(redemption);
    }

    @Operation(summary = "创建兑换码")
    @PostMapping("/create")
    public Result<List<String>> createRedemptions(@RequestBody RedemptionDto dto) {
        List<String> keys = redemptionService.createRedemptions(dto);
        return Result.ok(keys);
    }

    @Operation(summary = "更新兑换码")
    @PutMapping("/update")
    public Result<Boolean> updateRedemption(@RequestBody RedemptionDto dto) {
        boolean success = redemptionService.updateRedemption(dto);
        return Result.ok(success);
    }

    @Operation(summary = "删除兑换码")
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteRedemption(@PathVariable Long id) {
        boolean success = redemptionService.deleteRedemption(id);
        return Result.ok(success);
    }

    @Operation(summary = "使用兑换码")
    @PostMapping("/redeem")
    public Result<Boolean> redeemRedemption(@RequestBody Map<String, String> params) {
        String key = params.get("key");
        Long userId = SecurityUtils.getCurrentUserId();
        boolean success = redemptionService.redeemRedemption(key, userId);
        return Result.ok(success);
    }

    @Operation(summary = "删除无效的兑换码（管理员）")
    @DeleteMapping("/invalid")
    public Result<Integer> deleteInvalidRedemptions() {
        int count = redemptionService.deleteInvalidRedemptions();
        return Result.ok(count);
    }
}

