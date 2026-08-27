package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.ModelSupplier;
import com.newapi.yzjs.entity.dto.ModelSupplierDto;

public interface IModelSupplierService extends IService<ModelSupplier> {

    boolean createSupplier(ModelSupplierDto dto);

    boolean updateSupplier(ModelSupplierDto dto);

    boolean deleteSupplier(Long id);
}
