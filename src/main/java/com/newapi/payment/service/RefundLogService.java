package com.newapi.payment.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.payment.entity.RefundLog;

/**
 * 退款日志 业务层
 *
 * @author Chopper
 * @since 2020-12-19 09:25
 */
public interface RefundLogService extends IService<RefundLog> {
    /**
     * 根据售后sn查询退款日志
     * @param sn
     * @return
     */
    RefundLog queryByAfterSaleSn(String sn);
}
