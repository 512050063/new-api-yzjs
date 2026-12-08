package com.newapi.yzjs.controller;

import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.dto.PriceSyncApplyDto;
import com.newapi.yzjs.entity.vo.PriceSyncPreviewVo;
import com.newapi.yzjs.service.IPriceSyncService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
@Tag(name = "上游价格同步", description = "从价格来源拉取并同步模型定价")
public class PriceSyncController {

    private final IPriceSyncService priceSyncService;

    @Operation(summary = "预览价格同步（拉取并比对）")
    @PostMapping("/price-sync/preview")
    public Result<PriceSyncPreviewVo> preview(@RequestBody(required = false) List<Long> sourceIds) {
        return Result.ok(priceSyncService.preview(sourceIds));
    }

    @Operation(summary = "确认应用价格同步")
    @PostMapping("/price-sync/apply")
    public Result<Integer> apply(@RequestBody PriceSyncApplyDto dto) {
        return Result.ok(priceSyncService.apply(dto));
    }

    @Operation(summary = "丢弃预览任务")
    @DeleteMapping("/price-sync/task/{taskId}")
    public Result<Void> discard(@PathVariable Long taskId) {
        priceSyncService.discard(taskId);
        return Result.ok();
    }
}
