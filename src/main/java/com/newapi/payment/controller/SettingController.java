package com.newapi.payment.controller;

import com.newapi.payment.entity.Setting;
import com.newapi.payment.service.SettingService;
import com.newapi.yzjs.common.Result;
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
@RequestMapping("/api/setting")
@Tag(name = "系统设置管理", description = "系统设置查询和更新接口")
public class SettingController {

    private final SettingService settingService;

    @Operation(summary = "根据key获取设置")
    @GetMapping("/{key}")
    public Result<Setting> getSettingByKey(@PathVariable String key) {
        Setting setting = settingService.get(key);
        return Result.ok(setting);
    }

    @Operation(summary = "批量更新设置")
    @PutMapping("/batch")
    public Result<Boolean> batchUpdateSettings(@RequestBody List<Map<String, String>> settings) {
        try {
            for (Map<String, String> item : settings) {
                String key = item.get("key");
                String value = item.get("settingValue");
                if (key != null) {
                    Setting setting = settingService.get(key);
                    if (setting == null) {
                        setting = new Setting();
                        setting.setKey(key);
                    }
                    setting.setSettingValue(value);
                    settingService.saveOrUpdate(setting);
                }
            }
            return Result.ok(true);
        } catch (Exception e) {
            log.error("批量更新设置失败", e);
            return Result.error("更新失败: " + e.getMessage());
        }
    }
}
