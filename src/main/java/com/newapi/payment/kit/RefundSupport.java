package com.newapi.payment.kit;


import com.newapi.payment.entity.AfterSale;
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
     * 店铺流水
     */
//    @Autowired
//    private StoreFlowService storeFlowService;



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

}
