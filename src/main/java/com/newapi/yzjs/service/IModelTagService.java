package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.ModelTag;
import com.newapi.yzjs.entity.dto.ModelTagDto;
import com.newapi.yzjs.entity.qo.ModelTagQo;
import com.newapi.yzjs.entity.vo.ModelTagVo;

import java.util.List;

public interface IModelTagService extends IService<ModelTag> {
    boolean createModelTag(ModelTagDto dto);
    boolean updateModelTag(ModelTagDto dto);
    ModelTagVo getModelTagById(Long id);
    List<ModelTagVo> getModelTagList(ModelTagQo qo, int pageNum, int pageSize);
    long countModelTags(ModelTagQo qo);
    boolean deleteModelTag(Long id);
    List<String> getAllTagNames();
}
