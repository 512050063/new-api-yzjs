
package com.newapi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.entity.Pricing;
import com.newapi.entity.dto.PricingDto;
import com.newapi.entity.qo.PricingQo;
import com.newapi.entity.vo.PricingVo;

import java.util.List;

public interface IPricingService extends IService<Pricing> {

    PricingVo createPricing(PricingDto pricingDto);

    PricingVo updatePricing(PricingDto pricingDto);

    PricingVo getPricingById(Long id);

    boolean deletePricing(Long id);

    boolean batchDeletePricings(List<Long> ids);

    List<PricingVo> getPricingList(PricingQo pricingQo, int pageNum, int pageSize);

    long countPricings(PricingQo pricingQo);

    PricingVo getPricingByModelName(String modelName);

    List<Pricing> getPricingsByVendorId(Integer vendorId);

    List<Pricing> getPricingsByQuotaType(Integer quotaType);

    List<PricingVo> searchPricings(String keyword, String modelName, Integer vendorId, Integer quotaType);

    List<String> getModelNames(int offset, int limit);

    long countModelNames();

    List<PricingVo> getAllEnabledPricings();

}

