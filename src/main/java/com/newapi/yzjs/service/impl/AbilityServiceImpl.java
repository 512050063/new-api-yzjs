
package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.entity.Ability;
import com.newapi.yzjs.entity.dto.AbilityDto;
import com.newapi.yzjs.entity.qo.AbilityQo;
import com.newapi.yzjs.entity.vo.AbilityVo;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.mapper.AbilityMapper;
import com.newapi.yzjs.service.IAbilityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AbilityServiceImpl extends ServiceImpl<AbilityMapper, Ability> implements IAbilityService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AbilityVo createAbility(AbilityDto abilityDto) {
        if (!StringUtils.hasText(abilityDto.getGroup()) || !StringUtils.hasText(abilityDto.getModel()) || abilityDto.getChannelId() == null) {
            throw new BusinessException("组、模型和渠道ID不能为空");
        }

        Ability ability = new Ability();
        BeanUtils.copyProperties(abilityDto, ability);

        if (ability.getEnabled() == null) {
            ability.setEnabled(false);
        }
        if (ability.getPriority() == null) {
            ability.setPriority(0L);
        }
        if (ability.getWeight() == null) {
            ability.setWeight(0);
        }

        this.save(ability);
        return convertToVo(ability);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AbilityVo updateAbility(AbilityDto abilityDto) {
        if (!StringUtils.hasText(abilityDto.getGroup()) || !StringUtils.hasText(abilityDto.getModel()) || abilityDto.getChannelId() == null) {
            throw new BusinessException("组、模型和渠道ID不能为空");
        }

        Ability ability = getAbilityEntityById(abilityDto.getGroup(), abilityDto.getModel(), abilityDto.getChannelId());
        if (ability == null) {
            throw new BusinessException("能力不存在");
        }

        BeanUtils.copyProperties(abilityDto, ability, "group", "model", "channelId");
        this.updateById(ability);

        return convertToVo(ability);
    }

    @Override
    public AbilityVo getAbilityById(String group, String model, Long channelId) {
        Ability ability = getAbilityEntityById(group, model, channelId);
        if (ability == null) {
            throw new BusinessException("能力不存在");
        }
        return convertToVo(ability);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteAbility(String group, String model, Long channelId) {
        LambdaQueryWrapper<Ability> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Ability::getGroup, group)
               .eq(Ability::getModel, model)
               .eq(Ability::getChannelId, channelId);
        return this.remove(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteAbilities(AbilityQo abilityQo) {
        LambdaQueryWrapper<Ability> wrapper = buildQueryWrapper(abilityQo);
        return this.remove(wrapper);
    }

    @Override
    public List<AbilityVo> getAbilityList(AbilityQo abilityQo, int pageNum, int pageSize) {
        Page<Ability> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Ability> wrapper = buildQueryWrapper(abilityQo);
        wrapper.orderByDesc(Ability::getPriority).orderByDesc(Ability::getChannelId);

        Page<Ability> resultPage = this.page(page, wrapper);
        return resultPage.getRecords().stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    @Override
    public long countAbilities(AbilityQo abilityQo) {
        LambdaQueryWrapper<Ability> wrapper = buildQueryWrapper(abilityQo);
        return this.count(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateAbilityEnabled(String group, String model, Long channelId, Boolean enabled) {
        Ability ability = getAbilityEntityById(group, model, channelId);
        if (ability == null) {
            throw new BusinessException("能力不存在");
        }
        ability.setEnabled(enabled);
        return this.updateById(ability);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateAbilityEnabled(AbilityQo abilityQo, Boolean enabled) {
        LambdaQueryWrapper<Ability> wrapper = buildQueryWrapper(abilityQo);
        List<Ability> abilities = this.list(wrapper);
        for (Ability ability : abilities) {
            ability.setEnabled(enabled);
        }
        return this.updateBatchById(abilities);
    }

    @Override
    public List<Ability> getEnabledAbilities() {
        LambdaQueryWrapper<Ability> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Ability::getEnabled, true);
        wrapper.orderByDesc(Ability::getPriority);
        return this.list(wrapper);
    }

    @Override
    public List<Ability> getAbilitiesByModel(String model) {
        if (!StringUtils.hasText(model)) {
            return List.of();
        }
        LambdaQueryWrapper<Ability> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Ability::getEnabled, true);
        wrapper.eq(Ability::getModel, model);
        wrapper.orderByDesc(Ability::getPriority);
        return this.list(wrapper);
    }

    @Override
    public List<Ability> getAbilitiesByGroup(String group) {
        if (!StringUtils.hasText(group)) {
            return List.of();
        }
        LambdaQueryWrapper<Ability> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Ability::getEnabled, true);
        wrapper.eq(Ability::getGroup, group);
        wrapper.orderByDesc(Ability::getPriority);
        return this.list(wrapper);
    }

    @Override
    public List<Ability> getAbilitiesByChannelId(Long channelId) {
        if (channelId == null) {
            return List.of();
        }
        LambdaQueryWrapper<Ability> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Ability::getChannelId, channelId);
        wrapper.orderByDesc(Ability::getPriority);
        return this.list(wrapper);
    }

    @Override
    public List<Ability> getAbilitiesByGroupAndModel(String group, String model) {
        if (!StringUtils.hasText(group) || !StringUtils.hasText(model)) {
            return List.of();
        }
        LambdaQueryWrapper<Ability> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Ability::getEnabled, true);
        wrapper.eq(Ability::getGroup, group);
        wrapper.eq(Ability::getModel, model);
        wrapper.orderByDesc(Ability::getPriority);
        return this.list(wrapper);
    }

    @Override
    public List<Ability> getAbilitiesByTag(String tag) {
        if (!StringUtils.hasText(tag)) {
            return List.of();
        }
        LambdaQueryWrapper<Ability> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Ability::getEnabled, true);
        wrapper.eq(Ability::getTag, tag);
        wrapper.orderByDesc(Ability::getPriority);
        return this.list(wrapper);
    }

    @Override
    public List<AbilityVo> searchAbilities(String keyword, String group, String model, Boolean enabled) {
        LambdaQueryWrapper<Ability> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(group)) {
            wrapper.eq(Ability::getGroup, group);
        }
        if (StringUtils.hasText(model)) {
            wrapper.eq(Ability::getModel, model);
        }
        if (enabled != null) {
            wrapper.eq(Ability::getEnabled, enabled);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Ability::getGroup, keyword)
                           .or()
                           .like(Ability::getModel, keyword)
                           .or()
                           .like(Ability::getTag, keyword));
        }
        
        wrapper.orderByDesc(Ability::getPriority);
        List<Ability> abilities = this.list(wrapper);
        return abilities.stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getModels(int offset, int limit) {
        return baseMapper.selectDistinctModels(offset, limit);
    }

    @Override
    public long countModels() {
        return baseMapper.countDistinctModels();
    }

    @Override
    public List<String> getGroups(int offset, int limit) {
        return baseMapper.selectDistinctGroups(offset, limit);
    }

    @Override
    public long countGroups() {
        return baseMapper.countDistinctGroups();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchSetTag(AbilityQo abilityQo, String tag) {
        LambdaQueryWrapper<Ability> wrapper = buildQueryWrapper(abilityQo);
        List<Ability> abilities = this.list(wrapper);
        for (Ability ability : abilities) {
            ability.setTag(tag);
        }
        return this.updateBatchById(abilities);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchSetPriority(AbilityQo abilityQo, Long priority) {
        LambdaQueryWrapper<Ability> wrapper = buildQueryWrapper(abilityQo);
        List<Ability> abilities = this.list(wrapper);
        for (Ability ability : abilities) {
            ability.setPriority(priority);
        }
        return this.updateBatchById(abilities);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchSetWeight(AbilityQo abilityQo, Integer weight) {
        LambdaQueryWrapper<Ability> wrapper = buildQueryWrapper(abilityQo);
        List<Ability> abilities = this.list(wrapper);
        for (Ability ability : abilities) {
            ability.setWeight(weight);
        }
        return this.updateBatchById(abilities);
    }

    private Ability getAbilityEntityById(String group, String model, Long channelId) {
        LambdaQueryWrapper<Ability> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Ability::getGroup, group)
               .eq(Ability::getModel, model)
               .eq(Ability::getChannelId, channelId);
        return this.getOne(wrapper);
    }

    private LambdaQueryWrapper<Ability> buildQueryWrapper(AbilityQo abilityQo) {
        LambdaQueryWrapper<Ability> wrapper = new LambdaQueryWrapper<>();

        if (abilityQo != null) {
            if (StringUtils.hasText(abilityQo.getGroup())) {
                wrapper.eq(Ability::getGroup, abilityQo.getGroup());
            }
            if (StringUtils.hasText(abilityQo.getModel())) {
                wrapper.eq(Ability::getModel, abilityQo.getModel());
            }
            if (abilityQo.getChannelId() != null) {
                wrapper.eq(Ability::getChannelId, abilityQo.getChannelId());
            }
            if (abilityQo.getEnabled() != null) {
                wrapper.eq(Ability::getEnabled, abilityQo.getEnabled());
            }
            if (StringUtils.hasText(abilityQo.getTag())) {
                wrapper.eq(Ability::getTag, abilityQo.getTag());
            }
        }

        return wrapper;
    }

    private AbilityVo convertToVo(Ability ability) {
        AbilityVo vo = new AbilityVo();
        BeanUtils.copyProperties(ability, vo);
        return vo;
    }

    @Override
    public List<String> getEnabledModelsByGroup(String group) {
        if (!StringUtils.hasText(group)) {
            return List.of();
        }
        return baseMapper.selectEnabledModelsByGroup(group);
    }
}

