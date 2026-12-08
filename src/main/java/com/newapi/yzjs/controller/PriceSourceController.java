package com.newapi.yzjs.controller;

import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.dto.PriceSourceDto;
import com.newapi.yzjs.entity.vo.PriceSourceVo;
import com.newapi.yzjs.service.IPriceSourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
@Tag(name = "价格来源管理", description = "上游价格同步的价格来源管理接口")
public class PriceSourceController {

    private final IPriceSourceService priceSourceService;

    @Operation(summary = "查询全部价格来源")
    @GetMapping("/price-source/list")
    public Result<List<PriceSourceVo>> list() {
        return Result.ok(priceSourceService.listAll());
    }

    @Operation(summary = "创建价格来源")
    @PostMapping("/price-source")
    public Result<PriceSourceVo> create(@RequestBody PriceSourceDto dto) {
        return Result.ok(priceSourceService.create(dto));
    }

    @Operation(summary = "更新价格来源")
    @PutMapping("/price-source/{id}")
    public Result<PriceSourceVo> update(@PathVariable Long id, @RequestBody PriceSourceDto dto) {
        dto.setId(id);
        return Result.ok(priceSourceService.update(dto));
    }

    @Operation(summary = "删除价格来源")
    @DeleteMapping("/price-source/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        priceSourceService.delete(id);
        return Result.ok();
    }
}
