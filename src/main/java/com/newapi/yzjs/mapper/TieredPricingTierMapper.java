
package com.newapi.yzjs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newapi.yzjs.entity.TieredPricingTier;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TieredPricingTierMapper extends BaseMapper<TieredPricingTier> {

    List<TieredPricingTier> selectByPricingIdAndType(@Param("pricingId") Long pricingId, @Param("tierType") String tierType);

    int deleteByPricingId(@Param("pricingId") Long pricingId);
}
