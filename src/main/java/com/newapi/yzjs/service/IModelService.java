package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.Model;
import com.newapi.yzjs.entity.dto.ModelDto;
import com.newapi.yzjs.entity.qo.ModelQo;
import com.newapi.yzjs.entity.vo.ModelVo;

import java.util.List;

public interface IModelService extends IService<Model> {

    /**
     * 创建模型
     *
     * @param modelDto 模型信息
     * @return 创建是否成功
     */
    boolean createModel(ModelDto modelDto);

    /**
     * 更新模型
     *
     * @param modelDto 模型信息
     * @return 更新是否成功
     */
    boolean updateModel(ModelDto modelDto);

    /**
     * 根据ID获取模型
     *
     * @param id 模型ID
     * @return 模型信息
     */
    ModelVo getModelById(Long id);

    /**
     * 分页查询模型列表
     *
     * @param modelQo  查询条件
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 模型列表
     */
    List<ModelVo> getModelList(ModelQo modelQo, int pageNum, int pageSize);

    /**
     * 统计模型数量
     *
     * @param modelQo 查询条件
     * @return 模型数量
     */
    long countModels(ModelQo modelQo);

    /**
     * 删除模型
     *
     * @param id 模型ID
     * @return 是否成功
     */
    boolean deleteModel(Long id);
}
