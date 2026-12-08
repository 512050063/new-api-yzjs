-- 价格来源管理（F3）
CREATE TABLE IF NOT EXISTS `price_source` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(64) NOT NULL COMMENT '来源名称',
  `type` varchar(16) NOT NULL COMMENT 'preset/channel/custom',
  `base_url` varchar(512) DEFAULT NULL COMMENT 'API 基础地址',
  `endpoint_type` varchar(32) NOT NULL DEFAULT 'pricing' COMMENT 'pricing/ratio_config/openrouter/custom',
  `enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  `channel_id` bigint(20) DEFAULT NULL COMMENT '关联渠道ID（type=channel 时）',
  `extra_config` text DEFAULT NULL COMMENT '扩展配置JSON',
  `created_at` bigint(20) DEFAULT NULL,
  `updated_at` bigint(20) DEFAULT NULL,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name_deleted` (`name`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='价格来源';

-- 价格同步任务记录（F1）
CREATE TABLE IF NOT EXISTS `price_sync_task` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `operator_id` bigint(20) DEFAULT NULL COMMENT '操作人ID',
  `status` varchar(16) NOT NULL DEFAULT 'preview' COMMENT 'preview/applied/discarded',
  `source_count` int(11) NOT NULL DEFAULT 0 COMMENT '来源数量',
  `model_count` int(11) NOT NULL DEFAULT 0 COMMENT '模型数量',
  `details_json` longtext DEFAULT NULL COMMENT '同步明细JSON',
  `created_at` bigint(20) DEFAULT NULL,
  `finished_at` bigint(20) DEFAULT NULL,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='价格同步任务';
