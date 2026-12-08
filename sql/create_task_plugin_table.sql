-- F7 通用任务插件注册表
CREATE TABLE IF NOT EXISTS `task_plugin` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `plugin_key` varchar(64) NOT NULL COMMENT '插件标识（用于 /v1/tasks/{pluginKey}）',
  `name` varchar(128) NOT NULL COMMENT '插件名称',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `models` text DEFAULT NULL COMMENT '支持的模型列表（逗号分隔）',
  `usage_fields` text DEFAULT NULL COMMENT '用量字段定义JSON',
  `billing_expr` varchar(500) DEFAULT NULL COMMENT '计费表达式',
  `status_endpoint` varchar(512) DEFAULT NULL COMMENT '状态查询接口路径',
  `enabled` tinyint(1) NOT NULL DEFAULT 1,
  `version` varchar(32) DEFAULT '1.0',
  `created_at` bigint(20) DEFAULT NULL,
  `updated_at` bigint(20) DEFAULT NULL,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_plugin_key_deleted` (`plugin_key`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务插件注册表';
