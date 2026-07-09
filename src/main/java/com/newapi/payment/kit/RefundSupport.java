package com.newapi.payment.kit;


import com.newapi.payment.entity.AfterSale;
import com.newapi.payment.entity.Recharge;
import com.newapi.payment.entity.RefundLog;
import com.newapi.payment.entity.enums.PaymentMethodEnum;
import com.newapi.yzjs.util.SnowFlake;
import com.newapi.yzjs.util.SpringContextUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;



/**
 * 退款支持
 *
 * @author Chopper
 * @since 2020-12-19 09:25
 */
@Component
@Slf4j
public class RefundSupport {
    /**
     * 退款通知
     *
     * @param paymentMethodEnum 支付渠道
     */
    public void notify(PaymentMethodEnum paymentMethodEnum,
                       HttpServletRequest request) {

        //获取支付插件
        Payment payment = (Payment) SpringContextUtil.getBean(paymentMethodEnum.getPlugin());
        payment.refundNotify(request);
    }


    /**
     * 售后退款
     *
     * @param recharge
     */
    public void refund(Recharge recharge) {
        RefundLog refundLog = RefundLog.builder()
                .isRefund(false)
                .totalAmount(recharge.getRechargeMoney())
                .payPrice(recharge.getRechargeMoney())
                .paymentName(recharge.getRechargeWay())
                .afterSaleNo(recharge.getRechargeSn())
                .paymentReceivableNo(recharge.getReceivableNo())
                .outOrderNo("AF" + SnowFlake.getIdStr())
                .orderSn(recharge.getRechargeSn())
                .refundReason(recharge.getReason())
                .build();
        PaymentMethodEnum paymentMethodEnum = PaymentMethodEnum.paymentNameOf(recharge.getRechargeWay());
        Payment payment = (Payment) SpringContextUtil.getBean(paymentMethodEnum.getPlugin());
        payment.refund(refundLog);
    }

}
