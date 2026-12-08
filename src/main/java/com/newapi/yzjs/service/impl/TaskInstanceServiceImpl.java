package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newapi.yzjs.entity.TaskInstance;
import com.newapi.yzjs.mapper.TaskInstanceMapper;
import com.newapi.yzjs.service.ITaskInstanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskInstanceServiceImpl implements ITaskInstanceService {

    private final TaskInstanceMapper mapper;

    @Override
    public TaskInstance create(TaskInstance instance) {
        Date now = new Date();
        instance.setCreatedAt(now);
        instance.setUpdatedAt(now);
        mapper.insert(instance);
        return instance;
    }

    @Override
    public TaskInstance getByPluginAndTask(String pluginKey, String taskId) {
        LambdaQueryWrapper<TaskInstance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TaskInstance::getPluginKey, pluginKey)
                .eq(TaskInstance::getTaskId, taskId)
                .last("LIMIT 1");
        return mapper.selectOne(wrapper);
    }

    @Override
    public List<TaskInstance> listPendingSettlement() {
        LambdaQueryWrapper<TaskInstance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TaskInstance::getSettled, false)
                .eq(TaskInstance::getIsFinal, true)
                .last("LIMIT 200");
        return mapper.selectList(wrapper);
    }

    @Override
    public boolean updateById(TaskInstance instance) {
        instance.setUpdatedAt(new Date());
        return mapper.updateById(instance) > 0;
    }
}
