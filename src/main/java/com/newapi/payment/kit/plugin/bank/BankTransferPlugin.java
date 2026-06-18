package com.newapi.payment.kit.plugin.bank;


import com.newapi.payment.entity.RefundLog;
import com.newapi.payment.entity.enums.ClientTypeEnum;
import com.newapi.payment.entity.enums.PaymentMethodEnum;
import com.newapi.payment.kit.Payment;
import com.newapi.payment.kit.dto.PayParam;
import com.newapi.payment.kit.dto.PaymentSuccessParams;
import com.newapi.payment.kit.params.dto.CashierParam;
import com.newapi.payment.service.PaymentService;
import com.newapi.payment.service.RefundLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 线下收款
 *
 * @author Chopper
 * @version v1.0
 * 2021-02-20 10:14
 */
@Slf4j
@Component
public class BankTransferPlugin implements Payment {
    /**
     * 退款日志
     */
    @Autowired
    private RefundLogService refundLogService;
    /**
     * 支付日志
     */
    @Autowired
    private PaymentService paymentService;

    @Override
    public void refund(RefundLog refundLog) {
        try {
            refundLog.setIsRefund(true);
            refundLogService.save(refundLog);
        } catch (Exception e) {
            log.error("线下收款错误",e);
        }
    }



}
