package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.SuppliersPricing;
import com.newapi.yzjs.entity.qo.SuppliersPricingQo;
import com.newapi.yzjs.entity.vo.SuppliersPricingVo;

public interface ISuppliersPricingService extends IService<SuppliersPricing> {

    /**
     * 分页查询供应商定价列表
     */
    Page<SuppliersPricingVo> getSuppliersPricingPage(SuppliersPricingQo qo, int pageNum, int pageSize);

    /**
     * 创建供应商定价
     */
    SuppliersPricingVo createSuppliersPricing(SuppliersPricingVo vo);

    /**
     * 更新供应商定价
     */
    SuppliersPricingVo updateSuppliersPricing(Long id, SuppliersPricingVo vo);

    /**
     * 删除供应商定价
     */
    boolean deleteSuppliersPricing(Long id);
}
