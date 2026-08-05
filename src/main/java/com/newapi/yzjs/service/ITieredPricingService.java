
package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.TieredPricing;
import com.newapi.yzjs.entity.dto.TieredPricingDto;
import com.newapi.yzjs.entity.qo.TieredPricingQo;
import com.newapi.yzjs.entity.vo.TieredPricingHistoryVo;
import com.newapi.yzjs.entity.vo.TieredPricingVo;

import java.util.List;

public interface ITieredPricingService extends IService<TieredPricing> {

    TieredPricingVo createPricing(TieredPricingDto dto);

    TieredPricingVo updatePricing(TieredPricingDto dto);

    TieredPricingVo getPricingById(Long id);

    boolean deletePricing(Long id);

    Page<TieredPricingVo> getPricingPage(TieredPricingQo qo, int pageNum, int pageSize);

    boolean toggleStatus(Long id, Integer status);

    List<TieredPricingHistoryVo> getPricingHistory(Long pricingId);

    /**
     * 获取模型广场列表
     * @param qo
     * @param pageNum
     * @param pageSize
     * @return
     */
    Page<TieredPricingVo> modelSquare(TieredPricingQo qo, int pageNum, int pageSize);
}
