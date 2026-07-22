package com.newapi.yzjs.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.constant.ResponseCode;
import com.newapi.yzjs.entity.Log;
import com.newapi.yzjs.entity.vo.TaskLogVo;
import com.newapi.yzjs.security.SecurityUtils;
import com.newapi.yzjs.service.ILogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Date;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/task")
@Tag(name = "任务日志管理", description = "任务日志管理接口")
public class TaskLogController {

    private final ILogService logService;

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
        if (userId == null) {
            return Result.error(ResponseCode.UNAUTHORIZED);
        }

        Page<Log> logPage = queryTaskLogs(p, pageSize, userId, taskId, channelId, startTimestamp, endTimestamp);
        return Result.ok(toTaskLogVoPage(logPage));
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
        if (!SecurityUtils.isAdmin()) {
            return Result.error(ResponseCode.FORBIDDEN);
        }

        Page<Log> logPage = queryTaskLogs(p, pageSize, null, taskId, channelId, startTimestamp, endTimestamp);
        return Result.ok(toTaskLogVoPage(logPage));
    }

    private Page<Log> queryTaskLogs(
            Integer p,
            Integer pageSize,
            Long userId,
            String taskId,
            Integer channelId,
            Long startTimestamp,
            Long endTimestamp
    ) {
        LambdaQueryWrapper<Log> wrapper = buildTaskLogQueryWrapper(userId, taskId, channelId, startTimestamp, endTimestamp);
        Page<Log> logPage = Page.of(p, pageSize);
        return logService.page(logPage, wrapper);
    }

    private LambdaQueryWrapper<Log> buildTaskLogQueryWrapper(
            Long userId,
            String taskId,
            Integer channelId,
            Long startTimestamp,
            Long endTimestamp
    ) {
        LambdaQueryWrapper<Log> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(Log::getTaskId);
        wrapper.ne(Log::getTaskId, "");
        if (ObjectUtil.isNotNull(userId)) {
            wrapper.eq(Log::getUserId, userId.intValue());
        }
        wrapper.like(StrUtil.isNotBlank(taskId), Log::getTaskId, taskId);
        wrapper.eq(ObjectUtil.isNotNull(channelId), Log::getChannelId, channelId);
        if (ObjectUtil.isNotNull(startTimestamp)) {
            wrapper.ge(Log::getCreatedAt, startTimestamp);
        }
        if (ObjectUtil.isNotNull(endTimestamp)) {
            wrapper.le(Log::getCreatedAt, endTimestamp);
        }
        wrapper.orderByDesc(Log::getCreatedAt, Log::getId);
        return wrapper;
    }

    private Page<TaskLogVo> toTaskLogVoPage(Page<Log> logPage) {
        Page<TaskLogVo> page = new Page<>(logPage.getCurrent(), logPage.getSize(), logPage.getTotal());
        page.setRecords(logPage.getRecords().stream().map(this::mapToTaskLogVo).toList());
        return page;
    }

    private TaskLogVo mapToTaskLogVo(Log log) {
        return new TaskLogVo()
                .setId(log.getId())
                .setTaskId(log.getTaskId())
                .setUserId(log.getUserId() == null ? null : log.getUserId().longValue())
                .setUsername(log.getUsername())
                .setChannelId(log.getChannelId() == null ? null : log.getChannelId().intValue())
                .setType(log.getModelName())
                .setStatus(resolveTaskStatus(log))
                .setQuota(toIntegerQuota(log.getQuota()))
                .setFailReason(resolveFailReason(log))
                .setProgress(resolveTaskProgress(log))
                .setStartTimestamp(log.getCreatedAt())
                .setEndTimestamp(resolveTaskEndTimestamp(log))
                .setCreatedAt(log.getCreatedAt());
    }

    private String resolveTaskStatus(Log log) {
        String taskStatus = log.getTask_status();
        if ("0".equals(taskStatus)) {
            return "IN_PROGRESS";
        }
        if ("1".equals(taskStatus)) {
            return isFailureContent(log.getContent()) ? "FAILURE" : "SUCCESS";
        }
        return "SUBMITTED";
    }

    private Integer resolveTaskProgress(Log log) {
        String status = resolveTaskStatus(log);
        if ("SUCCESS".equals(status) || "FAILURE".equals(status)) {
            return 100;
        }
        if ("IN_PROGRESS".equals(status)) {
            return 50;
        }
        return 0;
    }

    private Date resolveTaskEndTimestamp(Log log) {
        String status = resolveTaskStatus(log);
        if ("SUCCESS".equals(status) || "FAILURE".equals(status)) {
            return log.getCreatedAt();
        }
        return null;
    }

    private String resolveFailReason(Log log) {
        if (isFailureContent(log.getContent())) {
            return log.getContent();
        }
        return null;
    }

    private boolean isFailureContent(String content) {
        if (StrUtil.isBlank(content)) {
            return false;
        }
        return content.contains("失败") || content.toLowerCase().contains("fail");
    }

    private Integer toIntegerQuota(BigDecimal quota) {
        return quota == null ? null : quota.intValue();
    }
}
