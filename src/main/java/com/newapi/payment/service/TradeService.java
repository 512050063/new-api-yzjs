package com.newapi.payment.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.payment.entity.Trade;

/**
 * 交易业务层
 *
 * @author Chopper
 * @since 2020/11/17 7:37 下午
 */
public interface TradeService extends IService<Trade> {



    /**
     * 获取交易详情
     *
     * @param sn 交易编号
     * @return 交易详情
     */
    Trade getBySn(String sn);

    /**
     * 整笔交易付款
     *
     * @param tradeSn      交易编号
     * @param receivableNo 第三方流水号
     * @param paymentName  支付方式
     */
    void payTrade(String tradeSn, String paymentName, String receivableNo);


}