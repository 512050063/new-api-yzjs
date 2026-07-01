package com.newapi.payment.controller;


import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.payment.entity.Recharge;
import com.newapi.payment.service.RechargeService;
import com.newapi.yzjs.common.PageEntity;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.constant.ResponseCode;
import com.newapi.yzjs.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;



/**
 * 买家端,预存款充值记录接口
 *
 * @author paulG
 * @since 2020/11/16 10:07 下午
 */
@RestController
@Tag(name = "充值记录", description = "充值记录")
@RequestMapping("/buyer/recharge")
@Validated
public class RechargeController {
    @Autowired
    private RechargeService rechargeService;

    @PostMapping
    @Operation(summary = "创建余额充值订单")
    public Result<Recharge> create(Double price) {
        Recharge recharge = this.rechargeService.recharge(price);
        return Result.ok(recharge);
    }

    @PostMapping("/page")
    @Operation(summary = "分页查询充值订单")
    public Result<IPage<Recharge>> getRechargePage(@RequestBody PageEntity<Recharge> page) {
        if (page == null) {
            page = new PageEntity<>();
        }
        Recharge qo = page.getEntity();
        if (qo == null) {
            qo = new Recharge();
            page.setEntity(qo);
        }
        if (!SecurityUtils.isRoot()) {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            if (currentUserId == null) {
                return Result.error(ResponseCode.UNAUTHORIZED);
            }
            qo.setUserId(String.valueOf(currentUserId));
        }
        
        LambdaQueryWrapper<Recharge> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(qo.getRechargeSn()), Recharge::getRechargeSn, qo.getRechargeSn());
        wrapper.like(StrUtil.isNotBlank(qo.getUserName()), Recharge::getUserName, qo.getUserName());
        wrapper.eq(StrUtil.isNotBlank(qo.getUserId()), Recharge::getUserId, qo.getUserId());
        wrapper.eq(StrUtil.isNotBlank(qo.getPayStatus()), Recharge::getPayStatus, qo.getPayStatus());
        wrapper.eq(StrUtil.isNotBlank(qo.getRechargeWay()), Recharge::getRechargeWay, qo.getRechargeWay());
        wrapper.orderByDesc(Recharge::getCreatedAt);
        
        IPage<Recharge> result = rechargeService.page(new Page<>(page.getPageNum(), page.getPageSize()), wrapper);
        return Result.ok(result);
    }

}
