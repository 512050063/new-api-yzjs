package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.PriceSource;
import com.newapi.yzjs.entity.dto.PriceSourceDto;
import com.newapi.yzjs.entity.vo.PriceSourceVo;

import java.util.List;

public interface IPriceSourceService extends IService<PriceSource> {

    List<PriceSourceVo> listAll();

    PriceSourceVo create(PriceSourceDto dto);

    PriceSourceVo update(PriceSourceDto dto);

    void delete(Long id);

    List<PriceSource> listEnabled();
}
