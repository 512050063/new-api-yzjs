package com.newapi.yzjs.controller;

import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.TaskPlugin;
import com.newapi.yzjs.service.ITaskPluginService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
@Tag(name = "任务插件管理", description = "通用任务插件注册与查询")
public class TaskPluginController {

    private final ITaskPluginService pluginService;

    @Operation(summary = "查询全部插件")
    @GetMapping("/task-plugin/list")
    public Result<List<TaskPlugin>> list() {
        return Result.ok(pluginService.listAll());
    }

    @Operation(summary = "查询启用的插件")
    @GetMapping("/task-plugin/enabled")
    public Result<List<TaskPlugin>> listEnabled() {
        return Result.ok(pluginService.listEnabled());
    }

    @Operation(summary = "保存插件")
    @PostMapping("/task-plugin/save")
    public Result<Void> save(@RequestBody TaskPlugin plugin) {
        pluginService.save(plugin);
        return Result.ok();
    }

    @Operation(summary = "删除插件")
    @DeleteMapping("/task-plugin/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        pluginService.delete(id);
        return Result.ok();
    }
}
