
package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.TieredPricing;
import com.newapi.yzjs.entity.dto.TieredPricingDto;
import com.newapi.yzjs.entity.qo.TieredPricingCompareQo;
import com.newapi.yzjs.entity.qo.TieredPricingQo;
import com.newapi.yzjs.entity.vo.TieredPricingCompareDetailVo;
import com.newapi.yzjs.entity.vo.TieredPricingCompareSummaryVo;
import com.newapi.yzjs.entity.vo.TieredPricingHistoryVo;
import com.newapi.yzjs.entity.vo.TieredPricingVo;

import java.util.List;

public interface ITieredPricingService extends IService<TieredPricing> {

    TieredPricingVo createPricing(TieredPricingDto dto);

    TieredPricingVo updatePricing(TieredPricingDto dto);

    TieredPricingVo getPricingById(Long id);

    TieredPricingVo getPricingById(Long id, Integer expectedScope);

    boolean deletePricing(Long id);

    boolean deletePricing(Long id, Integer expectedScope);

    Page<TieredPricingVo> getPricingPage(TieredPricingQo qo, int pageNum, int pageSize);

    boolean toggleStatus(Long id, Integer status);

    boolean toggleStatus(Long id, Integer status, Integer expectedScope);

    List<TieredPricingHistoryVo> getPricingHistory(Long pricingId);

    List<TieredPricingHistoryVo> getPricingHistory(Long pricingId, Integer expectedScope);

    /**
     * 获取模型广场列表
     * @param qo
     * @param pageNum
     * @param pageSize
     * @return
     */
    Page<TieredPricingVo> modelSquare(TieredPricingQo qo, int pageNum, int pageSize);

    TieredPricingCompareSummaryVo compareTieredPricing(TieredPricingCompareQo qo);

    TieredPricingCompareDetailVo getCompareDetail(String modelId, Long channelId);

    TieredPricingVo getPricingByModelName(String modelName);
}
