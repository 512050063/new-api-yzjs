
package com.newapi.yzjs.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.yzjs.common.PageEntity;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.qo.MJLogQo;
import com.newapi.yzjs.entity.vo.MJLogVo;

import com.newapi.yzjs.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mj")
@Tag(name = "Midjourney日志管理", description = "Midjourney日志管理接口")
public class MJLogController {

    @Operation(summary = "获取当前用户的Midjourney日志")
    @GetMapping("/self")
    public Result<Page<MJLogVo>> getSelfMJLogs(
            @RequestParam(required = false, defaultValue = "1") Integer p,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String mjId,
            @RequestParam(required = false) Integer channelId,
            @RequestParam(required = false) Long startTimestamp,
            @RequestParam(required = false) Long endTimestamp
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        Page<MJLogVo> page = new Page<>(p, pageSize);
        page.setRecords(new ArrayList<>());
        page.setTotal(0);
        
        return Result.ok(page);
    }

    @Operation(summary = "获取所有Midjourney日志（管理员）")
    @GetMapping("")
    public Result<Page<MJLogVo>> getAllMJLogs(
            @RequestParam(required = false, defaultValue = "1") Integer p,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String mjId,
            @RequestParam(required = false) Integer channelId,
            @RequestParam(required = false) Long startTimestamp,
            @RequestParam(required = false) Long endTimestamp
    ) {
        Page<MJLogVo> page = new Page<>(p, pageSize);
        page.setRecords(new ArrayList<>());
        page.setTotal(0);
        
        return Result.ok(page);
    }

}
