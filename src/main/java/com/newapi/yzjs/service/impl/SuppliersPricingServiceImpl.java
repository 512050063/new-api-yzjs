package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.entity.SuppliersPricing;
import com.newapi.yzjs.entity.qo.SuppliersPricingQo;
import com.newapi.yzjs.entity.vo.SuppliersPricingVo;
import com.newapi.yzjs.mapper.SuppliersPricingMapper;
import com.newapi.yzjs.service.ISuppliersPricingService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class SuppliersPricingServiceImpl extends ServiceImpl<SuppliersPricingMapper, SuppliersPricing>
        implements ISuppliersPricingService {

    @Override
    public Page<SuppliersPricingVo> getSuppliersPricingPage(SuppliersPricingQo qo, int pageNum, int pageSize) {
        LambdaQueryWrapper<SuppliersPricing> wrapper = new LambdaQueryWrapper<>();

        // 构建查询条件
        if (qo != null) {
            if (StringUtils.hasText(qo.getModelName())) {
                wrapper.like(SuppliersPricing::getModelName, qo.getModelName());
            }
            if (StringUtils.hasText(qo.getSuppliersName())) {
                wrapper.like(SuppliersPricing::getSuppliersName, qo.getSuppliersName());
            }
        }

        wrapper.orderByDesc(SuppliersPricing::getId);

        // 执行分页查询
        Page<SuppliersPricing> page = new Page<>(pageNum, pageSize);
        Page<SuppliersPricing> entityPage = this.page(page, wrapper);

        // 转换为VO
        Page<SuppliersPricingVo> voPage = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        voPage.setRecords(entityPage.getRecords().stream()
                .map(this::convertToVo)
                .toList());

        return voPage;
    }

    @Override
    public SuppliersPricingVo createSuppliersPricing(SuppliersPricingVo vo) {
        SuppliersPricing entity = new SuppliersPricing();
        BeanUtils.copyProperties(vo, entity);

        this.save(entity);

        return convertToVo(entity);
    }

    @Override
    public SuppliersPricingVo updateSuppliersPricing(Long id, SuppliersPricingVo vo) {
        SuppliersPricing entity = this.getById(id);
        if (entity == null) {
            throw new RuntimeException("供应商定价不存在");
        }

        BeanUtils.copyProperties(vo, entity, "id", "createdAt", "updatedAt");

        this.updateById(entity);

        return convertToVo(entity);
    }

    @Override
    public boolean deleteSuppliersPricing(Long id) {
        return this.removeById(id);
    }

    /**
     * 实体转VO
     */
    private SuppliersPricingVo convertToVo(SuppliersPricing entity) {
        SuppliersPricingVo vo = new SuppliersPricingVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
