package com.newapi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.entity.Redemption;
import com.newapi.entity.dto.RedemptionDto;
import com.newapi.entity.qo.RedemptionQo;
import com.newapi.entity.vo.RedemptionVo;

import java.util.List;

public interface IRedemptionService extends IService<Redemption> {

    List<RedemptionVo> getAllRedemptions(RedemptionQo qo, int pageNum, int pageSize);

    long countRedemptions(RedemptionQo qo);

    RedemptionVo getRedemptionById(Long id);

    RedemptionVo getRedemptionByKey(String key);

    List<String> createRedemptions(RedemptionDto dto);

    boolean updateRedemption(RedemptionDto dto);

    boolean deleteRedemption(Long id);

    boolean redeemRedemption(String key, Long userId);

    int deleteInvalidRedemptions();
}
