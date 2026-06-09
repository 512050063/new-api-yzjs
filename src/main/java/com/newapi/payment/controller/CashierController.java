package com.newapi.payment.controller;

import com.newapi.yzjs.common.Result;
import com.newapi.payment.entity.enums.PaymentClientEnum;
import com.newapi.payment.entity.enums.PaymentMethodEnum;
import com.newapi.payment.exception.ServiceException;
import com.newapi.payment.kit.CashierSupport;
import com.newapi.payment.kit.dto.PayParam;
import com.newapi.payment.kit.params.dto.CashierParam;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 买家端,收银台接口
 *
 * @author Chopper
 * @since 2020-12-18 16:59
 */
@Slf4j
@RestController
@Tag(name = "收银台接口", description = "收银台接口")
@RequestMapping("/buyer/payment/cashier")
public class CashierController {

    @Autowired
    private CashierSupport cashierSupport;



    @PostMapping(value = "/tradeDetail")
    @Operation(summary = "获取支付详情")
    public Result paymentParams(@RequestBody  @Validated PayParam payParam) {
        CashierParam cashierParam = cashierSupport.cashierParam(payParam);
        return Result.ok(cashierParam);
    }



    @PostMapping(value = "/pay/{paymentMethod}/{paymentClient}")
    @Operation(summary = "支付")
    public Result payment(
            HttpServletRequest request,
            HttpServletResponse response,
            @PathVariable String paymentMethod,
            @PathVariable String paymentClient,
            @RequestBody @Validated PayParam payParam) {
        PaymentMethodEnum paymentMethodEnum = PaymentMethodEnum.valueOf(paymentMethod);
        PaymentClientEnum paymentClientEnum = PaymentClientEnum.valueOf(paymentClient);

        try {
            return cashierSupport.payment(paymentMethodEnum, paymentClientEnum, request, response, payParam);
        } catch (ServiceException se) {
            log.info("支付异常", se);
            throw se;
        } catch (Exception e) {
            log.error("收银台支付错误", e);
        }
        return null;
    }

    @Operation(summary = "支付回调")
    @RequestMapping(value = "/callback/{paymentMethod}", method = {RequestMethod.GET, RequestMethod.POST})
    public Result<Object> callback(HttpServletRequest request, @PathVariable String paymentMethod) {

        PaymentMethodEnum paymentMethodEnum = PaymentMethodEnum.valueOf(paymentMethod);

        cashierSupport.callback(paymentMethodEnum, request);

        return Result.ok();
    }

    @Operation(summary = "支付异步通知")
    @RequestMapping(value = "/notify/{paymentMethod}", method = {RequestMethod.GET, RequestMethod.POST})
    public void notify(HttpServletRequest request, @PathVariable String paymentMethod) {

        PaymentMethodEnum paymentMethodEnum = PaymentMethodEnum.valueOf(paymentMethod);

        cashierSupport.notify(paymentMethodEnum, request);

    }

    @Operation(summary = "查询支付结果")
    @GetMapping(value = "/result")
    public Result<Boolean> paymentResult(PayParam payParam) {
        return Result.ok(cashierSupport.paymentResult(payParam));
    }
}
