package com.newapi.yzjs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newapi.yzjs.entity.Log;
import com.newapi.yzjs.entity.dto.ChannelModelStats;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Mapper
public interface LogMapper extends BaseMapper<Log> {

    List<Log> selectAllLogs(@Param("type") Integer type,
                            @Param("startTimestamp") Long startTimestamp,
                            @Param("endTimestamp") Long endTimestamp,
                            @Param("modelName") String modelName,
                            @Param("username") String username,
                            @Param("tokenName") String tokenName,
                            @Param("channel") Integer channel,
                            @Param("group") String group,
                            @Param("requestId") String requestId,
                            @Param("offset") int offset,
                            @Param("limit") int limit);

    long countAllLogs(@Param("type") Integer type,
                      @Param("startTimestamp") Long startTimestamp,
                      @Param("endTimestamp") Long endTimestamp,
                      @Param("modelName") String modelName,
                      @Param("username") String username,
                      @Param("tokenName") String tokenName,
                      @Param("channel") Integer channel,
                      @Param("group") String group,
                      @Param("requestId") String requestId);

    List<Log> selectUserLogs(@Param("userId") Integer userId,
                             @Param("type") Integer type,
                             @Param("startTimestamp") Long startTimestamp,
                             @Param("endTimestamp") Long endTimestamp,
                             @Param("modelName") String modelName,
                             @Param("tokenName") String tokenName,
                             @Param("group") String group,
                             @Param("requestId") String requestId,
                             @Param("offset") int offset,
                             @Param("limit") int limit);

    long countUserLogs(@Param("userId") Integer userId,
                       @Param("type") Integer type,
                       @Param("startTimestamp") Long startTimestamp,
                       @Param("endTimestamp") Long endTimestamp,
                       @Param("modelName") String modelName,
                       @Param("tokenName") String tokenName,
                       @Param("group") String group,
                       @Param("requestId") String requestId);

    BigDecimal sumUsedQuota(@Param("type") Integer type,
                            @Param("startTimestamp") Date startTimestamp,
                            @Param("endTimestamp") Date endTimestamp,
                            @Param("modelName") String modelName,
                            @Param("username") String username,
                            @Param("tokenName") String tokenName,
                            @Param("channel") Integer channel,
                            @Param("group") String group);

    Integer countRpm(@Param("type") Integer type,
                     @Param("startTimestamp") Date startTimestamp,
                     @Param("endTimestamp") Date endTimestamp,
                     @Param("modelName") String modelName,
                     @Param("username") String username,
                     @Param("tokenName") String tokenName,
                     @Param("channel") Integer channel,
                     @Param("group") String group);

    Integer sumTpm(@Param("type") Integer type,
                   @Param("startTimestamp") Date startTimestamp,
                   @Param("endTimestamp") Date endTimestamp,
                   @Param("modelName") String modelName,
                   @Param("username") String username,
                   @Param("tokenName") String tokenName,
                   @Param("channel") Integer channel,
                   @Param("group") String group);

    List<Log> selectLogsByTokenId(@Param("tokenId") Integer tokenId);

    int deleteOldLogs(@Param("targetTimestamp") Date targetTimestamp,
                      @Param("limit") int limit);

    List<Log> selectPendingVideoTasks();

    List<Log> selectPendingMuxTasks();

    /**
     * 按(model_name, channel_id)分组统计平均耗时(ms)和调用次数
     */
    List<ChannelModelStats> selectChannelModelStats(@Param("startTime") Date startTime,
                                                    @Param("channelIds") List<Long> channelIds);
}
