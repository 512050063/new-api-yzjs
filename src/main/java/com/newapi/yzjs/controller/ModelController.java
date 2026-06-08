package com.newapi.yzjs.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.yzjs.common.PageEntity;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.Model;
import com.newapi.yzjs.entity.dto.ModelDto;
import com.newapi.yzjs.entity.qo.ModelQo;
import com.newapi.yzjs.entity.vo.ModelVo;
import com.newapi.yzjs.service.IModelService;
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
@RequestMapping("/api/model")
@Tag(name = "模型管理", description = "模型管理接口")
public class ModelController {

    private final IModelService modelService;

    @Operation(summary = "创建模型")
    @PostMapping("/create")
    public Result<Boolean> createModel(@RequestBody ModelDto modelDto) {
        boolean success = modelService.createModel(modelDto);
        return Result.ok(success);
    }

    @Operation(summary = "更新模型")
    @PutMapping("/update")
    public Result<Boolean> updateModel(@RequestBody ModelDto modelDto) {
        boolean success = modelService.updateModel(modelDto);
        return Result.ok(success);
    }

    @Operation(summary = "根据ID获取模型")
    @GetMapping("/{id}")
    public Result<ModelVo> getModelById(@PathVariable Long id) {
        ModelVo modelVo = modelService.getModelById(id);
        return Result.ok(modelVo);
    }

    @Operation(summary = "分页查询模型列表")
    @PostMapping("/list")
    public Result<Page<ModelVo>> getModelList(@RequestBody PageEntity<ModelQo> page) {
        ModelQo modelQo = page.getEntity();

        LambdaQueryWrapper<Model> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ObjectUtil.isNotNull(modelQo.getId()), Model::getId, modelQo.getId());
        wrapper.like(StrUtil.isNotBlank(modelQo.getModelName()), Model::getModelName, modelQo.getModelName());
        wrapper.like(StrUtil.isNotBlank(modelQo.getTags()), Model::getTags, modelQo.getTags());
        wrapper.eq(ObjectUtil.isNotNull(modelQo.getVendorId()), Model::getVendorId, modelQo.getVendorId());
        wrapper.eq(ObjectUtil.isNotNull(modelQo.getStatus()), Model::getStatus, modelQo.getStatus());
        wrapper.eq(ObjectUtil.isNotNull(modelQo.getSyncOfficial()), Model::getSyncOfficial, modelQo.getSyncOfficial());
        wrapper.orderByDesc(Model::getId);

        Page<Model> resultPage = modelService.page(Page.of(page.getPageNum(), page.getPageSize()), wrapper);

        Page<ModelVo> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        voPage.setRecords(resultPage.getRecords().stream().map(model -> {
            ModelVo vo = new ModelVo();
            BeanUtils.copyProperties(model, vo);
            return vo;
        }).collect(Collectors.toList()));

        return Result.ok(voPage);
    }

    @Operation(summary = "删除模型")
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteModel(@PathVariable Long id) {
        boolean success = modelService.deleteModel(id);
        return Result.ok(success);
    }
}
