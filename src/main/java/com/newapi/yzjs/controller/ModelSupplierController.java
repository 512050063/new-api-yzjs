package com.newapi.yzjs.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.yzjs.common.PageEntity;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.ModelSupplier;
import com.newapi.yzjs.entity.dto.ModelSupplierDto;
import com.newapi.yzjs.entity.qo.ModelSupplierQo;
import com.newapi.yzjs.service.IModelSupplierService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/supplier")
@Tag(name = "供应商管理", description = "模型供应商管理接口")
public class ModelSupplierController {

    private final IModelSupplierService modelSupplierService;

    @Operation(summary = "获取供应商列表（分页）")
    @PostMapping("/list")
    public Result<Page<ModelSupplier>> getSupplierList(@RequestBody PageEntity<ModelSupplierQo> page) {
        ModelSupplierQo qo = page.getEntity();

        LambdaQueryWrapper<ModelSupplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ObjectUtil.isNotNull(qo.getId()), ModelSupplier::getId, qo.getId());
        wrapper.like(StrUtil.isNotBlank(qo.getName()), ModelSupplier::getName, qo.getName());
        wrapper.orderByDesc(ModelSupplier::getId);

        Page<ModelSupplier> resultPage = modelSupplierService.page(Page.of(page.getPageNum(), page.getPageSize()), wrapper);
        return Result.ok(resultPage);
    }

    @Operation(summary = "根据ID获取供应商")
    @GetMapping("/{id}")
    public Result<ModelSupplier> getSupplierById(@PathVariable Long id) {
        ModelSupplier supplier = modelSupplierService.getById(id);
        return Result.ok(supplier);
    }

    @Operation(summary = "创建供应商")
    @PostMapping("/create")
    public Result<Boolean> createSupplier(@RequestBody ModelSupplierDto dto) {
        boolean success = modelSupplierService.createSupplier(dto);
        return Result.ok(success);
    }

    @Operation(summary = "更新供应商")
    @PutMapping("/update")
    public Result<Boolean> updateSupplier(@RequestBody ModelSupplierDto dto) {
        boolean success = modelSupplierService.updateSupplier(dto);
        return Result.ok(success);
    }

    @Operation(summary = "删除供应商")
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteSupplier(@PathVariable Long id) {
        boolean success = modelSupplierService.deleteSupplier(id);
        return Result.ok(success);
    }
}
