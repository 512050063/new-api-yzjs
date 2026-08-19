package com.newapi.yzjs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newapi.yzjs.entity.TieredPricingRateRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TieredPricingRateRuleMapper extends BaseMapper<TieredPricingRateRule> {

    int deleteByPricingId(@Param("pricingId") Long pricingId);
}