package com.newapi.yzjs.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.yzjs.common.PageEntity;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.qo.SuppliersPricingQo;
import com.newapi.yzjs.entity.vo.SuppliersPricingVo;
import com.newapi.yzjs.service.ISuppliersPricingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/suppliers-pricing")
@RequiredArgsConstructor
@Tag(name = "供应商定价管理", description = "供应商模型定价相关接口")
public class SuppliersPricingController {

    private final ISuppliersPricingService suppliersPricingService;

    @Operation(summary = "获取供应商定价列表（分页）")
    @PostMapping("/list")
    public Result<Page<SuppliersPricingVo>> getSuppliersPricingList(
            @RequestBody PageEntity<SuppliersPricingQo> pageEntity) {
        SuppliersPricingQo qo = pageEntity.getEntity();
        Page<SuppliersPricingVo> page = suppliersPricingService.getSuppliersPricingPage(
                qo,
                pageEntity.getPageNum(),
                pageEntity.getPageSize()
        );
        return Result.ok(page);
    }

    @Operation(summary = "创建供应商定价")
    @PostMapping
    public Result<SuppliersPricingVo> createSuppliersPricing(@RequestBody SuppliersPricingVo vo) {
        SuppliersPricingVo created = suppliersPricingService.createSuppliersPricing(vo);
        return Result.ok(created);
    }

    @Operation(summary = "更新供应商定价")
    @PutMapping("/{id}")
    public Result<SuppliersPricingVo> updateSuppliersPricing(
            @PathVariable Long id,
            @RequestBody SuppliersPricingVo vo) {
        SuppliersPricingVo updated = suppliersPricingService.updateSuppliersPricing(id, vo);
        return Result.ok(updated);
    }

    @Operation(summary = "删除供应商定价")
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteSuppliersPricing(@PathVariable Long id) {
        boolean success = suppliersPricingService.deleteSuppliersPricing(id);
        return Result.ok(success);
    }
}
