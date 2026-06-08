
package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.Ability;
import com.newapi.yzjs.entity.dto.AbilityDto;
import com.newapi.yzjs.entity.qo.AbilityQo;
import com.newapi.yzjs.entity.vo.AbilityVo;

import java.util.List;

public interface IAbilityService extends IService<Ability> {

    /**
     * 创建能力
     *
     * @param abilityDto 能力数据
     * @return 创建后的能力VO
     */
    AbilityVo createAbility(AbilityDto abilityDto);

    /**
     * 更新能力
     *
     * @param abilityDto 能力数据
     * @return 更新后的能力VO
     */
    AbilityVo updateAbility(AbilityDto abilityDto);

    /**
     * 根据ID获取能力详情
     *
     * @param group 组
     * @param model 模型
     * @param channelId 渠道ID
     * @return 能力VO
     */
    AbilityVo getAbilityById(String group, String model, Long channelId);

    /**
     * 删除能力
     *
     * @param group 组
     * @param model 模型
     * @param channelId 渠道ID
     * @return 是否成功
     */
    boolean deleteAbility(String group, String model, Long channelId);

    /**
     * 批量删除能力
     *
     * @param abilityQo 查询条件
     * @return 是否成功
     */
    boolean batchDeleteAbilities(AbilityQo abilityQo);

    /**
     * 分页查询能力列表
     *
     * @param abilityQo 查询条件
     * @param pageNum   页码
     * @param pageSize  每页大小
     * @return 能力列表
     */
    List<AbilityVo> getAbilityList(AbilityQo abilityQo, int pageNum, int pageSize);

    /**
     * 统计能力数量
     *
     * @param abilityQo 查询条件
     * @return 能力数量
     */
    long countAbilities(AbilityQo abilityQo);

    /**
     * 启用/禁用能力
     *
     * @param group 组
     * @param model 模型
     * @param channelId 渠道ID
     * @param enabled 是否启用
     * @return 是否成功
     */
    boolean updateAbilityEnabled(String group, String model, Long channelId, Boolean enabled);

    /**
     * 批量启用/禁用能力
     *
     * @param abilityQo 查询条件
     * @param enabled 是否启用
     * @return 是否成功
     */
    boolean batchUpdateAbilityEnabled(AbilityQo abilityQo, Boolean enabled);

    /**
     * 获取启用的能力列表
     *
     * @return 能力列表
     */
    List<Ability> getEnabledAbilities();

    /**
     * 根据模型获取能力
     *
     * @param model 模型名称
     * @return 能力列表
     */
    List<Ability> getAbilitiesByModel(String model);

    /**
     * 根据组获取能力
     *
     * @param group 组
     * @return 能力列表
     */
    List<Ability> getAbilitiesByGroup(String group);

    /**
     * 根据渠道ID获取能力
     *
     * @param channelId 渠道ID
     * @return 能力列表
     */
    List<Ability> getAbilitiesByChannelId(Long channelId);

    /**
     * 根据组和模型获取能力
     *
     * @param group 组
     * @param model 模型
     * @return 能力列表
     */
    List<Ability> getAbilitiesByGroupAndModel(String group, String model);

    /**
     * 根据标签获取能力
     *
     * @param tag 标签
     * @return 能力列表
     */
    List<Ability> getAbilitiesByTag(String tag);

    /**
     * 搜索能力
     *
     * @param keyword 关键词
     * @param group   分组
     * @param model   模型
     * @param enabled 是否启用
     * @return 能力列表
     */
    List<AbilityVo> searchAbilities(String keyword, String group, String model, Boolean enabled);

    /**
     * 获取所有模型（去重）
     *
     * @param offset 偏移量
     * @param limit  限制数量
     * @return 模型列表
     */
    List<String> getModels(int offset, int limit);

    /**
     * 统计模型数量
     *
     * @return 模型数量
     */
    long countModels();

    /**
     * 获取所有组（去重）
     *
     * @param offset 偏移量
     * @param limit  限制数量
     * @return 组列表
     */
    List<String> getGroups(int offset, int limit);

    /**
     * 统计组数量
     *
     * @return 组数量
     */
    long countGroups();

    /**
     * 批量设置能力标签
     *
     * @param abilityQo 查询条件
     * @param tag 标签
     * @return 是否成功
     */
    boolean batchSetTag(AbilityQo abilityQo, String tag);

    /**
     * 批量设置能力优先级
     *
     * @param abilityQo 查询条件
     * @param priority 优先级
     * @return 是否成功
     */
    boolean batchSetPriority(AbilityQo abilityQo, Long priority);

    /**
     * 批量设置能力权重
     *
     * @param abilityQo 查询条件
     * @param weight 权重
     * @return 是否成功
     */
    boolean batchSetWeight(AbilityQo abilityQo, Integer weight);

    /**
     * 获取指定分组的启用模型列表
     *
     * @param group 分组名称
     * @return 模型列表
     */
    List<String> getEnabledModelsByGroup(String group);

}

