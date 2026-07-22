package com.newapi.yzjs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newapi.yzjs.entity.QuotaData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface QuotaDataMapper extends BaseMapper<QuotaData> {

    List<QuotaData> selectQuotaDataByUsername(@Param("username") String username,
                                               @Param("startTimestamp") Date startTimestamp,
                                               @Param("endTimestamp") Date endTimestamp);

    List<QuotaData> selectQuotaDataByUserId(@Param("userId") Long userId,
                                             @Param("startTimestamp") Date startTimestamp,
                                             @Param("endTimestamp") Date endTimestamp);

    List<QuotaData> selectQuotaDataGroupByUser(@Param("startTimestamp") Date startTimestamp,
                                                @Param("endTimestamp") Date endTimestamp);

    List<QuotaData> selectAllQuotaData(@Param("startTimestamp") Date startTimestamp,
                                        @Param("endTimestamp") Date endTimestamp,
                                        @Param("username") String username);
}
