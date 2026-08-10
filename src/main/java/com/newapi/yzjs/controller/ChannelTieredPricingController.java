
package com.newapi.yzjs.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.yzjs.common.PageEntity;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.dto.TieredPricingDto;
import com.newapi.yzjs.entity.qo.TieredPricingCompareQo;
import com.newapi.yzjs.entity.qo.TieredPricingQo;
import com.newapi.yzjs.entity.vo.TieredPricingCompareDetailVo;
import com.newapi.yzjs.entity.vo.TieredPricingCompareSummaryVo;
import com.newapi.yzjs.entity.vo.TieredPricingHistoryVo;
import com.newapi.yzjs.entity.vo.TieredPricingVo;
import com.newapi.yzjs.security.SecurityUtils;
import com.newapi.yzjs.service.ITieredPricingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@Tag(name = "渠道阶梯定价管理", description = "渠道阶梯定价管理接口")
public class ChannelTieredPricingController {

    private final ITieredPricingService tieredPricingService;

    @Operation(summary = "创建渠道阶梯定价")
    @PostMapping("/channel-tiered-pricing")
    public Result<TieredPricingVo> createPricing(@RequestBody TieredPricingDto dto) {
        Assert.notNull(dto.getChannelId(), "关联渠道ID(channelId)不能为空");
        dto.setPricingScope(1);
        TieredPricingVo vo = tieredPricingService.createPricing(dto);
        return Result.ok(vo);
    }

    @Operation(summary = "更新渠道阶梯定价")
    @PutMapping("/channel-tiered-pricing/{id}")
    public Result<TieredPricingVo> updatePricing(@PathVariable Long id, @RequestBody TieredPricingDto dto) {
        Assert.notNull(dto.getChannelId(), "关联渠道ID(channelId)不能为空");
        dto.setId(id);
        dto.setPricingScope(1);
        TieredPricingVo vo = tieredPricingService.updatePricing(dto);
        return Result.ok(vo);
    }

    @Operation(summary = "获取渠道阶梯定价详情")
    @GetMapping("/channel-tiered-pricing/{id}")
    public Result<TieredPricingVo> getPricingById(@PathVariable Long id) {
        TieredPricingVo vo = tieredPricingService.getPricingById(id, 1);
        return Result.ok(vo);
    }

    @Operation(summary = "删除渠道阶梯定价")
    @DeleteMapping("/channel-tiered-pricing/{id}")
    public Result<Boolean> deletePricing(@PathVariable Long id) {
        boolean success = tieredPricingService.deletePricing(id, 1);
        return Result.ok(success);
    }

    @Operation(summary = "获取渠道阶梯定价列表（分页）")
    @PostMapping("/channel-tiered-pricing/list")
    public Result<Page<TieredPricingVo>> getPricingList(@RequestBody PageEntity<TieredPricingQo> pageEntity) {
        TieredPricingQo qo = pageEntity.getEntity();
        if (qo == null) qo = new TieredPricingQo();
        qo.setPricingScope(1);
        Page<TieredPricingVo> page = tieredPricingService.getPricingPage(qo, pageEntity.getPageNum(), pageEntity.getPageSize());
        return Result.ok(page);
    }

    @Operation(summary = "切换渠道定价状态")
    @PutMapping("/channel-tiered-pricing/{id}/status")
    public Result<Boolean> toggleStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = tieredPricingService.toggleStatus(id, status, 1);
        return Result.ok(success);
    }

    @Operation(summary = "获取渠道定价历史版本")
    @GetMapping("/channel-tiered-pricing/{id}/history")
    public Result<List<TieredPricingHistoryVo>> getPricingHistory(@PathVariable Long id) {
        List<TieredPricingHistoryVo> historyList = tieredPricingService.getPricingHistory(id, 1);
        return Result.ok(historyList);
    }

    @PostMapping("/channel-tiered-pricing/compare/list")
    @Operation(summary = "全局阶梯 vs 渠道阶梯 - 分页对比汇总（含6个胶囊统计）")
    public Result<TieredPricingCompareSummaryVo> compareList(@RequestBody TieredPricingCompareQo qo) {
        if (qo != null) {
            if (qo.getChannelIds() != null && qo.getChannelIds().isEmpty()) qo.setChannelIds(null);
            if (qo.getStatusList() != null && qo.getStatusList().isEmpty()) qo.setStatusList(null);
            if (qo.getModelCategory() != null && qo.getModelCategory().trim().isEmpty()) qo.setModelCategory(null);
            if (qo.getPricingMode() != null && qo.getPricingMode().trim().isEmpty()) qo.setPricingMode(null);
            if (qo.getKeyword() != null && qo.getKeyword().trim().isEmpty()) qo.setKeyword(null);
        }
        return Result.ok(tieredPricingService.compareTieredPricing(qo));
    }

    @GetMapping("/channel-tiered-pricing/compare/detail")
    @Operation(summary = "全局阶梯 vs 渠道阶梯 - 明细三栏Diff（Drawer用）")
    public Result<TieredPricingCompareDetailVo> compareDetail(
            @RequestParam("modelId") String modelId,
            @RequestParam(value = "channelId",required = false) Long channelId) {
        return Result.ok(tieredPricingService.getCompareDetail(modelId, channelId));
    }
}
