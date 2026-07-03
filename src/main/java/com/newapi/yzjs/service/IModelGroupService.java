package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.ModelGroup;
import com.newapi.yzjs.entity.dto.ModelGroupDto;
import com.newapi.yzjs.entity.qo.ModelGroupQo;
import com.newapi.yzjs.entity.vo.ModelGroupVo;

import java.util.List;

public interface IModelGroupService extends IService<ModelGroup> {
    boolean createModelGroup(ModelGroupDto dto);
    boolean updateModelGroup(ModelGroupDto dto);
    ModelGroupVo getModelGroupById(Long id);
    List<ModelGroupVo> getModelGroupList(ModelGroupQo qo, int pageNum, int pageSize);
    long countModelGroups(ModelGroupQo qo);
    boolean deleteModelGroup(Long id);
    List<String> getAllGroupNames();
}
