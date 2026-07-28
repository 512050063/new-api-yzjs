
package com.newapi.yzjs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newapi.yzjs.entity.TieredPricingResolution;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TieredPricingResolutionMapper extends BaseMapper<TieredPricingResolution> {

    List<TieredPricingResolution> selectByPricingIdAndType(@Param("pricingId") Long pricingId, @Param("resolutionType") String resolutionType);

    int deleteByPricingId(@Param("pricingId") Long pricingId);
}
