
package com.newapi.yzjs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newapi.yzjs.entity.TieredPricingDuration;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TieredPricingDurationMapper extends BaseMapper<TieredPricingDuration> {

    List<TieredPricingDuration> selectByPricingIdAndType(@Param("pricingId") Long pricingId, @Param("durationType") String durationType);

    int deleteByPricingId(@Param("pricingId") Long pricingId);
}
