package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.TopUp;
import com.newapi.yzjs.entity.dto.TopUpDto;
import com.newapi.yzjs.entity.qo.TopUpQo;
import com.newapi.yzjs.entity.vo.TopUpVo;

import java.util.List;
import java.util.Map;

public interface ITopUpService extends IService<TopUp> {

    Map<String, Object> getTopUpInfo();

    List<TopUpVo> getUserTopUps(Long userId, TopUpQo qo, int pageNum, int pageSize);

    long countUserTopUps(Long userId, TopUpQo qo);

    List<TopUpVo> getAllTopUps(TopUpQo qo, int pageNum, int pageSize);

    long countAllTopUps(TopUpQo qo);

    TopUpVo createTopUp(TopUpDto dto, Long userId);

    TopUpVo getTopUpByTradeNo(String tradeNo);

    boolean processPaymentSuccess(String tradeNo, String paymentProvider);

    boolean adminCompleteTopUp(String tradeNo, String clientIp);
}
