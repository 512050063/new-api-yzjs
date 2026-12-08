package com.newapi.yzjs.service;

import com.newapi.yzjs.entity.TaskInstance;

import java.util.List;

public interface ITaskInstanceService {

    TaskInstance create(TaskInstance instance);

    TaskInstance getByPluginAndTask(String pluginKey, String taskId);

    List<TaskInstance> listPendingSettlement();

    boolean updateById(TaskInstance instance);
}
