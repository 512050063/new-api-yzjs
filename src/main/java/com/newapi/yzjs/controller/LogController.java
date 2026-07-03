
package com.newapi.yzjs.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.yzjs.common.PageEntity;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.constant.ResponseCode;
import com.newapi.yzjs.entity.Log;
import com.newapi.yzjs.entity.qo.LogQo;
import com.newapi.yzjs.entity.vo.LogVo;

import com.newapi.yzjs.security.SecurityUtils;
import com.newapi.yzjs.service.ILogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/log")
@Tag(name = "日志管理", description = "日志管理接口")
public class LogController {

    private final ILogService logService;

    @Operation(summary = "获取所有日志（管理员）")
    @PostMapping("/list")
    public Result<Page<Log>> getAllLogs(@RequestBody PageEntity<LogQo> page) {
        LogQo logQo = page.getEntity();
        LambdaQueryWrapper<Log> lambdaQueryWrapper = buildLogQueryWrapper(logQo, null);
        Page<Log> pages = logService.page(Page.of(page.getPageNum(), page.getPageSize()), lambdaQueryWrapper);
        return Result.ok(pages);
    }

    @Operation(summary = "获取当前用户的日志")
    @PostMapping("/user/list")
    public Result<Page<Log>> getUserLogs(@RequestBody PageEntity<LogQo> page) {
        LogQo qo = page.getEntity();
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return Result.error(ResponseCode.UNAUTHORIZED);
        }
        
        LambdaQueryWrapper<Log> wrapper = buildLogQueryWrapper(qo, userId);
        
        Page<Log> resultPage = logService.page(Page.of(page.getPageNum(), page.getPageSize()), wrapper);
        
        return Result.ok(resultPage);
    }

    private LambdaQueryWrapper<Log> buildLogQueryWrapper(LogQo logQo, Long userId) {
        if (logQo == null) {
            logQo = new LogQo();
        }

        LambdaQueryWrapper<Log> wrapper = new LambdaQueryWrapper<>();
        if (ObjectUtil.isNotNull(userId)) {
            wrapper.eq(Log::getUserId, userId.intValue());
        }

        Long startTimestamp = resolveStartTimestamp(logQo);
        Long endTimestamp = resolveEndTimestamp(logQo);

        wrapper.eq(ObjectUtil.isNotNull(logQo.getType()), Log::getType, logQo.getType());
        wrapper.eq(StrUtil.isNotBlank(logQo.getTokenName()), Log::getTokenName, logQo.getTokenName());
        wrapper.like(StrUtil.isNotBlank(logQo.getModelName()), Log::getModelName, logQo.getModelName());
        wrapper.eq(StrUtil.isNotBlank(logQo.getUsername()), Log::getUsername, logQo.getUsername());
        wrapper.eq(StrUtil.isNotBlank(logQo.getGroup()), Log::getGroup, logQo.getGroup());
        wrapper.eq(StrUtil.isNotBlank(logQo.getRequestId()), Log::getRequestId, logQo.getRequestId());
        wrapper.eq(ObjectUtil.isNotNull(logQo.getChannelId()), Log::getChannelId, logQo.getChannelId());
        if (ObjectUtil.isNotNull(startTimestamp)) {
            wrapper.ge(Log::getCreatedAt, startTimestamp);
        }
        if (ObjectUtil.isNotNull(endTimestamp)) {
            wrapper.le(Log::getCreatedAt, endTimestamp);
        }
        wrapper.orderByDesc(Log::getId);
        return wrapper;
    }

    private Long resolveStartTimestamp(LogQo logQo) {
        return logQo.getStartTimestamp() != null ? logQo.getStartTimestamp() : logQo.getStartTime();
    }

    private Long resolveEndTimestamp(LogQo logQo) {
        return logQo.getEndTimestamp() != null ? logQo.getEndTimestamp() : logQo.getEndTime();
    }

    @Operation(summary = "根据令牌ID获取日志")
    @GetMapping("/token/{tokenId}")
    public Result<List<LogVo>> getLogsByTokenId(@PathVariable Integer tokenId) {
        List<LogVo> logs = logService.getLogsByTokenId(tokenId);
        return Result.ok(logs);
    }

    @Operation(summary = "获取日志统计（管理员）")
    @PostMapping("/statistics")
    public Result<Map<String, Object>> getLogsStat(@RequestBody LogQo qo) {
        Map<String, Object> stat = logService.getLogsStat(qo);
        return Result.ok(stat);
    }

    @Operation(summary = "获取当前用户的日志统计")
    @PostMapping("/user/statistics")
    public Result<Map<String, Object>> getUserLogsStat(@RequestBody LogQo qo) {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return Result.error(ResponseCode.UNAUTHORIZED);
        }
        Map<String, Object> stat = logService.getUserLogsStat(userId, qo);
        return Result.ok(stat);
    }

    @Operation(summary = "记录日志")
    @PostMapping("/record")
    public Result<Boolean> recordLog(@RequestBody Log logEntity) {
        boolean success = logService.recordLog(logEntity);
        return Result.ok(success);
    }

    @Operation(summary = "删除旧日志（管理员）")
    @DeleteMapping("/old")
    public Result<Integer> deleteOldLogs(@RequestBody Map<String, Object> params) {
        Long targetTimestamp = Long.valueOf(params.get("targetTimestamp").toString());
        int limit = params.get("limit") != null ? (Integer) params.get("limit") : 1000;
        int deleted = logService.deleteOldLogs(targetTimestamp, limit);
        return Result.ok(deleted);
    }

    @Operation(summary = "导出所有日志（管理员）")
    @GetMapping("/export")
    public void exportLogs(
            @RequestParam(required = false, defaultValue = "1") Integer p,
            @RequestParam(required = false, defaultValue = "100") Integer pageSize,
            @RequestParam(required = false) String tokenName,
            @RequestParam(required = false) String modelName,
            @RequestParam(required = false) Long startTimestamp,
            @RequestParam(required = false) Long endTimestamp,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String channel,
            HttpServletResponse response
    ) {
        LogQo qo = new LogQo();
        qo.setTokenName(tokenName);
        qo.setModelName(modelName);
        qo.setStartTimestamp(startTimestamp);
        qo.setEndTimestamp(endTimestamp);
        qo.setUsername(username);
        qo.setChannel(channel);

        String csvContent = logService.exportLogs(qo, p, pageSize);

        response.setContentType(MediaType.TEXT_PLAIN_VALUE + ";charset=UTF-8");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=logs.csv");
        try {
            response.getWriter().write(csvContent);
        } catch (Exception e) {
            log.error("导出日志失败", e);
        }
    }

    @Operation(summary = "导出当前用户日志（普通用户）")
    @GetMapping("/user/export")
    public void exportUserLogs(
            @RequestParam(required = false, defaultValue = "1") Integer p,
            @RequestParam(required = false, defaultValue = "100") Integer pageSize,
            @RequestParam(required = false) String tokenName,
            @RequestParam(required = false) String modelName,
            @RequestParam(required = false) Long startTimestamp,
            @RequestParam(required = false) Long endTimestamp,
            @RequestParam(required = false) String channel,
            HttpServletResponse response
    ) {
        LogQo qo = new LogQo();
        qo.setTokenName(tokenName);
        qo.setModelName(modelName);
        qo.setStartTimestamp(startTimestamp);
        qo.setEndTimestamp(endTimestamp);
        qo.setChannel(channel);

        Long userId = SecurityUtils.getCurrentUserId();
        String csvContent = logService.exportUserLogs(userId, qo, p, pageSize);

        response.setContentType(MediaType.TEXT_PLAIN_VALUE + ";charset=UTF-8");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=user_logs.csv");
        try {
            response.getWriter().write(csvContent);
        } catch (Exception e) {
            log.error("导出用户日志失败", e);
        }
    }
}
