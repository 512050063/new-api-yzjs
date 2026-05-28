
package com.newapi.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.common.PageEntity;
import com.newapi.common.PageResult;
import com.newapi.common.Result;
import com.newapi.entity.Redemption;
import com.newapi.entity.dto.RedemptionDto;
import com.newapi.entity.qo.RedemptionQo;
import com.newapi.entity.vo.RedemptionVo;
import com.newapi.security.SecurityUtils;
import com.newapi.service.IRedemptionService;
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
    public Result&lt;PageResult&lt;RedemptionVo&gt;&gt; getAllRedemptions(@RequestBody PageEntity&lt;RedemptionQo&gt; page) {
        RedemptionQo qo = page.getEntity();

        LambdaQueryWrapper&lt;Redemption&gt; wrapper = new LambdaQueryWrapper&lt;&gt;();
        wrapper.eq(ObjectUtil.isNotNull(qo.getId()), Redemption::getId, qo.getId());
        wrapper.like(StrUtil.isNotBlank(qo.getKey()), Redemption::getKey, qo.getKey());
        wrapper.like(StrUtil.isNotBlank(qo.getName()), Redemption::getName, qo.getName());
        wrapper.eq(ObjectUtil.isNotNull(qo.getStatus()), Redemption::getStatus, qo.getStatus());
        wrapper.eq(ObjectUtil.isNotNull(qo.getUserId()), Redemption::getUserId, qo.getUserId());
        wrapper.eq(ObjectUtil.isNotNull(qo.getUsedUserId()), Redemption::getUsedUserId, qo.getUsedUserId());
        wrapper.orderByDesc(Redemption::getId);

        Page&lt;Redemption&gt; resultPage = redemptionService.page(Page.of(page.getPageNum(), page.getPageSize()), wrapper);

        List&lt;RedemptionVo&gt; voList = resultPage.getRecords().stream().map(redemption -&gt; {
            RedemptionVo vo = new RedemptionVo();
            BeanUtils.copyProperties(redemption, vo);
            return vo;
        }).collect(Collectors.toList());

        PageResult&lt;RedemptionVo&gt; pageResult = PageResult.of(voList, resultPage.getTotal(), resultPage.getCurrent(), resultPage.getSize());
        return Result.ok(pageResult);
    }

    @Operation(summary = "根据ID获取兑换码")
    @GetMapping("/{id}")
    public Result&lt;RedemptionVo&gt; getRedemptionById(@PathVariable Long id) {
        RedemptionVo redemption = redemptionService.getRedemptionById(id);
        return Result.ok(redemption);
    }

    @Operation(summary = "创建兑换码")
    @PostMapping("/create")
    public Result&lt;List&lt;String&gt;&gt; createRedemptions(@RequestBody RedemptionDto dto) {
        List&lt;String&gt; keys = redemptionService.createRedemptions(dto);
        return Result.ok(keys);
    }

    @Operation(summary = "更新兑换码")
    @PutMapping("/update")
    public Result&lt;Boolean&gt; updateRedemption(@RequestBody RedemptionDto dto) {
        boolean success = redemptionService.updateRedemption(dto);
        return Result.ok(success);
    }

    @Operation(summary = "删除兑换码")
    @DeleteMapping("/{id}")
    public Result&lt;Boolean&gt; deleteRedemption(@PathVariable Long id) {
        boolean success = redemptionService.deleteRedemption(id);
        return Result.ok(success);
    }

    @Operation(summary = "使用兑换码")
    @PostMapping("/redeem")
    public Result&lt;Boolean&gt; redeemRedemption(@RequestBody Map&lt;String, String&gt; params) {
        String key = params.get("key");
        Long userId = SecurityUtils.getCurrentUserId();
        boolean success = redemptionService.redeemRedemption(key, userId);
        return Result.ok(success);
    }

    @Operation(summary = "删除无效的兑换码（管理员）")
    @DeleteMapping("/invalid")
    public Result&lt;Integer&gt; deleteInvalidRedemptions() {
        int count = redemptionService.deleteInvalidRedemptions();
        return Result.ok(count);
    }
}

