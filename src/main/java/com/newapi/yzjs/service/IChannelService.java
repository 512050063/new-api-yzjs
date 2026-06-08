
package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.Channel;
import com.newapi.yzjs.entity.dto.ChannelDto;
import com.newapi.yzjs.entity.qo.ChannelQo;
import com.newapi.yzjs.entity.vo.ChannelVo;

import java.util.List;

public interface IChannelService extends IService<Channel> {

    /**
     * 创建渠道
     *
     * @param channelDto 渠道数据
     * @return 创建后的渠道VO
     */
    ChannelVo createChannel(ChannelDto channelDto);

    /**
     * 更新渠道
     *
     * @param channelDto 渠道数据
     * @return 更新后的渠道VO
     */
    ChannelVo updateChannel(ChannelDto channelDto);

    /**
     * 根据ID获取渠道详情
     *
     * @param id 渠道ID
     * @return 渠道VO
     */
    ChannelVo getChannelById(Long id);

    /**
     * 根据ID获取渠道（包含密钥信息）
     *
     * @param id 渠道ID
     * @return 渠道实体
     */
    Channel getChannelByIdWithKey(Long id);

    /**
     * 删除渠道
     *
     * @param id 渠道ID
     * @return 是否成功
     */
    boolean deleteChannel(Long id);

    /**
     * 批量删除渠道
     *
     * @param ids 渠道ID列表
     * @return 是否成功
     */
    boolean batchDeleteChannels(List<Long> ids);

    /**
     * 分页查询渠道列表
     *
     * @param channelQo 查询条件
     * @param pageNum   页码
     * @param pageSize  每页大小
     * @return 渠道列表
     */
    List<ChannelVo> getChannelList(ChannelQo channelQo, int pageNum, int pageSize);

    /**
     * 统计渠道数量
     *
     * @param channelQo 查询条件
     * @return 渠道数量
     */
    long countChannels(ChannelQo channelQo);

    /**
     * 启用/禁用渠道
     *
     * @param id     渠道ID
     * @param status 状态
     * @return 是否成功
     */
    boolean updateChannelStatus(Long id, Integer status);

    /**
     * 批量启用/禁用渠道
     *
     * @param ids    渠道ID列表
     * @param status 状态
     * @return 是否成功
     */
    boolean batchUpdateChannelStatus(List<Long> ids, Integer status);

    /**
     * 根据标签启用渠道
     *
     * @param tag 标签
     * @return 是否成功
     */
    boolean enableChannelByTag(String tag);

    /**
     * 根据标签禁用渠道
     *
     * @param tag 标签
     * @return 是否成功
     */
    boolean disableChannelByTag(String tag);

    /**
     * 测试渠道
     *
     * @param id 渠道ID
     * @return 测试结果（响应时间毫秒）
     */
    Integer testChannel(Long id);

    /**
     * 获取启用的渠道列表
     *
     * @return 渠道列表
     */
    List<Channel> getEnabledChannels();

    /**
     * 根据模型获取渠道
     *
     * @param model 模型名称
     * @return 渠道列表
     */
    List<Channel> getChannelsByModel(String model);

    /**
     * 根据标签获取渠道
     *
     * @param tag 标签
     * @return 渠道列表
     */
    List<Channel> getChannelsByTag(String tag);

    /**
     * 搜索渠道
     *
     * @param keyword 关键词
     * @param group   分组
     * @param model   模型
     * @param status  状态
     * @param type    类型
     * @return 渠道列表
     */
    List<ChannelVo> searchChannels(String keyword, String group, String model, Integer status, Integer type);

    /**
     * 获取所有标签（分页）
     *
     * @param offset 偏移量
     * @param limit  限制数量
     * @return 标签列表
     */
    List<String> getTags(int offset, int limit);

    /**
     * 统计标签数量
     *
     * @return 标签数量
     */
    long countTags();

    /**
     * 更新渠道响应时间
     *
     * @param id           渠道ID
     * @param responseTime 响应时间（毫秒）
     */
    void updateResponseTime(Long id, Integer responseTime);

    /**
     * 更新渠道余额
     *
     * @param id      渠道ID
     * @param balance 余额
     */
    void updateBalance(Long id, Double balance);

    /**
     * 更新渠道已使用配额
     *
     * @param id    渠道ID
     * @param quota 配额增量
     */
    void updateUsedQuota(Long id, Long quota);

    /**
     * 批量设置渠道标签
     *
     * @param ids 渠道ID列表
     * @param tag 标签
     * @return 是否成功
     */
    boolean batchSetTag(List<Long> ids, String tag);

    /**
     * 按类型统计渠道数量
     *
     * @return 类型到数量的映射
     */
    java.util.Map<Long, Long> countChannelsByType();

    /**
     * 获取上游模型列表
     *
     * @param baseUrl 基础 URL
     * @param type    渠道类型
     * @param key     密钥
     * @return 模型列表
     */
    java.util.List<String> fetchModels(String baseUrl, Integer type, String key);

    /**
     * 从现有渠道获取模型列表
     *
     * @param id 渠道 ID
     * @return 模型列表
     */
    java.util.List<String> fetchUpstreamModels(Long id);

    /**
     * 复制渠道
     *
     * @param id          原渠道 ID
     * @param suffix      名称后缀
     * @param resetBalance 是否重置余额
     * @return 新渠道 ID
     */
    Long copyChannel(Long id, String suffix, Boolean resetBalance);

    /**
     * 删除禁用的渠道
     *
     * @return 删除的数量
     */
    int deleteDisabledChannels();

    /**
     * 更新渠道余额
     *
     * @param id 渠道 ID
     */
    void updateChannelBalance(Long id);

    /**
     * 多密钥管理
     *
     * @param request 请求参数
     * @return 响应
     */
    Object manageMultiKeys(com.newapi.yzjs.entity.dto.MultiKeyManageRequest request);

    /**
     * 获取标签的模型
     *
     * @param tag 标签
     * @return 模型字符串
     */
    String getTagModels(String tag);

    /**
     * 编辑标签渠道
     *
     * @param tag          原标签
     * @param newTag       新标签
     * @param modelMapping 模型映射
     * @param models       模型
     * @param groups       分组
     * @param priority     优先级
     * @param weight       权重
     * @param paramOverride 参数覆盖
     * @param headerOverride 头部覆盖
     * @return 是否成功
     */
    boolean editChannelByTag(String tag, String newTag, String modelMapping, String models, String groups, Long priority, Integer weight, String paramOverride, String headerOverride);

    /**
     * 获取所有可用模型
     *
     * @return 模型列表
     */
    java.util.List<String> getAllModels();

    /**
     * 获取所有分组
     *
     * @return 分组列表
     */
    java.util.List<String> getAllGroups();

    /**
     * 测试所有渠道
     *
     * @return 测试结果
     */
    java.util.List<java.util.Map<String, Object>> testAllChannels();

    /**
     * 更新所有渠道余额
     */
    void updateAllChannelsBalance();

    /**
     * 获取启用的模型列表
     *
     * @return 启用的模型列表
     */
    java.util.List<String> getEnabledModels();

    /**
     * 启用标签的渠道
     *
     * @param tag 标签
     * @return 是否成功
     */
    boolean enableTagChannels(String tag);

    /**
     * 禁用标签的渠道
     *
     * @param tag 标签
     * @return 是否成功
     */
    boolean disableTagChannels(String tag);

    /**
     * 编辑标签渠道
     *
     * @param params 参数映射
     * @return 是否成功
     */
    boolean editTagChannels(java.util.Map<String, Object> params);

    /**
     * 获取渠道密钥
     *
     * @param id 渠道ID
     * @return 密钥
     */
    String getChannelKey(Long id);

    /**
     * 修复渠道能力
     *
     * @return 修复结果
     */
    java.util.Map<String, Object> fixChannelsAbilities();
}
