package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.entity.PriceSource;
import com.newapi.yzjs.entity.dto.PriceSourceDto;
import com.newapi.yzjs.entity.vo.PriceSourceVo;
import com.newapi.yzjs.mapper.PriceSourceMapper;
import com.newapi.yzjs.service.IPriceSourceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PriceSourceServiceImpl extends ServiceImpl<PriceSourceMapper, PriceSource>
        implements IPriceSourceService {

    private static final List<String> VALID_TYPES = List.of("preset", "channel", "custom");
    private static final List<String> VALID_ENDPOINTS = List.of("pricing", "ratio_config", "openrouter", "custom");

    @Override
    public List<PriceSourceVo> listAll() {
        return this.list(new LambdaQueryWrapper<PriceSource>()
                        .eq(PriceSource::getDeleted, 0)
                        .orderByDesc(PriceSource::getId))
                .stream().map(this::toVo).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PriceSourceVo create(PriceSourceDto dto) {
        validate(dto);
        PriceSource entity = new PriceSource();
        BeanUtils.copyProperties(dto, entity, "id");
        entity.setDeleted(0);
        if (entity.getEnabled() == null) entity.setEnabled(1);
        this.save(entity);
        return toVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PriceSourceVo update(PriceSourceDto dto) {
        if (dto.getId() == null) throw new BusinessException("ID不能为空");
        validate(dto);
        PriceSource entity = this.getById(dto.getId());
        if (entity == null || entity.getDeleted() == 1) throw new BusinessException("来源不存在");
        BeanUtils.copyProperties(dto, entity, "id", "createdAt", "updatedAt", "deleted");
        this.updateById(entity);
        return toVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        PriceSource entity = this.getById(id);
        if (entity == null) throw new BusinessException("来源不存在");
        entity.setDeleted(1);
        this.updateById(entity);
    }

    @Override
    public List<PriceSource> listEnabled() {
        return this.list(new LambdaQueryWrapper<PriceSource>()
                .eq(PriceSource::getDeleted, 0)
                .eq(PriceSource::getEnabled, 1));
    }

    private void validate(PriceSourceDto dto) {
        if (!StringUtils.hasText(dto.getName())) throw new BusinessException("来源名称不能为空");
        if (dto.getType() == null || !VALID_TYPES.contains(dto.getType()))
            throw new BusinessException("来源类型无效，可选：preset/channel/custom");
        if (dto.getEndpointType() == null || !VALID_ENDPOINTS.contains(dto.getEndpointType()))
            throw new BusinessException("端点类型无效，可选：pricing/ratio_config/openrouter/custom");
        if (!"channel".equals(dto.getType()) && !StringUtils.hasText(dto.getBaseUrl()))
            throw new BusinessException("API地址不能为空");
    }

    private PriceSourceVo toVo(PriceSource e) {
        return PriceSourceVo.builder()
                .id(e.getId()).name(e.getName()).type(e.getType())
                .baseUrl(e.getBaseUrl()).endpointType(e.getEndpointType())
                .enabled(e.getEnabled()).channelId(e.getChannelId())
                .extraConfig(e.getExtraConfig()).build();
    }
}
