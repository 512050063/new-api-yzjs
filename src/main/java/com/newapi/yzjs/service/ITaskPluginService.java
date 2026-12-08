package com.newapi.yzjs.service;

import com.newapi.yzjs.entity.TaskPlugin;

import java.util.List;

public interface ITaskPluginService {

    List<TaskPlugin> listAll();

    List<TaskPlugin> listEnabled();

    TaskPlugin getByKey(String pluginKey);

    void save(TaskPlugin plugin);

    void delete(Long id);
}
