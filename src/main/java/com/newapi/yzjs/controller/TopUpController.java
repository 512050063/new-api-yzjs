package com.newapi.yzjs.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.yzjs.common.PageEntity;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.TopUp;
import com.newapi.yzjs.entity.dto.TopUpDto;
import com.newapi.yzjs.entity.qo.TopUpQo;
import com.newapi.yzjs.entity.vo.TopUpVo;

import com.newapi.yzjs.security.SecurityUtils;
import com.newapi.yzjs.service.ITopUpService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/topup")
@Tag(name = "充值管理", description = "充值管理接口")
public class TopUpController {

    private final ITopUpService topUpService;

    @Operation(summary = "创建充值订单")
    @PostMapping("/create")
    public Result<TopUpVo> createTopUp(@RequestBody TopUpDto topUpDto) {
        Long userId = SecurityUtils.getCurrentUserId();
        TopUpVo topUpVo = topUpService.createTopUp(topUpDto, userId);
        return Result.ok(topUpVo);
    }

    @Operation(summary = "根据ID获取充值订单")
    @GetMapping("/{id}")
    public Result<TopUpVo> getTopUpById(@PathVariable Long id) {
        TopUp topUp = topUpService.getById(id);
        if (topUp == null) {
            return Result.error("充值订单不存在");
        }
        TopUpVo vo = new TopUpVo();
        BeanUtils.copyProperties(topUp, vo);
        return Result.ok(vo);
    }

    @Operation(summary = "分页查询充值订单列表")
    @PostMapping("/list")
    public Result<Page<TopUpVo>> getTopUpList(@RequestBody PageEntity<TopUpQo> page) {
        TopUpQo qo = page.getEntity();

        LambdaQueryWrapper<TopUp> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ObjectUtil.isNotNull(qo.getUserId()), TopUp::getUserId, qo.getUserId());
        wrapper.like(StrUtil.isNotBlank(qo.getTradeNo()), TopUp::getTradeNo, qo.getTradeNo());
        wrapper.eq(StrUtil.isNotBlank(qo.getStatus()), TopUp::getStatus, qo.getStatus());
        wrapper.eq(StrUtil.isNotBlank(qo.getPaymentProvider()), TopUp::getPaymentProvider, qo.getPaymentProvider());
        wrapper.ge(ObjectUtil.isNotNull(qo.getStartTimestamp()), TopUp::getCreateTime, qo.getStartTimestamp());
        wrapper.le(ObjectUtil.isNotNull(qo.getEndTimestamp()), TopUp::getCreateTime, qo.getEndTimestamp());
        wrapper.orderByDesc(TopUp::getId);

        Page<TopUp> resultPage = topUpService.page(Page.of(page.getPageNum(), page.getPageSize()), wrapper);

        Page<TopUpVo> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        voPage.setRecords(resultPage.getRecords().stream().map(topUp -> {
            TopUpVo vo = new TopUpVo();
            BeanUtils.copyProperties(topUp, vo);
            return vo;
        }).collect(Collectors.toList()));

        return Result.ok(voPage);
    }

    @Operation(summary = "删除充值订单")
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteTopUp(@PathVariable Long id) {
        boolean success = topUpService.removeById(id);
        return Result.ok(success);
    }
}