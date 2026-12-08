-- F7 任务插件适配器扩展
-- 元启 / 看海属于私有任务型 API，需要指定适配器类型，并复用渠道管理中的账号与密钥。
-- 执行前请备份 task_plugin 表；本脚本可重复执行前请先检查列是否已存在。

ALTER TABLE `task_plugin`
  ADD COLUMN `adapter_type` varchar(64) DEFAULT NULL COMMENT '适配器类型：yuanqi_media / kanhai_video' AFTER `status_endpoint`,
  ADD COLUMN `channel_id` bigint(20) DEFAULT NULL COMMENT '复用渠道ID，base_url 与 key 从 channels 读取' AFTER `adapter_type`,
  ADD COLUMN `create_endpoint` varchar(512) DEFAULT NULL COMMENT '创建任务接口路径，相对于渠道 base_url' AFTER `channel_id`,
  ADD COLUMN `extra_config` text DEFAULT NULL COMMENT '扩展配置JSON（notify_url 等）' AFTER `create_endpoint`;
