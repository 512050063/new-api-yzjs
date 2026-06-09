package com.newapi.yzjs.controller;

import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.vo.CheckinVo;

import com.newapi.yzjs.security.SecurityUtils;
import com.newapi.yzjs.service.ICheckinService;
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
@RequestMapping("/api/checkin")
@Tag(name = "签到管理", description = "签到管理接口")
public class CheckinController {

    private final ICheckinService checkinService;

    @Operation(summary = "用户签到")
    @PostMapping("/perform")
    public Result<CheckinVo> performCheckin() {
        Long userId = SecurityUtils.getCurrentUserId();
        CheckinVo checkinVo = checkinService.doCheckin(userId);
        return Result.ok(checkinVo);
    }

    @Operation(summary = "获取当前用户的签到状态")
    @GetMapping("/status")
    public Result<Map<String, Object>> getCheckinStatus(@RequestParam(required = false) String month) {
        Long userId = SecurityUtils.getCurrentUserId();
        Map<String, Object> status = checkinService.getCheckinStatus(userId, month);
        return Result.ok(status);
    }

    @Operation(summary = "获取当前用户的签到记录")
    @GetMapping("/history")
    public Result<List<CheckinVo>> getUserCheckinHistory(
            @RequestParam(required = false) String month,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        Long userId = SecurityUtils.getCurrentUserId();
        List<CheckinVo> checkinList = checkinService.getUserCheckinHistory(userId, month, pageNum, pageSize);
        return Result.ok(checkinList);
    }
}
