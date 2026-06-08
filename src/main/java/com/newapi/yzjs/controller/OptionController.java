package com.newapi.yzjs.controller;

import com.alibaba.fastjson2.JSON;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.dto.OptionDto;
import com.newapi.yzjs.entity.vo.OptionVo;
import com.newapi.yzjs.service.IOptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/option")
@Tag(name = "系统配置", description = "系统配置接口")
public class OptionController {

    private final IOptionService optionService;

    private static final Set<String> SENSITIVE_KEYS = new HashSet<>(Arrays.asList(
        "Password", "Secret", "Token", "Key", "ApiKey"
    ));

    @Operation(summary = "根据键获取配置")
    @GetMapping("/{key}")
    public Result<OptionVo> getOptionByKey(@PathVariable String key) {
        OptionVo option = optionService.getOptionByKey(key);
        return Result.ok(option);
    }

    @Operation(summary = "更新配置")
    @PutMapping("/update")
    public Result<Boolean> updateOption(@RequestBody OptionDto dto) {
        boolean success = optionService.updateOption(dto);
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
    public Result<List<Map<String, Object>>> getAllOptions() {
        List<OptionVo> options = optionService.getAllOptions();
        Map<String, String> optionMap = options.stream()
            .collect(Collectors.toMap(OptionVo::getKey, OptionVo::getValue, (a, b) -> a));
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (OptionVo option : options) {
            if (!isSensitiveKey(option.getKey())) {
                Map<String, Object> map = new HashMap<>();
                map.put("key", option.getKey());
                map.put("value", option.getValue());
                result.add(map);
            }
        }
        
        Map<String, Object> completionRatioMeta = new HashMap<>();
        completionRatioMeta.put("key", "CompletionRatioMeta");
        completionRatioMeta.put("value", optionService.buildCompletionRatioMeta(optionMap));
        result.add(completionRatioMeta);
        
        return Result.ok(result);
    }

    @Operation(summary = "获取系统配置（公开）")
    @GetMapping("/public")
    public Result<Map<String, String>> getSystemOptions() {
        Map<String, String> options = optionService.getOptionMap();
        return Result.ok(options);
    }

    @Operation(summary = "重置模型比例")
    @PostMapping("/rest_model_ratio")
    public Result<Boolean> resetModelRatio() {
        String defaultModelRatio = getDefaultModelRatio();
        optionService.updateOption("ModelRatio", defaultModelRatio);
        return Result.ok(true);
    }

    private boolean isSensitiveKey(String key) {
        String lowerKey = key.toLowerCase();
        return SENSITIVE_KEYS.stream().anyMatch(sensitive -> lowerKey.contains(sensitive.toLowerCase()));
    }

    private String getDefaultModelRatio() {
        Map<String, Double> defaultModelRatio = new HashMap<>();
        defaultModelRatio.put("gpt-4-gizmo-*", 15.0);
        defaultModelRatio.put("gpt-4o-gizmo-*", 2.5);
        defaultModelRatio.put("gpt-4-all", 15.0);
        defaultModelRatio.put("gpt-4", 15.0);
        defaultModelRatio.put("gpt-4-0613", 15.0);
        defaultModelRatio.put("gpt-4-32k", 30.0);
        defaultModelRatio.put("gpt-4-32k-0613", 30.0);
        defaultModelRatio.put("gpt-4-1106-preview", 5.0);
        defaultModelRatio.put("gpt-4-0125-preview", 5.0);
        defaultModelRatio.put("gpt-4-turbo-preview", 5.0);
        defaultModelRatio.put("gpt-4-vision-preview", 5.0);
        defaultModelRatio.put("gpt-4-1106-vision-preview", 5.0);
        defaultModelRatio.put("chatgpt-4o-latest", 2.5);
        defaultModelRatio.put("gpt-4o", 1.25);
        defaultModelRatio.put("gpt-4o-audio-preview", 1.25);
        defaultModelRatio.put("gpt-4o-audio-preview-2024-10-01", 1.25);
        defaultModelRatio.put("gpt-4o-2024-05-13", 2.5);
        defaultModelRatio.put("gpt-4o-2024-08-06", 1.25);
        defaultModelRatio.put("gpt-4o-2024-11-20", 1.25);
        defaultModelRatio.put("gpt-4o-realtime-preview", 2.5);
        defaultModelRatio.put("gpt-4o-mini-realtime-preview", 0.3);
        defaultModelRatio.put("gpt-4.1", 1.0);
        defaultModelRatio.put("gpt-4.1-2025-04-14", 1.0);
        defaultModelRatio.put("gpt-4.1-mini", 0.2);
        defaultModelRatio.put("gpt-4.1-mini-2025-04-14", 0.2);
        defaultModelRatio.put("gpt-4.1-nano", 0.05);
        defaultModelRatio.put("gpt-4.1-nano-2025-04-14", 0.05);
        defaultModelRatio.put("gpt-image-1", 2.5);
        defaultModelRatio.put("o1", 7.5);
        defaultModelRatio.put("o1-2024-12-17", 7.5);
        defaultModelRatio.put("o1-preview", 7.5);
        defaultModelRatio.put("o1-preview-2024-09-12", 7.5);
        defaultModelRatio.put("o1-mini", 0.55);
        defaultModelRatio.put("o1-mini-2024-09-12", 0.55);
        defaultModelRatio.put("o1-pro", 75.0);
        defaultModelRatio.put("o1-pro-2025-03-19", 75.0);
        defaultModelRatio.put("o3-mini", 0.55);
        defaultModelRatio.put("o3-mini-2025-01-31", 0.55);
        defaultModelRatio.put("gpt-4o-mini", 0.075);
        defaultModelRatio.put("gpt-4o-mini-2024-07-18", 0.075);
        defaultModelRatio.put("gpt-4-turbo", 5.0);
        defaultModelRatio.put("gpt-4-turbo-2024-04-09", 5.0);
        defaultModelRatio.put("gpt-3.5-turbo", 0.25);
        defaultModelRatio.put("gpt-3.5-turbo-0613", 0.75);
        defaultModelRatio.put("gpt-3.5-turbo-16k", 1.5);
        defaultModelRatio.put("gpt-3.5-turbo-16k-0613", 1.5);
        defaultModelRatio.put("gpt-3.5-turbo-instruct", 0.75);
        defaultModelRatio.put("gpt-3.5-turbo-1106", 0.5);
        defaultModelRatio.put("gpt-3.5-turbo-0125", 0.25);
        defaultModelRatio.put("babbage-002", 0.2);
        defaultModelRatio.put("davinci-002", 1.0);
        defaultModelRatio.put("text-ada-001", 0.2);
        defaultModelRatio.put("text-babbage-001", 0.25);
        defaultModelRatio.put("text-curie-001", 1.0);
        defaultModelRatio.put("text-davinci-edit-001", 10.0);
        defaultModelRatio.put("code-davinci-edit-001", 10.0);
        defaultModelRatio.put("whisper-1", 15.0);
        defaultModelRatio.put("tts-1", 7.5);
        defaultModelRatio.put("tts-1-1106", 7.5);
        defaultModelRatio.put("tts-1-hd", 15.0);
        defaultModelRatio.put("tts-1-hd-1106", 15.0);
        defaultModelRatio.put("davinci", 10.0);
        defaultModelRatio.put("curie", 10.0);
        defaultModelRatio.put("babbage", 10.0);
        defaultModelRatio.put("ada", 10.0);
        defaultModelRatio.put("text-embedding-3-small", 0.01);
        defaultModelRatio.put("text-embedding-3-large", 0.065);
        defaultModelRatio.put("text-embedding-ada-002", 0.05);
        defaultModelRatio.put("text-search-ada-doc-001", 10.0);
        defaultModelRatio.put("text-moderation-stable", 0.1);
        defaultModelRatio.put("text-moderation-latest", 0.1);
        defaultModelRatio.put("claude-3-haiku-20240307", 0.125);
        defaultModelRatio.put("claude-3-5-haiku-20241022", 0.5);
        defaultModelRatio.put("claude-haiku-4-5-20251001", 0.5);
        defaultModelRatio.put("claude-3-sonnet-20240229", 1.5);
        defaultModelRatio.put("claude-3-5-sonnet-20240620", 1.5);
        defaultModelRatio.put("claude-3-5-sonnet-20241022", 1.5);
        defaultModelRatio.put("claude-3-7-sonnet-20250219", 1.5);
        defaultModelRatio.put("claude-3-7-sonnet-20250219-thinking", 1.5);
        defaultModelRatio.put("claude-sonnet-4-20250514", 1.5);
        defaultModelRatio.put("claude-sonnet-4-5-20250929", 1.5);
        defaultModelRatio.put("claude-opus-4-5-20251101", 2.5);
        defaultModelRatio.put("claude-opus-4-6", 2.5);
        defaultModelRatio.put("claude-opus-4-6-max", 2.5);
        defaultModelRatio.put("claude-opus-4-6-high", 2.5);
        defaultModelRatio.put("claude-opus-4-6-medium", 2.5);
        defaultModelRatio.put("claude-opus-4-6-low", 2.5);
        defaultModelRatio.put("claude-opus-4-7", 2.5);
        defaultModelRatio.put("claude-opus-4-7-max", 2.5);
        defaultModelRatio.put("claude-opus-4-7-xhigh", 2.5);
        defaultModelRatio.put("claude-opus-4-7-high", 2.5);
        defaultModelRatio.put("claude-opus-4-7-medium", 2.5);
        defaultModelRatio.put("claude-opus-4-7-low", 2.5);
        defaultModelRatio.put("claude-3-opus-20240229", 7.5);
        defaultModelRatio.put("claude-opus-4-20250514", 7.5);
        defaultModelRatio.put("claude-opus-4-1-20250805", 7.5);
        defaultModelRatio.put("gemini-1.5-pro-latest", 1.25);
        defaultModelRatio.put("gemini-1.5-flash-latest", 0.075);
        defaultModelRatio.put("gemini-2.0-flash", 0.05);
        defaultModelRatio.put("gemini-2.5-pro-exp-03-25", 0.625);
        defaultModelRatio.put("gemini-2.5-pro-preview-03-25", 0.625);
        defaultModelRatio.put("gemini-2.5-pro", 0.625);
        defaultModelRatio.put("gemini-2.5-flash-preview-04-17", 0.075);
        defaultModelRatio.put("gemini-2.5-flash-preview-04-17-thinking", 0.075);
        defaultModelRatio.put("gemini-2.5-flash-preview-04-17-nothinking", 0.075);
        defaultModelRatio.put("gemini-2.5-flash-preview-05-20", 0.075);
        defaultModelRatio.put("gemini-2.5-flash-preview-05-20-thinking", 0.075);
        defaultModelRatio.put("gemini-2.5-flash-preview-05-20-nothinking", 0.075);
        defaultModelRatio.put("gemini-2.5-flash-thinking-*", 0.075);
        defaultModelRatio.put("gemini-2.5-pro-thinking-*", 0.625);
        defaultModelRatio.put("gemini-2.5-flash-lite-preview-thinking-*", 0.05);
        defaultModelRatio.put("gemini-2.5-flash-lite-preview-06-17", 0.05);
        defaultModelRatio.put("gemini-2.5-flash", 0.15);
        defaultModelRatio.put("gemini-robotics-er-1.5-preview", 0.15);
        defaultModelRatio.put("gemini-embedding-001", 0.075);
        defaultModelRatio.put("text-embedding-004", 0.001);

        return JSON.toJSONString(defaultModelRatio);
    }
}
