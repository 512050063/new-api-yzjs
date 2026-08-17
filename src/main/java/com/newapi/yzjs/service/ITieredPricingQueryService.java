
package com.newapi.yzjs.service;

import com.newapi.yzjs.entity.dto.TieredPricingFullDto;

public interface ITieredPricingQueryService {

    /**
     * 根据模型名称获取完整的阶梯定价配置
     *
     * @param modelName 模型名称
     * @return 完整定价配置DTO，包含主表和所有子表数据，未找到返回null
     */
    TieredPricingFullDto getFullPricingByModelName(String modelName);

    /**
     * 根据模型名称和渠道ID获取完整的阶梯定价配置
     * 优先返回渠道专属定价(pricing_scope=1)，不存在则返回全局定价(pricing_scope=0)
     *
     * @param modelName 模型名称
     * @param channelId 渠道ID，为null时等价于getFullPricingByModelName
     * @return 完整定价配置DTO，未找到返回null
     */
    TieredPricingFullDto getFullPricingByModelNameAndChannel(String modelName, Long channelId);

    /**
     * 判断指定模型是否存在启用的阶梯定价配置
     *
     * @param modelName 模型名称
     * @return true-存在启用的配置，false-不存在
     */
    boolean hasTieredPricing(String modelName);

}
