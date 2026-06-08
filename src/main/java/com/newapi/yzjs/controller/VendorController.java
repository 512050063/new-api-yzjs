package com.newapi.yzjs.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.yzjs.common.PageEntity;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.Vendor;
import com.newapi.yzjs.entity.dto.VendorDto;
import com.newapi.yzjs.entity.qo.VendorQo;
import com.newapi.yzjs.entity.vo.VendorVo;
import com.newapi.yzjs.service.IVendorService;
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
@RequestMapping("/api/vendor")
@Tag(name = "供应商管理", description = "供应商管理接口")
public class VendorController {

    private final IVendorService vendorService;

    @Operation(summary = "创建供应商")
    @PostMapping("/create")
    public Result<Boolean> createVendor(@RequestBody VendorDto vendorDto) {
        boolean success = vendorService.createVendor(vendorDto);
        return Result.ok(success);
    }

    @Operation(summary = "更新供应商")
    @PutMapping("/update")
    public Result<Boolean> updateVendor(@RequestBody VendorDto vendorDto) {
        boolean success = vendorService.updateVendor(vendorDto);
        return Result.ok(success);
    }

    @Operation(summary = "根据ID获取供应商")
    @GetMapping("/{id}")
    public Result<VendorVo> getVendorById(@PathVariable Long id) {
        VendorVo vendorVo = vendorService.getVendorById(id);
        return Result.ok(vendorVo);
    }

    @Operation(summary = "分页查询供应商列表")
    @PostMapping("/list")
    public Result<Page<VendorVo>> getVendorList(@RequestBody PageEntity<VendorQo> page) {
        VendorQo vendorQo = page.getEntity();

        LambdaQueryWrapper<Vendor> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ObjectUtil.isNotNull(vendorQo.getId()), Vendor::getId, vendorQo.getId());
        wrapper.like(StrUtil.isNotBlank(vendorQo.getName()), Vendor::getName, vendorQo.getName());
        wrapper.eq(ObjectUtil.isNotNull(vendorQo.getStatus()), Vendor::getStatus, vendorQo.getStatus());
        wrapper.orderByDesc(Vendor::getId);

        Page<Vendor> resultPage = vendorService.page(Page.of(page.getPageNum(), page.getPageSize()), wrapper);

        Page<VendorVo> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        voPage.setRecords(resultPage.getRecords().stream().map(vendor -> {
            VendorVo vo = new VendorVo();
            BeanUtils.copyProperties(vendor, vo);
            return vo;
        }).collect(Collectors.toList()));

        return Result.ok(voPage);
    }

    @Operation(summary = "删除供应商")
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteVendor(@PathVariable Long id) {
        boolean success = vendorService.deleteVendor(id);
        return Result.ok(success);
    }
}
