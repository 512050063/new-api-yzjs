package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.entity.ModelSupplier;
import com.newapi.yzjs.entity.dto.ModelSupplierDto;
import com.newapi.yzjs.entity.qo.ModelSupplierQo;
import com.newapi.yzjs.entity.vo.ModelSupplierVo;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.mapper.ModelSupplierMapper;
import com.newapi.yzjs.service.IModelSupplierService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ModelSupplierServiceImpl extends ServiceImpl<ModelSupplierMapper, ModelSupplier> implements IModelSupplierService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createModelSupplier(ModelSupplierDto dto) {
        // 检查名称是否已存在
        LambdaQueryWrapper<ModelSupplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelSupplier::getName, dto.getName());
        if (this.count(wrapper) > 0) {
            throw new BusinessException("供应商名称已存在");
        }

        ModelSupplier entity = new ModelSupplier();
        BeanUtils.copyProperties(dto, entity);
        return this.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateModelSupplier(ModelSupplierDto dto) {
        ModelSupplier entity = this.getById(dto.getId());
        if (entity == null) {
            throw new BusinessException("供应商不存在");
        }

        // 如果修改名称，检查是否与其他供应商冲突
        if (!entity.getName().equals(dto.getName())) {
            LambdaQueryWrapper<ModelSupplier> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ModelSupplier::getName, dto.getName());
            wrapper.ne(ModelSupplier::getId, dto.getId());
            if (this.count(wrapper) > 0) {
                throw new BusinessException("供应商名称已存在");
            }
        }

        BeanUtils.copyProperties(dto, entity);
        return this.updateById(entity);
    }

    @Override
    public ModelSupplierVo getModelSupplierById(Long id) {
        ModelSupplier entity = this.getById(id);
        if (entity == null) {
            throw new BusinessException("供应商不存在");
        }
        return convertToVo(entity);
    }

    @Override
    public List<ModelSupplierVo> getModelSupplierList(ModelSupplierQo qo, int pageNum, int pageSize) {
        Page<ModelSupplier> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ModelSupplier> wrapper = buildQueryWrapper(qo);
        wrapper.orderByDesc(ModelSupplier::getId);

        Page<ModelSupplier> resultPage = this.page(page, wrapper);
        return resultPage.getRecords().stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    @Override
    public long countModelSuppliers(ModelSupplierQo qo) {
        LambdaQueryWrapper<ModelSupplier> wrapper = buildQueryWrapper(qo);
        return this.count(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteModelSupplier(Long id) {
        ModelSupplier entity = this.getById(id);
        if (entity == null) {
            throw new BusinessException("供应商不存在");
        }
        return this.removeById(id);
    }

    private LambdaQueryWrapper<ModelSupplier> buildQueryWrapper(ModelSupplierQo qo) {
        LambdaQueryWrapper<ModelSupplier> wrapper = new LambdaQueryWrapper<>();

        if (qo.getId() != null) {
            wrapper.eq(ModelSupplier::getId, qo.getId());
        }
        if (StringUtils.hasText(qo.getName())) {
            wrapper.like(ModelSupplier::getName, qo.getName());
        }

        return wrapper;
    }

    @Override
    public List<String> getAllSupplierNames() {
        LambdaQueryWrapper<ModelSupplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(ModelSupplier::getName).orderByAsc(ModelSupplier::getName);
        return this.list(wrapper).stream()
                .map(ModelSupplier::getName)
                .collect(Collectors.toList());
    }

    private ModelSupplierVo convertToVo(ModelSupplier entity) {
        ModelSupplierVo vo = new ModelSupplierVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
