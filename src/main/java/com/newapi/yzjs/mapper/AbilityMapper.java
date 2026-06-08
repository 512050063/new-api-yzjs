
package com.newapi.yzjs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newapi.yzjs.entity.Ability;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AbilityMapper extends BaseMapper<Ability> {

    List<String> selectDistinctModels(@Param("offset") int offset, @Param("limit") int limit);

    long countDistinctModels();

    List<String> selectDistinctGroups(@Param("offset") int offset, @Param("limit") int limit);

    long countDistinctGroups();

    List<String> selectEnabledModelsByGroup(@Param("group") String group);
}

