package com.newapi.payment.controller;


import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.payment.entity.Recharge;
import com.newapi.payment.entity.RefundLog;
import com.newapi.payment.entity.enums.PaymentMethodEnum;
import com.newapi.payment.kit.RefundSupport;
import com.newapi.payment.service.PaymentService;
import com.newapi.payment.service.RechargeService;
import com.newapi.payment.service.RefundLogService;
import com.newapi.yzjs.common.PageEntity;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.User;
import com.newapi.yzjs.security.SecurityUtils;
import com.newapi.yzjs.service.IUserService;
import com.newapi.yzjs.service.impl.UserServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

import static com.newapi.payment.entity.enums.PayStatusEnum.REFUNDING;


/**
 * 买家端,退款回调
 *
 * @author Chopper
 * @since 2020-12-18 16:59
 */
@Tag(name = "退款回调", description = "退款回调")
@RestController
@RequestMapping("/api/payment/cashierRefund")
public class CashierRefundController {

    @Autowired
    private RefundSupport refundSupport;

    @Autowired
    private RechargeService rechargeService;

    @Autowired
    private RefundLogService refundLogService;

    @Autowired
    private IUserService userService;


    @Operation(summary = "退款日志分页查询")
    @RequestMapping(value = "/page", method = {RequestMethod.POST})
    public Result<IPage<RefundLog>> getRefundLogPage(@RequestBody PageEntity<RefundLog> page) {
        if (page == null) {
            page = new PageEntity<>();
        }
        RefundLog qo = page.getEntity();
        if (qo == null) {
            qo = new RefundLog();
            page.setEntity(qo);
        }

        LambdaQueryWrapper<RefundLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StrUtil.isNotBlank(qo.getOrderSn()), RefundLog::getOrderSn, qo.getOrderSn());
        wrapper.eq(StrUtil.isNotBlank(qo.getUserId()), RefundLog::getUserId, qo.getUserId());
        wrapper.orderByDesc(RefundLog::getCreateTime);

        IPage<RefundLog> result = refundLogService.page(new Page<>(page.getPageNum(), page.getPageSize()), wrapper);
        return Result.ok(result);
    }

    @Operation(summary = "退款通知")
    @RequestMapping(value = "/notify/{paymentMethod}", method = {RequestMethod.GET, RequestMethod.POST})
    public void notify(HttpServletRequest request, @PathVariable String paymentMethod) {
        PaymentMethodEnum paymentMethodEnum = PaymentMethodEnum.valueOf(paymentMethod);
        refundSupport.notify(paymentMethodEnum, request);
    }

    @Operation(summary = "退款")
    @RequestMapping(value = "/refund", method = {RequestMethod.GET, RequestMethod.POST})
    public Result refund(Long id,String reason ) {
        Recharge recharge = rechargeService.getById(id);
        if (recharge == null) {
            throw new com.newapi.exception.BusinessException("充值记录不存在");
        }
        Long userId = SecurityUtils.getCurrentUserId();
        User user = userService.getById(userId);
        if (user.getQuota().compareTo(new BigDecimal(recharge.getRechargeMoney()) )<0){
            throw new com.newapi.exception.BusinessException("账户余额不足，无法退款");
        }
        user.setQuota(user.getQuota().subtract(new BigDecimal(recharge.getRechargeMoney())));
        userService.updateById(user);
        recharge.setReason(reason);
        refundSupport.refund(recharge);
        recharge.setPayStatus(REFUNDING.name());
        rechargeService.updateById(recharge);
        return Result.ok();
    }

}
