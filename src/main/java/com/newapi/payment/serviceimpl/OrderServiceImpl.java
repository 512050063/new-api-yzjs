package com.newapi.payment.serviceimpl;



import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.payment.entity.Order;
import com.newapi.payment.mapper.OrderMapper;
import com.newapi.payment.service.OrderService;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

import java.util.*;


/**
 * 子订单业务层实现
 *
 * @author Chopper
 * @since 2020/11/17 7:38 下午
 */
@Service
@Slf4j
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private static final String ORDER_SN_COLUMN = "order_sn";


    @Override
    public Order getBySn(String orderSn) {
        return null;
    }

    @Override
    public void payOrder(String orderSn, String paymentMethod, String receivableNo) {

    }

    @Override
    public List<Order> getByTradeSn(String tradeSn) {
        return List.of();
    }

    @Override
    public Double getPaymentTotal(String orderSn) {
        return 0.0;
    }
}