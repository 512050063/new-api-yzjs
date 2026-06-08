package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.Option;
import com.newapi.yzjs.entity.dto.OptionDto;
import com.newapi.yzjs.entity.qo.OptionQo;
import com.newapi.yzjs.entity.vo.OptionVo;

import java.util.List;
import java.util.Map;

public interface IOptionService extends IService<Option> {

    List<OptionVo> getAllOptions();

    Map<String, String> getOptionMap();

    OptionVo getOptionByKey(String key);

    String getOptionValue(String key);

    String getOptionValue(String key, String defaultValue);

    boolean updateOption(String key, String value);

    boolean updateOption(OptionDto dto);

    boolean updateOptions(Map<String, String> options);

    boolean deleteOption(String key);

    List<OptionVo> searchOptions(OptionQo qo);

    void validateOption(String key, String value);

    Map<String, Object> buildCompletionRatioMeta(Map<String, String> options);
}
