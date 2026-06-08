
package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.Pricing;
import com.newapi.yzjs.entity.dto.PricingDto;
import com.newapi.yzjs.entity.qo.PricingQo;
import com.newapi.yzjs.entity.vo.*;

import java.util.List;
import java.util.Map;

public interface IPricingService extends IService<Pricing> {

    PricingVo createPricing(PricingDto pricingDto);

    PricingVo updatePricing(PricingDto pricingDto);

    PricingVo getPricingById(Long id);

    boolean deletePricing(Long id);

    boolean batchDeletePricings(List<Long> ids);

    List<PricingVo> getPricingList(PricingQo pricingQo, int pageNum, int pageSize);

    Page<PricingVo> getPricingPage(PricingQo pricingQo, int pageNum, int pageSize);

    long countPricings(PricingQo pricingQo);

    PricingVo getPricingByModelName(String modelName);

    List<Pricing> getPricingsByVendorId(Integer vendorId);

    List<Pricing> getPricingsByQuotaType(Integer quotaType);

    List<PricingVo> searchPricings(String keyword, String modelName, Integer vendorId, Integer quotaType);

    List<String> getModelNames(int offset, int limit);

    long countModelNames();

    List<PricingVo> getAllEnabledPricings();

    PricingResponse getPricingResponse(String userGroup);

    List<PricingVo> filterPricingByUsableGroups(List<PricingVo> pricings, Map<String, UsableGroupVo> usableGroup);

    List<PricingVendorVo> getVendors();

    Map<String, Double> getGroupRatio(String userGroup);

    Map<String, UsableGroupVo> getUserUsableGroups(String userGroup);

    Map<String, String> getSupportedEndpoint();

    List<String> getAutoGroups(String userGroup);

}
