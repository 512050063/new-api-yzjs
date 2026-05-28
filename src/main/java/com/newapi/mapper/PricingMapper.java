
package com.newapi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newapi.entity.Pricing;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PricingMapper extends BaseMapper<Pricing> {

    List<String> selectDistinctModelNames(@Param("offset") int offset, @Param("limit") int limit);

    long countDistinctModelNames();
}

