
package com.newapi.yzjs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newapi.yzjs.entity.Token;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface TokenMapper extends BaseMapper<Token> {

    List<Token> selectUserTokensWithPagination(@Param("userId") Long userId, @Param("offset") int offset,
                                                 @Param("limit") int limit);

    long countUserTokens(@Param("userId") Long userId);

    long countEnabledUserTokens(@Param("userId") Long userId);

    List<Token> searchUserTokens(@Param("userId") Long userId, @Param("keyword") String keyword,
                                  @Param("tokenKey") String tokenKey, @Param("offset") int offset, 
                                  @Param("limit") int limit);

    long countSearchUserTokens(@Param("userId") Long userId, @Param("keyword") String keyword,
                               @Param("tokenKey") String tokenKey);

    Token selectByKey(@Param("key") String key);

    @Update("UPDATE tokens SET remain_quota = remain_quota - #{quota}, used_quota = used_quota + #{quota} WHERE id = #{tokenId}")
    int decreaseTokenQuota(@Param("tokenId") Long tokenId, @Param("quota") BigDecimal quota);

    @Update("UPDATE tokens SET remain_quota = remain_quota + #{quota}, used_quota = used_quota - #{quota} WHERE id = #{tokenId}")
    int increaseTokenQuota(@Param("tokenId") Long tokenId, @Param("quota") BigDecimal quota);
}
