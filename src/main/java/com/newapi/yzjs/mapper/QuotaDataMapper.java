package com.newapi.yzjs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newapi.yzjs.entity.QuotaData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface QuotaDataMapper extends BaseMapper<QuotaData> {

    List<QuotaData> selectQuotaDataByUsername(@Param("username") String username,
                                               @Param("startTimestamp") Long startTimestamp,
                                               @Param("endTimestamp") Long endTimestamp);

    List<QuotaData> selectQuotaDataByUserId(@Param("userId") Integer userId,
                                             @Param("startTimestamp") Long startTimestamp,
                                             @Param("endTimestamp") Long endTimestamp);

    List<QuotaData> selectQuotaDataGroupByUser(@Param("startTimestamp") Long startTimestamp,
                                                @Param("endTimestamp") Long endTimestamp);

    List<QuotaData> selectAllQuotaData(@Param("startTimestamp") Long startTimestamp,
                                        @Param("endTimestamp") Long endTimestamp,
                                        @Param("username") String username);
}
