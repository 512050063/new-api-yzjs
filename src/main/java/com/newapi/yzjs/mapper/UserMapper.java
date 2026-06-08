
package com.newapi.yzjs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newapi.yzjs.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    List<User> selectUsersWithPagination(@Param("offset") int offset, @Param("limit") int limit, @Param("deleted") Boolean includeDeleted);

    long countUsers(@Param("deleted") Boolean includeDeleted);

    List<User> searchUsers(@Param("keyword") String keyword,
                           @Param("groupName") String groupName,
                           @Param("isKeywordNumber") Boolean isKeywordNumber,
                           @Param("offset") int offset,
                           @Param("limit") int limit,
                           @Param("deleted") Boolean includeDeleted);

    long countSearchUsers(@Param("keyword") String keyword,
                          @Param("groupName") String groupName,
                          @Param("isKeywordNumber") Boolean isKeywordNumber,
                          @Param("deleted") Boolean includeDeleted);

    User selectByUsernameOrEmail(@Param("username") String username,
                                 @Param("email") String email,
                                 @Param("includeDeleted") Boolean includeDeleted);

    User selectByAffCode(@Param("affCode") String affCode,
                         @Param("includeDeleted") Boolean includeDeleted);

    void batchIncreaseQuota(@Param("userIds") List<Long> userIds, @Param("quota") int quota);

    void batchDecreaseQuota(@Param("userIds") List<Long> userIds, @Param("quota") int quota);

    void batchOverrideQuota(@Param("userIds") List<Long> userIds, @Param("quota") int quota);
}

