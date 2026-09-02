
package com.newapi.yzjs.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.yzjs.common.PageEntity;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.dto.TieredPricingDto;
import com.newapi.yzjs.entity.qo.TieredPricingQo;
import com.newapi.yzjs.entity.vo.TieredPricingHistoryVo;
import com.newapi.yzjs.entity.vo.TieredPricingVo;
import com.newapi.yzjs.entity.vo.ModelSquareCompareVo;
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
@Tag(name = "阶梯定价管理", description = "阶梯定价管理接口")
public class TieredPricingController {

    private final ITieredPricingService tieredPricingService;

    @Operation(summary = "创建阶梯定价")
    @PostMapping("/tiered-pricing")
    public Result<TieredPricingVo> createPricing(@RequestBody TieredPricingDto dto) {
        dto.setPricingScope(0);
        TieredPricingVo vo = tieredPricingService.createPricing(dto);
        return Result.ok(vo);
    }

    @Operation(summary = "更新阶梯定价")
    @PutMapping("/tiered-pricing/{id}")
    public Result<TieredPricingVo> updatePricing(@PathVariable Long id, @RequestBody TieredPricingDto dto) {
        dto.setId(id);
        dto.setPricingScope(0);
        TieredPricingVo vo = tieredPricingService.updatePricing(dto);
        return Result.ok(vo);
    }

    @Operation(summary = "获取阶梯定价详情")
    @GetMapping("/tiered-pricing/{id}")
    public Result<TieredPricingVo> getPricingById(@PathVariable Long id) {
        TieredPricingVo vo = tieredPricingService.getPricingById(id, 0);
        return Result.ok(vo);
    }

    @Operation(summary = "删除阶梯定价")
    @DeleteMapping("/tiered-pricing/{id}")
    public Result<Boolean> deletePricing(@PathVariable Long id) {
        boolean success = tieredPricingService.deletePricing(id, 0);
        return Result.ok(success);
    }


    @Operation(summary = "获取模型广场列表（分页）")
    @PostMapping("/tiered-pricing/modelSquare")
    public Result<Page<TieredPricingVo>> modelSquare(@RequestBody PageEntity<TieredPricingQo> pageEntity) {
        TieredPricingQo qo = pageEntity.getEntity();
        if (qo == null) qo = new TieredPricingQo();
        qo.setPricingScope(0);
        Page<TieredPricingVo> page = tieredPricingService.modelSquare(qo, pageEntity.getPageNum(), pageEntity.getPageSize());
        return Result.ok(page);
    }

    @Operation(summary = "获取模型广场对比列表（平台定价+官方参考定价，分页）")
    @PostMapping("/tiered-pricing/modelSquareCompare")
    public Result<Page<ModelSquareCompareVo>> modelSquareCompare(@RequestBody PageEntity<TieredPricingQo> pageEntity) {
        TieredPricingQo qo = pageEntity.getEntity();
        if (qo == null) qo = new TieredPricingQo();
        qo.setPricingScope(0);
        qo.setPricingStatus(1);
        Page<ModelSquareCompareVo> page = tieredPricingService.modelSquareCompare(qo, pageEntity.getPageNum(), pageEntity.getPageSize());
        return Result.ok(page);
    }

    @Operation(summary = "关联官方参考定价（记录引用模式）")
    @PutMapping("/tiered-pricing/{id}/official-ref")
    public Result<Void> bindOfficialPricing(@PathVariable Long id, @RequestParam Long officialPricingId) {
        tieredPricingService.bindOfficialPricing(id, officialPricingId);
        return Result.ok(null);
    }

    @Operation(summary = "解绑官方参考定价")
    @DeleteMapping("/tiered-pricing/{id}/official-ref")
    public Result<Void> unbindOfficialPricing(@PathVariable Long id) {
        tieredPricingService.unbindOfficialPricing(id);
        return Result.ok(null);
    }

    @Operation(summary = "获取阶梯定价列表（分页）")
    @PostMapping("/tiered-pricing/list")
    public Result<Page<TieredPricingVo>> getPricingList(@RequestBody PageEntity<TieredPricingQo> pageEntity) {
        TieredPricingQo qo = pageEntity.getEntity();
        if (qo == null) qo = new TieredPricingQo();
        qo.setPricingScope(0);
        Page<TieredPricingVo> page = tieredPricingService.getPricingPage(qo, pageEntity.getPageNum(), pageEntity.getPageSize());
        return Result.ok(page);
    }

    @Operation(summary = "切换定价状态")
    @PutMapping("/tiered-pricing/{id}/status")
    public Result<Boolean> toggleStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = tieredPricingService.toggleStatus(id, status, 0);
        return Result.ok(success);
    }

    @Operation(summary = "获取定价历史版本")
    @GetMapping("/tiered-pricing/{id}/history")
    public Result<List<TieredPricingHistoryVo>> getPricingHistory(@PathVariable Long id) {
        List<TieredPricingHistoryVo> historyList = tieredPricingService.getPricingHistory(id, 0);
        return Result.ok(historyList);
    }

}
