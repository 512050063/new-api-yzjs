
package com.newapi.yzjs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newapi.yzjs.entity.Channel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ChannelMapper extends BaseMapper<Channel> {

    List<Channel> selectChannelsWithPagination(@Param("offset") int offset, @Param("limit") int limit, 
                                                 @Param("status") Integer status, @Param("type") Integer type);

    long countChannels(@Param("status") Integer status, @Param("type") Integer type);

    List<Channel> searchChannels(@Param("keyword") String keyword, @Param("group") String group, 
                                  @Param("model") String model, @Param("status") Integer status, 
                                  @Param("type") Integer type);

    List<Channel> selectByTag(@Param("tag") String tag);

    List<String> selectDistinctTags(@Param("offset") int offset, @Param("limit") int limit);

    long countDistinctTags();
}
