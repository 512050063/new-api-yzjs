package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.entity.ModelGroup;
import com.newapi.yzjs.entity.dto.ModelGroupDto;
import com.newapi.yzjs.entity.qo.ModelGroupQo;
import com.newapi.yzjs.entity.vo.ModelGroupVo;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.mapper.ModelGroupMapper;
import com.newapi.yzjs.service.IModelGroupService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ModelGroupServiceImpl extends ServiceImpl<ModelGroupMapper, ModelGroup> implements IModelGroupService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createModelGroup(ModelGroupDto dto) {
        // 检查名称是否已存在
        LambdaQueryWrapper<ModelGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelGroup::getName, dto.getName());
        if (this.count(wrapper) > 0) {
            throw new BusinessException("分组名称已存在");
        }

        ModelGroup entity = new ModelGroup();
        BeanUtils.copyProperties(dto, entity);
        return this.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateModelGroup(ModelGroupDto dto) {
        ModelGroup entity = this.getById(dto.getId());
        if (entity == null) {
            throw new BusinessException("分组不存在");
        }

        // 如果修改名称，检查是否与其他分组冲突
        if (!entity.getName().equals(dto.getName())) {
            LambdaQueryWrapper<ModelGroup> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ModelGroup::getName, dto.getName());
            wrapper.ne(ModelGroup::getId, dto.getId());
            if (this.count(wrapper) > 0) {
                throw new BusinessException("分组名称已存在");
            }
        }

        BeanUtils.copyProperties(dto, entity);
        return this.updateById(entity);
    }

    @Override
    public ModelGroupVo getModelGroupById(Long id) {
        ModelGroup entity = this.getById(id);
        if (entity == null) {
            throw new BusinessException("分组不存在");
        }
        return convertToVo(entity);
    }

    @Override
    public List<ModelGroupVo> getModelGroupList(ModelGroupQo qo, int pageNum, int pageSize) {
        Page<ModelGroup> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ModelGroup> wrapper = buildQueryWrapper(qo);
        wrapper.orderByDesc(ModelGroup::getId);

        Page<ModelGroup> resultPage = this.page(page, wrapper);
        return resultPage.getRecords().stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    @Override
    public long countModelGroups(ModelGroupQo qo) {
        LambdaQueryWrapper<ModelGroup> wrapper = buildQueryWrapper(qo);
        return this.count(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteModelGroup(Long id) {
        ModelGroup entity = this.getById(id);
        if (entity == null) {
            throw new BusinessException("分组不存在");
        }
        return this.removeById(id);
    }

    private LambdaQueryWrapper<ModelGroup> buildQueryWrapper(ModelGroupQo qo) {
        LambdaQueryWrapper<ModelGroup> wrapper = new LambdaQueryWrapper<>();

        if (qo.getId() != null) {
            wrapper.eq(ModelGroup::getId, qo.getId());
        }
        if (StringUtils.hasText(qo.getName())) {
            wrapper.like(ModelGroup::getName, qo.getName());
        }

        return wrapper;
    }

    @Override
    public List<String> getAllGroupNames() {
        LambdaQueryWrapper<ModelGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(ModelGroup::getName).orderByAsc(ModelGroup::getName);
        return this.list(wrapper).stream()
                .map(ModelGroup::getName)
                .collect(Collectors.toList());
    }

    private ModelGroupVo convertToVo(ModelGroup entity) {
        ModelGroupVo vo = new ModelGroupVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
