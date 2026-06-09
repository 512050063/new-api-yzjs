
package com.newapi.yzjs.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.qo.TaskLogQo;
import com.newapi.yzjs.entity.vo.TaskLogVo;

import com.newapi.yzjs.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/task")
@Tag(name = "任务日志管理", description = "任务日志管理接口")
public class TaskLogController {

    @Operation(summary = "获取当前用户的任务日志")
    @GetMapping("/self")
    public Result<Page<TaskLogVo>> getSelfTaskLogs(
            @RequestParam(required = false, defaultValue = "1") Integer p,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String taskId,
            @RequestParam(required = false) Integer channelId,
            @RequestParam(required = false) Long startTimestamp,
            @RequestParam(required = false) Long endTimestamp
    ) {
        Long userId = SecurityUtils.getCurrentUserId();

        Page<TaskLogVo> page = new Page<>(p, pageSize);
        page.setRecords(new ArrayList<>());
        page.setTotal(0L);

        return Result.ok(page);
    }

    @Operation(summary = "获取所有任务日志（管理员）")
    @GetMapping("")
    public Result<Page<TaskLogVo>> getAllTaskLogs(
            @RequestParam(required = false, defaultValue = "1") Integer p,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String taskId,
            @RequestParam(required = false) Integer channelId,
            @RequestParam(required = false) Long startTimestamp,
            @RequestParam(required = false) Long endTimestamp
    ) {
        Page<TaskLogVo> page = new Page<>(p, pageSize);
        page.setRecords(new ArrayList<>());
        page.setTotal(0L);

        return Result.ok(page);
    }
}

