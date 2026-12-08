package com.newapi.yzjs.controller;

import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.vo.BalanceUpdateResultVo;
import com.newapi.yzjs.service.IChannelBalanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
@Tag(name = "渠道余额治理", description = "渠道余额查询、批量更新与余额不足自动禁用")
public class ChannelBalanceController {

    private final IChannelBalanceService balanceService;

    @Operation(summary = "查询并更新单个渠道余额")
    @PostMapping("/channel-balance/update/{id}")
    public Result<BalanceUpdateResultVo> updateOne(@PathVariable Long id) {
        return Result.ok(balanceService.updateBalance(id));
    }

    @Operation(summary = "批量更新所有启用渠道余额")
    @PostMapping("/channel-balance/update-all")
    public Result<List<BalanceUpdateResultVo>> updateAll() {
        return Result.ok(balanceService.updateAllEnabled());
    }

    @Operation(summary = "自动禁用余额耗尽渠道")
    @PostMapping("/channel-balance/auto-disable")
    public Result<Integer> autoDisable() {
        return Result.ok(balanceService.autoDisableExhausted());
    }
}
