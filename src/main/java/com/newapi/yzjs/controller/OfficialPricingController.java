
package com.newapi.yzjs.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.yzjs.common.PageEntity;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.dto.TieredPricingDto;
import com.newapi.yzjs.entity.qo.TieredPricingQo;
import com.newapi.yzjs.entity.vo.TieredPricingHistoryVo;
import com.newapi.yzjs.entity.vo.TieredPricingVo;
import com.newapi.yzjs.service.ITieredPricingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@Tag(name = "官方模型定价管理", description = "官方参考定价管理接口(pricing_scope=-1)")
public class OfficialPricingController {

    private final ITieredPricingService tieredPricingService;

    @Operation(summary = "创建官方参考定价")
    @PostMapping("/official-pricing")
    public Result<TieredPricingVo> createPricing(@RequestBody TieredPricingDto dto) {
        dto.setPricingScope(-1);
        TieredPricingVo vo = tieredPricingService.createPricing(dto);
        return Result.ok(vo);
    }

    @Operation(summary = "更新官方参考定价")
    @PutMapping("/official-pricing/{id}")
    public Result<TieredPricingVo> updatePricing(@PathVariable Long id, @RequestBody TieredPricingDto dto) {
        dto.setId(id);
        dto.setPricingScope(-1);
        TieredPricingVo vo = tieredPricingService.updatePricing(dto);
        return Result.ok(vo);
    }

    @Operation(summary = "获取官方参考定价详情")
    @GetMapping("/official-pricing/{id}")
    public Result<TieredPricingVo> getPricingById(@PathVariable Long id) {
        TieredPricingVo vo = tieredPricingService.getPricingById(id, -1);
        return Result.ok(vo);
    }

    @Operation(summary = "删除官方参考定价")
    @DeleteMapping("/official-pricing/{id}")
    public Result<Boolean> deletePricing(@PathVariable Long id) {
        boolean success = tieredPricingService.deletePricing(id, -1);
        return Result.ok(success);
    }

    @Operation(summary = "获取官方参考定价列表（分页）")
    @PostMapping("/official-pricing/list")
    public Result<Page<TieredPricingVo>> getPricingList(@RequestBody PageEntity<TieredPricingQo> pageEntity) {
        TieredPricingQo qo = pageEntity.getEntity();
        if (qo == null) qo = new TieredPricingQo();
        qo.setPricingScope(-1);
        Page<TieredPricingVo> page = tieredPricingService.getPricingPage(qo, pageEntity.getPageNum(), pageEntity.getPageSize());
        return Result.ok(page);
    }

    @Operation(summary = "切换官方参考定价状态")
    @PutMapping("/official-pricing/{id}/status")
    public Result<Boolean> toggleStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = tieredPricingService.toggleStatus(id, status, -1);
        return Result.ok(success);
    }

    @Operation(summary = "获取官方参考定价历史版本")
    @GetMapping("/official-pricing/{id}/history")
    public Result<List<TieredPricingHistoryVo>> getPricingHistory(@PathVariable Long id) {
        List<TieredPricingHistoryVo> historyList = tieredPricingService.getPricingHistory(id, -1);
        return Result.ok(historyList);
    }

}
