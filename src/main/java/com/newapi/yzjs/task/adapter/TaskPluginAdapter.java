package com.newapi.yzjs.task.adapter;

import com.newapi.yzjs.entity.TaskPlugin;

import java.util.Map;

/**
 * 私有任务型上游的适配器。
 * 账号与密钥统一从插件绑定的渠道读取，不在插件里单独维护。
 */
public interface TaskPluginAdapter {

    String adapterType();

    TaskCreateResult create(TaskPlugin plugin, Map<String, Object> request);

    Map<String, Object> status(TaskPlugin plugin, String taskId);
}
