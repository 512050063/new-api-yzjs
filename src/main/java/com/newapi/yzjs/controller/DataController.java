
package com.newapi.yzjs.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.QuotaData;

import com.newapi.yzjs.security.SecurityUtils;
import com.newapi.yzjs.service.IQuotaDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/data")
@Tag(name = "数据统计", description = "数据统计接口")
public class DataController {

    private final IQuotaDataService quotaDataService;

    @Operation(summary = "获取所有配额数据（管理员）")
    @GetMapping("")
    public Result<Map<String, Object>> getAllQuotaData(
            @RequestParam(required = false) Date startTimestamp,
            @RequestParam(required = false) Date endTimestamp,
            @RequestParam(required = false) String username
    ) {
        List<QuotaData> quotaDataList = quotaDataService.getAllQuotaData(startTimestamp, endTimestamp, username);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "");
        result.put("data", quotaDataList);
        
        return Result.ok(result);
    }

    @Operation(summary = "获取按用户分组的配额数据（管理员）")
    @GetMapping("/users")
    public Result<Map<String, Object>> getQuotaDataByUser(
            @RequestParam(required = false) Date startTimestamp,
            @RequestParam(required = false) Date endTimestamp
    ) {
        List<QuotaData> quotaDataList = quotaDataService.getQuotaDataByUser(startTimestamp, endTimestamp);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "");
        result.put("data", quotaDataList);
        
        return Result.ok(result);
    }

    @Operation(summary = "获取当前用户配额数据")
    @GetMapping("/self")
    public Result<Map<String, Object>> getUserQuotaData(
            @RequestParam(required = false) Date startTimestamp,
            @RequestParam(required = false) Date endTimestamp
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 检查时间跨度是否超过 1 个月 (30 * 24 * 3600 = 2592000 秒)
        if (startTimestamp != null && endTimestamp != null && DateUtil.betweenDay(startTimestamp,endTimestamp,false)>30) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "时间跨度不能超过 1 个月");
            return Result.ok(errorResult);
        }
        
        List<QuotaData> quotaDataList = quotaDataService.getUserQuotaData(userId, startTimestamp, endTimestamp);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "");
        result.put("data", quotaDataList);
        
        return Result.ok(result);
    }
}

