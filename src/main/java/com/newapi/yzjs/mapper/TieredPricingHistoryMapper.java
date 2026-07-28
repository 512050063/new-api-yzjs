
package com.newapi.yzjs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newapi.yzjs.entity.TieredPricingHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TieredPricingHistoryMapper extends BaseMapper<TieredPricingHistory> {

    List<TieredPricingHistory> selectByPricingId(@Param("pricingId") Long pricingId);
}
