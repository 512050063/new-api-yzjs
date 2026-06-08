package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.entity.Model;
import com.newapi.yzjs.entity.dto.ModelDto;
import com.newapi.yzjs.entity.qo.ModelQo;
import com.newapi.yzjs.entity.vo.ModelVo;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.mapper.ModelMapper;
import com.newapi.yzjs.service.IModelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ModelServiceImpl extends ServiceImpl<ModelMapper, Model> implements IModelService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createModel(ModelDto modelDto) {
        // 检查模型名称是否已存在
        LambdaQueryWrapper<Model> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Model::getModelName, modelDto.getModelName());
        if (this.count(wrapper) > 0) {
            throw new BusinessException("模型名称已存在");
        }

        Model model = new Model();
        BeanUtils.copyProperties(modelDto, model);
        return this.save(model);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateModel(ModelDto modelDto) {
        Model model = this.getById(modelDto.getId());
        if (model == null) {
            throw new BusinessException("模型不存在");
        }

        // 如果修改名称，检查是否与其他模型冲突
        if (!model.getModelName().equals(modelDto.getModelName())) {
            LambdaQueryWrapper<Model> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Model::getModelName, modelDto.getModelName());
            wrapper.ne(Model::getId, modelDto.getId());
            if (this.count(wrapper) > 0) {
                throw new BusinessException("模型名称已存在");
            }
        }

        BeanUtils.copyProperties(modelDto, model);
        return this.updateById(model);
    }

    @Override
    public ModelVo getModelById(Long id) {
        Model model = this.getById(id);
        if (model == null) {
            throw new BusinessException("模型不存在");
        }
        return convertToVo(model);
    }

    @Override
    public List<ModelVo> getModelList(ModelQo modelQo, int pageNum, int pageSize) {
        Page<Model> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Model> wrapper = buildQueryWrapper(modelQo);
        wrapper.orderByDesc(Model::getId);

        Page<Model> resultPage = this.page(page, wrapper);
        return resultPage.getRecords().stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    @Override
    public long countModels(ModelQo modelQo) {
        LambdaQueryWrapper<Model> wrapper = buildQueryWrapper(modelQo);
        return this.count(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteModel(Long id) {
        Model model = this.getById(id);
        if (model == null) {
            throw new BusinessException("模型不存在");
        }
        return this.removeById(id);
    }

    private LambdaQueryWrapper<Model> buildQueryWrapper(ModelQo modelQo) {
        LambdaQueryWrapper<Model> wrapper = new LambdaQueryWrapper<>();

        if (modelQo.getId() != null) {
            wrapper.eq(Model::getId, modelQo.getId());
        }
        if (StringUtils.hasText(modelQo.getModelName())) {
            wrapper.like(Model::getModelName, modelQo.getModelName());
        }
        if (StringUtils.hasText(modelQo.getTags())) {
            wrapper.like(Model::getTags, modelQo.getTags());
        }
        if (modelQo.getVendorId() != null) {
            wrapper.eq(Model::getVendorId, modelQo.getVendorId());
        }
        if (modelQo.getStatus() != null) {
            wrapper.eq(Model::getStatus, modelQo.getStatus());
        }
        if (modelQo.getSyncOfficial() != null) {
            wrapper.eq(Model::getSyncOfficial, modelQo.getSyncOfficial());
        }

        return wrapper;
    }

    private ModelVo convertToVo(Model model) {
        ModelVo vo = new ModelVo();
        BeanUtils.copyProperties(model, vo);
        return vo;
    }
}
