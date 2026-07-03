package com.newapi.yzjs.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.yzjs.common.PageEntity;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.ModelGroup;
import com.newapi.yzjs.entity.ModelSupplier;
import com.newapi.yzjs.entity.ModelTag;
import com.newapi.yzjs.entity.dto.ModelGroupDto;
import com.newapi.yzjs.entity.dto.ModelSupplierDto;
import com.newapi.yzjs.entity.dto.ModelTagDto;
import com.newapi.yzjs.entity.qo.ModelGroupQo;
import com.newapi.yzjs.entity.qo.ModelSupplierQo;
import com.newapi.yzjs.entity.qo.ModelTagQo;
import com.newapi.yzjs.entity.vo.ModelGroupVo;
import com.newapi.yzjs.entity.vo.ModelSupplierVo;
import com.newapi.yzjs.entity.vo.ModelTagVo;
import com.newapi.yzjs.service.IModelGroupService;
import com.newapi.yzjs.service.IModelSupplierService;
import com.newapi.yzjs.service.IModelTagService;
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
@RequestMapping("/api/model-params-config")
@Tag(name = "模型参数配置", description = "模型参数配置管理接口")
public class ModelParamsConfigController {

    private final IModelGroupService modelGroupService;
    private final IModelSupplierService modelSupplierService;
    private final IModelTagService modelTagService;

    // ==================== 分组接口 ====================

    @Operation(summary = "创建分组")
    @PostMapping("/group/create")
    public Result<Boolean> createGroup(@RequestBody ModelGroupDto dto) {
        boolean success = modelGroupService.createModelGroup(dto);
        return Result.ok(success);
    }

    @Operation(summary = "更新分组")
    @PutMapping("/group/update")
    public Result<Boolean> updateGroup(@RequestBody ModelGroupDto dto) {
        boolean success = modelGroupService.updateModelGroup(dto);
        return Result.ok(success);
    }

    @Operation(summary = "根据ID获取分组")
    @GetMapping("/group/{id}")
    public Result<ModelGroupVo> getGroupById(@PathVariable Long id) {
        ModelGroupVo vo = modelGroupService.getModelGroupById(id);
        return Result.ok(vo);
    }

    @Operation(summary = "分页查询分组列表")
    @PostMapping("/group/list")
    public Result<Page<ModelGroupVo>> getGroupList(@RequestBody PageEntity<ModelGroupQo> page) {
        ModelGroupQo qo = page.getEntity();

        LambdaQueryWrapper<ModelGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ObjectUtil.isNotNull(qo.getId()), ModelGroup::getId, qo.getId());
        wrapper.like(StrUtil.isNotBlank(qo.getName()), ModelGroup::getName, qo.getName());
        wrapper.orderByDesc(ModelGroup::getId);

        Page<ModelGroup> resultPage = modelGroupService.page(Page.of(page.getPageNum(), page.getPageSize()), wrapper);

        Page<ModelGroupVo> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        voPage.setRecords(resultPage.getRecords().stream().map(entity -> {
            ModelGroupVo vo = new ModelGroupVo();
            BeanUtils.copyProperties(entity, vo);
            return vo;
        }).collect(Collectors.toList()));

        return Result.ok(voPage);
    }

    @Operation(summary = "删除分组")
    @DeleteMapping("/group/{id}")
    public Result<Boolean> deleteGroup(@PathVariable Long id) {
        boolean success = modelGroupService.deleteModelGroup(id);
        return Result.ok(success);
    }

    // ==================== 供应商接口 ====================

    @Operation(summary = "创建供应商")
    @PostMapping("/supplier/create")
    public Result<Boolean> createSupplier(@RequestBody ModelSupplierDto dto) {
        boolean success = modelSupplierService.createModelSupplier(dto);
        return Result.ok(success);
    }

    @Operation(summary = "更新供应商")
    @PutMapping("/supplier/update")
    public Result<Boolean> updateSupplier(@RequestBody ModelSupplierDto dto) {
        boolean success = modelSupplierService.updateModelSupplier(dto);
        return Result.ok(success);
    }

    @Operation(summary = "根据ID获取供应商")
    @GetMapping("/supplier/{id}")
    public Result<ModelSupplierVo> getSupplierById(@PathVariable Long id) {
        ModelSupplierVo vo = modelSupplierService.getModelSupplierById(id);
        return Result.ok(vo);
    }

    @Operation(summary = "分页查询供应商列表")
    @PostMapping("/supplier/list")
    public Result<Page<ModelSupplierVo>> getSupplierList(@RequestBody PageEntity<ModelSupplierQo> page) {
        ModelSupplierQo qo = page.getEntity();

        LambdaQueryWrapper<ModelSupplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ObjectUtil.isNotNull(qo.getId()), ModelSupplier::getId, qo.getId());
        wrapper.like(StrUtil.isNotBlank(qo.getName()), ModelSupplier::getName, qo.getName());
        wrapper.orderByDesc(ModelSupplier::getId);

        Page<ModelSupplier> resultPage = modelSupplierService.page(Page.of(page.getPageNum(), page.getPageSize()), wrapper);

        Page<ModelSupplierVo> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        voPage.setRecords(resultPage.getRecords().stream().map(entity -> {
            ModelSupplierVo vo = new ModelSupplierVo();
            BeanUtils.copyProperties(entity, vo);
            return vo;
        }).collect(Collectors.toList()));

        return Result.ok(voPage);
    }

    @Operation(summary = "删除供应商")
    @DeleteMapping("/supplier/{id}")
    public Result<Boolean> deleteSupplier(@PathVariable Long id) {
        boolean success = modelSupplierService.deleteModelSupplier(id);
        return Result.ok(success);
    }

    // ==================== 标签接口 ====================

    @Operation(summary = "创建标签")
    @PostMapping("/tag/create")
    public Result<Boolean> createTag(@RequestBody ModelTagDto dto) {
        boolean success = modelTagService.createModelTag(dto);
        return Result.ok(success);
    }

    @Operation(summary = "更新标签")
    @PutMapping("/tag/update")
    public Result<Boolean> updateTag(@RequestBody ModelTagDto dto) {
        boolean success = modelTagService.updateModelTag(dto);
        return Result.ok(success);
    }

    @Operation(summary = "根据ID获取标签")
    @GetMapping("/tag/{id}")
    public Result<ModelTagVo> getTagById(@PathVariable Long id) {
        ModelTagVo vo = modelTagService.getModelTagById(id);
        return Result.ok(vo);
    }

    @Operation(summary = "分页查询标签列表")
    @PostMapping("/tag/list")
    public Result<Page<ModelTagVo>> getTagList(@RequestBody PageEntity<ModelTagQo> page) {
        ModelTagQo qo = page.getEntity();

        LambdaQueryWrapper<ModelTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ObjectUtil.isNotNull(qo.getId()), ModelTag::getId, qo.getId());
        wrapper.like(StrUtil.isNotBlank(qo.getName()), ModelTag::getName, qo.getName());
        wrapper.orderByDesc(ModelTag::getId);

        Page<ModelTag> resultPage = modelTagService.page(Page.of(page.getPageNum(), page.getPageSize()), wrapper);

        Page<ModelTagVo> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        voPage.setRecords(resultPage.getRecords().stream().map(entity -> {
            ModelTagVo vo = new ModelTagVo();
            BeanUtils.copyProperties(entity, vo);
            return vo;
        }).collect(Collectors.toList()));

        return Result.ok(voPage);
    }

    @Operation(summary = "删除标签")
    @DeleteMapping("/tag/{id}")
    public Result<Boolean> deleteTag(@PathVariable Long id) {
        boolean success = modelTagService.deleteModelTag(id);
        return Result.ok(success);
    }

    // ==================== 名称查询接口 ====================

    @Operation(summary = "获取所有标签名称")
    @GetMapping("/tag/names")
    public Result<List<String>> getTagNames() {
        return Result.ok(modelTagService.getAllTagNames());
    }

    @Operation(summary = "获取所有供应商名称")
    @GetMapping("/supplier/names")
    public Result<List<String>> getSupplierNames() {
        return Result.ok(modelSupplierService.getAllSupplierNames());
    }

    @Operation(summary = "获取所有分组名称")
    @GetMapping("/group/names")
    public Result<List<String>> getGroupNames() {
        return Result.ok(modelGroupService.getAllGroupNames());
    }
}
