package com.newapi.controller;

import com.newapi.common.Result;
import com.newapi.entity.Option;
import com.newapi.entity.dto.OptionDto;
import com.newapi.entity.vo.OptionVo;
import com.newapi.service.IOptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/option")
@Tag(name = "系统配置", description = "系统配置接口")
public class OptionController {

    private final IOptionService optionService;

    @Operation(summary = "根据键获取配置")
    @GetMapping("/{key}")
    public Result<OptionVo> getOptionByKey(@PathVariable String key) {
        OptionVo option = optionService.getOptionByKey(key);
        return Result.ok(option);
    }

    @Operation(summary = "更新配置")
    @PutMapping("/update")
    public Result<Boolean> updateOption(@RequestBody OptionDto option) {
        boolean success = optionService.updateOption(option);
        return Result.ok(success);
    }

    @Operation(summary = "批量更新配置")
    @PutMapping("/batch/update")
    public Result<Boolean> updateOptions(@RequestBody Map<String, String> options) {
        boolean success = optionService.updateOptions(options);
        return Result.ok(success);
    }

    @Operation(summary = "删除配置")
    @DeleteMapping("/{key}")
    public Result<Boolean> deleteOption(@PathVariable String key) {
        boolean success = optionService.deleteOption(key);
        return Result.ok(success);
    }

    @Operation(summary = "获取所有配置（管理员）")
    @GetMapping("/list")
    public Result<List<OptionVo>> getAllOptions() {
        List<OptionVo> options = optionService.getAllOptions();
        return Result.ok(options);
    }

    @Operation(summary = "获取系统配置（公开）")
    @GetMapping("/public")
    public Result<Map<String, String>> getSystemOptions() {
        Map<String, String> options = optionService.getOptionMap();
        return Result.ok(options);
    }
}