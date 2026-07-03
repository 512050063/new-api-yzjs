package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.entity.ModelTag;
import com.newapi.yzjs.entity.dto.ModelTagDto;
import com.newapi.yzjs.entity.qo.ModelTagQo;
import com.newapi.yzjs.entity.vo.ModelTagVo;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.mapper.ModelTagMapper;
import com.newapi.yzjs.service.IModelTagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ModelTagServiceImpl extends ServiceImpl<ModelTagMapper, ModelTag> implements IModelTagService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createModelTag(ModelTagDto dto) {
        // 检查名称是否已存在
        LambdaQueryWrapper<ModelTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelTag::getName, dto.getName());
        if (this.count(wrapper) > 0) {
            throw new BusinessException("标签名称已存在");
        }

        ModelTag entity = new ModelTag();
        BeanUtils.copyProperties(dto, entity);
        return this.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateModelTag(ModelTagDto dto) {
        ModelTag entity = this.getById(dto.getId());
        if (entity == null) {
            throw new BusinessException("标签不存在");
        }

        // 如果修改名称，检查是否与其他标签冲突
        if (!entity.getName().equals(dto.getName())) {
            LambdaQueryWrapper<ModelTag> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ModelTag::getName, dto.getName());
            wrapper.ne(ModelTag::getId, dto.getId());
            if (this.count(wrapper) > 0) {
                throw new BusinessException("标签名称已存在");
            }
        }

        BeanUtils.copyProperties(dto, entity);
        return this.updateById(entity);
    }

    @Override
    public ModelTagVo getModelTagById(Long id) {
        ModelTag entity = this.getById(id);
        if (entity == null) {
            throw new BusinessException("标签不存在");
        }
        return convertToVo(entity);
    }

    @Override
    public List<ModelTagVo> getModelTagList(ModelTagQo qo, int pageNum, int pageSize) {
        Page<ModelTag> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ModelTag> wrapper = buildQueryWrapper(qo);
        wrapper.orderByDesc(ModelTag::getId);

        Page<ModelTag> resultPage = this.page(page, wrapper);
        return resultPage.getRecords().stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    @Override
    public long countModelTags(ModelTagQo qo) {
        LambdaQueryWrapper<ModelTag> wrapper = buildQueryWrapper(qo);
        return this.count(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteModelTag(Long id) {
        ModelTag entity = this.getById(id);
        if (entity == null) {
            throw new BusinessException("标签不存在");
        }
        return this.removeById(id);
    }

    private LambdaQueryWrapper<ModelTag> buildQueryWrapper(ModelTagQo qo) {
        LambdaQueryWrapper<ModelTag> wrapper = new LambdaQueryWrapper<>();

        if (qo.getId() != null) {
            wrapper.eq(ModelTag::getId, qo.getId());
        }
        if (StringUtils.hasText(qo.getName())) {
            wrapper.like(ModelTag::getName, qo.getName());
        }

        return wrapper;
    }

    @Override
    public List<String> getAllTagNames() {
        LambdaQueryWrapper<ModelTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(ModelTag::getName).orderByAsc(ModelTag::getName);
        return this.list(wrapper).stream()
                .map(ModelTag::getName)
                .collect(Collectors.toList());
    }

    private ModelTagVo convertToVo(ModelTag entity) {
        ModelTagVo vo = new ModelTagVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
