
package com.newapi.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newapi.common.Result;
import com.newapi.entity.Log;
import com.newapi.entity.vo.UserQuotaDataVo;
import com.newapi.security.SecurityUtils;
import com.newapi.service.ILogService;
import com.newapi.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/data")
@Tag(name = "数据统计", description = "数据统计接口")
public class DataController {

    private final IUserService userService;
    private final ILogService logService;

    @Operation(summary = "获取当前用户配额数据")
    @GetMapping("/self")
    public Result<UserQuotaDataVo> getUserQuotaData(
            @RequestParam(required = false) Long startTimestamp,
            @RequestParam(required = false) Long endTimestamp
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        var userVo = userService.getCurrentUser();

        LambdaQueryWrapper<Log> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Log::getUserId, userId.intValue());
        if (startTimestamp != null) wrapper.ge(Log::getCreatedAt, startTimestamp);
        if (endTimestamp != null) wrapper.le(Log::getCreatedAt, endTimestamp);
        wrapper.orderByDesc(Log::getCreatedAt);

        List<Log> logs = logService.list(wrapper);

        List<UserQuotaDataVo.QuotaDataItemVo> dataItems = logs.stream().map(log -> {
            return UserQuotaDataVo.QuotaDataItemVo.builder()
                    .timestamp(log.getCreatedAt())
                    .quota(log.getQuota() != null ? log.getQuota() : 0)
                    .modelName(log.getModelName())
                    .build();
        }).collect(Collectors.toList());

        UserQuotaDataVo dataVo = UserQuotaDataVo.builder()
                .userId(userId)
                .username(userVo.getUsername())
                .data(dataItems)
                .build();

        return Result.ok(dataVo);
    }

    @Operation(summary = "获取所有用户配额数据（管理员）")
    @GetMapping("")
    public Result<List<UserQuotaDataVo>> getAllQuotaData(
            @RequestParam(required = false) Long startTimestamp,
            @RequestParam(required = false) Long endTimestamp,
            @RequestParam(required = false) String username
    ) {
        LambdaQueryWrapper<Log> wrapper = new LambdaQueryWrapper<>();
        if (startTimestamp != null) wrapper.ge(Log::getCreatedAt, startTimestamp);
        if (endTimestamp != null) wrapper.le(Log::getCreatedAt, endTimestamp);
        if (StrUtil.isNotBlank(username)) wrapper.like(Log::getUsername, username);
        wrapper.orderByDesc(Log::getCreatedAt);

        List<Log> logs = logService.list(wrapper);

        List<UserQuotaDataVo> dataList = new ArrayList<>();
        Map<String, List<Log>> userLogsMap = logs.stream().collect(Collectors.groupingBy(Log::getUsername));

        for (Map.Entry<String, List<Log>> entry : userLogsMap.entrySet()) {
            String un = entry.getKey();
            List<Log> userLogs = entry.getValue();

            List<UserQuotaDataVo.QuotaDataItemVo> dataItems = userLogs.stream().map(log -> {
                return UserQuotaDataVo.QuotaDataItemVo.builder()
                        .timestamp(log.getCreatedAt())
                        .quota(log.getQuota() != null ? log.getQuota() : 0)
                        .modelName(log.getModelName())
                        .build();
            }).collect(Collectors.toList());

            UserQuotaDataVo dataVo = UserQuotaDataVo.builder()
                    .userId(userLogs.get(0).getUserId().longValue())
                    .username(un)
                    .data(dataItems)
                    .build();

            dataList.add(dataVo);
        }

        return Result.ok(dataList);
    }
}

