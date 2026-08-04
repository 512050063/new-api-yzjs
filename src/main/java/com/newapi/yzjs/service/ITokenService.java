
package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.Token;
import com.newapi.yzjs.entity.dto.TokenDto;
import com.newapi.yzjs.entity.qo.TokenQo;
import com.newapi.yzjs.entity.vo.TokenVo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface ITokenService extends IService<Token> {

    /**
     * 创建令牌
     *
     * @param tokenDto 令牌数据
     * @return 创建后的令牌VO（包含完整密钥）
     */
    TokenVo createToken(TokenDto tokenDto);

    /**
     * 更新令牌
     *
     * @param tokenDto 令牌数据
     * @return 更新后的令牌VO
     */
    TokenVo updateToken(TokenDto tokenDto);

    /**
     * 更新令牌状态
     *
     * @param tokenDto 令牌数据（仅包含id和status）
     * @return 更新后的令牌VO
     */
    TokenVo updateTokenStatus(TokenDto tokenDto);

    /**
     * 根据ID获取令牌详情
     *
     * @param id 令牌ID
     * @return 令牌VO（密钥已脱敏）
     */
    TokenVo getTokenById(Long id);

    /**
     * 根据ID获取令牌完整信息（包含密钥）
     *
     * @param id 令牌ID
     * @return 令牌VO（包含完整密钥）
     */
    TokenVo getTokenByIdWithKey(Long id);

    /**
     * 根据密钥获取令牌
     *
     * @param key 密钥
     * @return 令牌实体
     */
    Token getTokenByKey(String key);

    /**
     * 删除令牌
     *
     * @param id 令牌ID
     * @return 是否成功
     */
    boolean deleteToken(Long id);

    /**
     * 批量删除令牌
     *
     * @param ids 令牌ID列表
     * @return 是否成功
     */
    boolean batchDeleteTokens(List<Long> ids);

    /**
     * 批量获取令牌密钥
     *
     * @param ids 令牌ID列表
     * @return 令牌ID到密钥的映射
     */
    Map<Long, String> getTokenKeysByIds(List<Long> ids);

    /**
     * 分页查询当前用户的令牌列表
     *
     * @param tokenQo 查询条件
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 令牌列表
     */
    List<TokenVo> getCurrentUserTokenList(TokenQo tokenQo, int pageNum, int pageSize);

    /**
     * 统计当前用户的令牌数量
     *
     * @param tokenQo 查询条件
     * @return 令牌数量
     */
    long countCurrentUserTokens(TokenQo tokenQo);

    /**
     * 分页查询用户的令牌列表
     *
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 令牌列表
     */
    List<TokenVo> getUserTokenList(Long userId, int pageNum, int pageSize);

    /**
     * 统计用户的令牌数量
     *
     * @param userId 用户ID
     * @return 令牌数量
     */
    long countUserTokens(Long userId);

    /**
     * 统计用户启用中的令牌数量。
     *
     * @param userId 用户ID
     * @return 启用令牌数量
     */
    long countEnabledUserTokens(Long userId);

    /**
     * 搜索当前用户的令牌
     *
     * @param keyword 关键词
     * @param tokenKey 密钥关键词
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 令牌列表
     */
    List<TokenVo> searchCurrentUserTokens(String keyword, String tokenKey, int offset, int limit);

    /**
     * 统计搜索结果数量
     *
     * @param keyword 关键词
     * @param tokenKey 密钥关键词
     * @return 令牌数量
     */
    long countSearchCurrentUserTokens(String keyword, String tokenKey);

    /**
     * 增加令牌配额
     *
     * @param id 令牌ID
     * @param quota 配额增量
     * @return 是否成功
     */
    boolean increaseTokenQuota(Long id, BigDecimal quota);

    /**
     * 减少令牌配额
     *
     * @param id 令牌ID
     * @param quota 配额减量
     * @return 是否成功
     */
    boolean decreaseTokenQuota(Long id, BigDecimal quota);

    /**
     * 覆盖令牌配额
     *
     * @param id 令牌ID
     * @param quota 新配额
     * @return 是否成功
     */
    boolean overrideTokenQuota(Long id, BigDecimal quota);

    /**
     * 更新令牌访问时间
     *
     * @param id 令牌ID
     */
    void updateAccessedTime(Long id);

    /**
     * 验证令牌是否有效
     *
     * @param key 密钥
     * @return 令牌实体（如果有效）
     */
    Token validateToken(String key);

    /**
     * 禁用模型限制
     *
     * @param id 令牌ID
     * @return 是否成功
     */
    boolean disableModelLimits(Long id);

    /**
     * 生成新的密钥
     *
     * @return 密钥
     */
    String generateTokenKey();

    /**
     * 脱敏密钥
     *
     * @param key 原始密钥
     * @return 脱敏后的密钥
     */
    String maskTokenKey(String key);
}
