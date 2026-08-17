-- 1. 给tiered_pricing表添加转发策略字段
ALTER TABLE `tiered_pricing` ADD COLUMN IF NOT EXISTS `forward_strategy` varchar(32) DEFAULT 'smart' COMMENT '转发策略: cost_first-成本优先, latency_first-延迟优先, smart-智能加权(默认)' AFTER `channel_id`;

-- 2. 渠道策略统计表
CREATE TABLE IF NOT EXISTS `strategy_statistics` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `model_id` varchar(128) NOT NULL COMMENT '模型ID/模型名称',
  `strategy_enum` varchar(32) NOT NULL COMMENT '策略枚举: cost_first/latency_first/smart',
  `priority_order` int(11) NOT NULL COMMENT '优先级序号, 从1开始越小越优先',
  `channel_id` bigint(20) NOT NULL COMMENT '渠道ID',
  `avg_latency` bigint(20) DEFAULT 0 COMMENT '平均响应耗时(ms)',
  `channel_cost` decimal(10,4) DEFAULT 0.0000 COMMENT '渠道成本分值, 分值越高成本越低(0~1)',
  `call_count` bigint(20) DEFAULT 0 COMMENT '统计周期内调用次数',
  `created_at` datetime DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_model_strategy` (`model_id`, `strategy_enum`, `priority_order`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '渠道策略统计表' ROW_FORMAT = DYNAMIC;
