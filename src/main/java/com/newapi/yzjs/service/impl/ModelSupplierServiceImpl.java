package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.entity.ModelSupplier;
import com.newapi.yzjs.entity.dto.ModelSupplierDto;
import com.newapi.yzjs.mapper.ModelSupplierMapper;
import com.newapi.yzjs.service.IModelSupplierService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Slf4j
@Service
public class ModelSupplierServiceImpl extends ServiceImpl<ModelSupplierMapper, ModelSupplier> implements IModelSupplierService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createSupplier(ModelSupplierDto dto) {
        ModelSupplier supplier = new ModelSupplier();
        supplier.setName(dto.getName());
        supplier.setCreatedAt(new Date());
        supplier.setUpdatedAt(new Date());
        supplier.setDeleted(0);
        return this.save(supplier);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSupplier(ModelSupplierDto dto) {
        ModelSupplier supplier = this.getById(dto.getId());
        if (supplier == null) {
            return false;
        }
        supplier.setName(dto.getName());
        supplier.setUpdatedAt(new Date());
        return this.updateById(supplier);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteSupplier(Long id) {
        ModelSupplier supplier = this.getById(id);
        if (supplier != null) {
            supplier.setDeleted(1);
            supplier.setUpdatedAt(new Date());
            this.updateById(supplier);
        }
        return true;
    }
}
