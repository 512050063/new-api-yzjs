package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.ModelSupplier;
import com.newapi.yzjs.entity.dto.ModelSupplierDto;
import com.newapi.yzjs.entity.qo.ModelSupplierQo;
import com.newapi.yzjs.entity.vo.ModelSupplierVo;

import java.util.List;

public interface IModelSupplierService extends IService<ModelSupplier> {
    boolean createModelSupplier(ModelSupplierDto dto);
    boolean updateModelSupplier(ModelSupplierDto dto);
    ModelSupplierVo getModelSupplierById(Long id);
    List<ModelSupplierVo> getModelSupplierList(ModelSupplierQo qo, int pageNum, int pageSize);
    long countModelSuppliers(ModelSupplierQo qo);
    boolean deleteModelSupplier(Long id);
    List<String> getAllSupplierNames();
}
