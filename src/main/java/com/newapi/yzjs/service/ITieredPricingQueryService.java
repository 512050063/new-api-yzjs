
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
     * 判断指定模型是否存在启用的阶梯定价配置
     *
     * @param modelName 模型名称
     * @return true-存在启用的配置，false-不存在
     */
    boolean hasTieredPricing(String modelName);

}
