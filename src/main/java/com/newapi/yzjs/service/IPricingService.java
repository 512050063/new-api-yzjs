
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



    Page<PricingVo> getPricingPage(PricingQo pricingQo, int pageNum, int pageSize);

    long countPricings(PricingQo pricingQo);

    PricingVo getPricingByModelName(String modelName);


    List<PricingVo> searchPricings(String keyword, String modelName, String tagName, String suppliersName, Integer quotaType);


    List<PricingVo> getAllEnabledPricings();

    Map<String, Double> getGroupRatio(String userGroup);

    PricingCompareVo comparePricing(Long id);

}
