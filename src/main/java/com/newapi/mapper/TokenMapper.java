
package com.newapi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newapi.entity.Token;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TokenMapper extends BaseMapper<Token> {

    List<Token> selectUserTokensWithPagination(@Param("userId") Long userId, @Param("offset") int offset,
                                                 @Param("limit") int limit);

    long countUserTokens(@Param("userId") Long userId);

    List<Token> searchUserTokens(@Param("userId") Long userId, @Param("keyword") String keyword,
                                  @Param("tokenKey") String tokenKey, @Param("offset") int offset, 
                                  @Param("limit") int limit);

    long countSearchUserTokens(@Param("userId") Long userId, @Param("keyword") String keyword,
                               @Param("tokenKey") String tokenKey);

    Token selectByKey(@Param("key") String key);
}
