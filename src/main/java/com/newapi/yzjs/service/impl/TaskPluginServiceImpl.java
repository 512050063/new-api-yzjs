package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.entity.TaskPlugin;
import com.newapi.yzjs.mapper.TaskPluginMapper;
import com.newapi.yzjs.service.ITaskPluginService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Service
public class TaskPluginServiceImpl implements ITaskPluginService {

    private final TaskPluginMapper mapper;

    public TaskPluginServiceImpl(TaskPluginMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public List<TaskPlugin> listAll() {
        return mapper.selectList(new LambdaQueryWrapper<TaskPlugin>()
                .eq(TaskPlugin::getDeleted, 0).orderByDesc(TaskPlugin::getId));
    }

    @Override
    public List<TaskPlugin> listEnabled() {
        return mapper.selectList(new LambdaQueryWrapper<TaskPlugin>()
                .eq(TaskPlugin::getDeleted, 0).eq(TaskPlugin::getEnabled, 1));
    }

    @Override
    public TaskPlugin getByKey(String pluginKey) {
        return mapper.selectOne(new LambdaQueryWrapper<TaskPlugin>()
                .eq(TaskPlugin::getPluginKey, pluginKey)
                .eq(TaskPlugin::getDeleted, 0)
                .eq(TaskPlugin::getEnabled, 1)
                .last("LIMIT 1"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(TaskPlugin plugin) {
        if (!StringUtils.hasText(plugin.getPluginKey()) || !StringUtils.hasText(plugin.getName())) {
            throw new BusinessException("插件标识和名称不能为空");
        }
        long now = System.currentTimeMillis() / 1000;
        if (plugin.getId() == null) {
            plugin.setCreatedAt(now);
            plugin.setDeleted(0);
            if (plugin.getEnabled() == null) plugin.setEnabled(1);
            if (plugin.getVersion() == null) plugin.setVersion("1.0");
            mapper.insert(plugin);
        } else {
            plugin.setUpdatedAt(now);
            mapper.updateById(plugin);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        mapper.update(null, new LambdaUpdateWrapper<TaskPlugin>()
                .eq(TaskPlugin::getId, id).set(TaskPlugin::getDeleted, 1));
    }
}
