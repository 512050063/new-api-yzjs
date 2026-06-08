package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.entity.Option;
import com.newapi.yzjs.entity.dto.OptionDto;
import com.newapi.yzjs.entity.qo.OptionQo;
import com.newapi.yzjs.entity.vo.OptionVo;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.mapper.OptionMapper;
import com.newapi.yzjs.service.IOptionService;
import com.newapi.util.OptionValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OptionServiceImpl extends ServiceImpl<OptionMapper, Option> implements IOptionService {

    private final OptionValidator optionValidator;

    public OptionServiceImpl(OptionValidator optionValidator) {
        this.optionValidator = optionValidator;
    }

    @Override
    public List<OptionVo> getAllOptions() {
        List<Option> options = this.list();
        return options.stream().map(this::convertToVo).collect(Collectors.toList());
    }

    @Override
    public Map<String, String> getOptionMap() {
        List<Option> options = this.list();
        Map<String, String> optionMap = new HashMap<>();
        for (Option option : options) {
            optionMap.put(option.getKey(), option.getValue());
        }
        return optionMap;
    }

    @Override
    public OptionVo getOptionByKey(String key) {
        LambdaQueryWrapper<Option> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Option::getKey, key);
        Option option = this.getOne(wrapper);
        return option != null ? convertToVo(option) : null;
    }

    @Override
    public String getOptionValue(String key) {
        OptionVo vo = getOptionByKey(key);
        return vo != null ? vo.getValue() : null;
    }

    @Override
    public String getOptionValue(String key, String defaultValue) {
        String value = getOptionValue(key);
        return value != null ? value : defaultValue;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOption(String key, String value) {
        if (!StringUtils.hasText(key)) {
            throw new BusinessException("配置键不能为空");
        }
        
        validateOption(key, value);
        
        LambdaQueryWrapper<Option> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Option::getKey, key);
        Option option = this.getOne(wrapper);
        
        if (option == null) {
            option = new Option();
            option.setKey(key);
            option.setValue(value);
            return this.save(option);
        } else {
            option.setValue(value);
            return this.updateById(option);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOption(OptionDto dto) {
        return updateOption(dto.getKey(), dto.getValue());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOptions(Map<String, String> options) {
        if (options == null || options.isEmpty()) {
            return true;
        }
        
        for (Map.Entry<String, String> entry : options.entrySet()) {
            updateOption(entry.getKey(), entry.getValue());
        }
        
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteOption(String key) {
        LambdaQueryWrapper<Option> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Option::getKey, key);
        return this.remove(wrapper);
    }

    @Override
    public List<OptionVo> searchOptions(OptionQo qo) {
        LambdaQueryWrapper<Option> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(qo.getKey())) {
            wrapper.like(Option::getKey, qo.getKey());
        }
        if (StringUtils.hasText(qo.getValue())) {
            wrapper.like(Option::getValue, qo.getValue());
        }
        
        wrapper.orderByAsc(Option::getKey);
        
        List<Option> options = this.list(wrapper);
        return options.stream().map(this::convertToVo).collect(Collectors.toList());
    }

    @Override
    public void validateOption(String key, String value) {
        optionValidator.validateOption(key, value);
    }

    @Override
    public Map<String, Object> buildCompletionRatioMeta(Map<String, String> options) {
        return optionValidator.buildCompletionRatioMeta(options);
    }

    private OptionVo convertToVo(Option option) {
        OptionVo vo = new OptionVo();
        BeanUtils.copyProperties(option, vo);
        return vo;
    }
}
