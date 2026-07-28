SET NAMES utf8;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for tiered_pricing
-- ----------------------------
DROP TABLE IF EXISTS `tiered_pricing`;
CREATE TABLE `tiered_pricing` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `model_name` varchar(128) CHARACTER SET utf8 NOT NULL COMMENT '模型名称',
  `model_id` varchar(128) CHARACTER SET utf8 NOT NULL COMMENT '模型唯一ID',
  `model_category` varchar(32) CHARACTER SET utf8 DEFAULT NULL COMMENT '模型品类: text/voice/vision/embedding',
  `model_version` varchar(64) CHARACTER SET utf8 DEFAULT NULL COMMENT '模型版本',
  `business_scenario` varchar(255) CHARACTER SET utf8 DEFAULT NULL COMMENT '适用业务场景',
  `supplier_name` varchar(128) CHARACTER SET utf8 DEFAULT NULL COMMENT '供应商名称',
  `pricing_status` tinyint(1) DEFAULT 1 COMMENT '定价状态: 0-停用, 1-启用',
  `pricing_mode` varchar(32) CHARACTER SET utf8 DEFAULT 'tiered' COMMENT '定价模式: single-单一单价, tiered-阶梯定价, per_call-按次收费',
  `per_call_price` decimal(18,6) DEFAULT NULL COMMENT '按次单价(元/次)',
  `effective_time` datetime DEFAULT NULL COMMENT '生效时间',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  `remark` text CHARACTER SET utf8 COMMENT '备注',
  `created_at` datetime DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_model_name` (`model_name`),
  KEY `idx_model_category` (`model_category`),
  KEY `idx_pricing_status` (`pricing_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='阶梯定价主表';

-- ----------------------------
-- Table structure for tiered_pricing_tier
-- ----------------------------
DROP TABLE IF EXISTS `tiered_pricing_tier`;
CREATE TABLE `tiered_pricing_tier` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `pricing_id` bigint(20) NOT NULL COMMENT '主表ID',
  `tier_type` varchar(32) CHARACTER SET utf8 NOT NULL COMMENT '阶梯类型: text_input/text_output/video_input/voice_output/image_output/video_output/embedding_input/embedding_output',
  `min_tokens` bigint(20) DEFAULT 0 COMMENT '区间下限Token数',
  `max_tokens` bigint(20) DEFAULT -1 COMMENT '区间上限Token数, -1表示无上限',
  `unit_price` decimal(18,6) DEFAULT 0.000000 COMMENT '单价 元/千Token',
  `is_closed` tinyint(1) DEFAULT 0 COMMENT '是否闭区间: 0-左开右闭, 1-双闭',
  `sort_order` int(11) DEFAULT 0 COMMENT '排序',
  `created_at` datetime DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_pricing_id` (`pricing_id`),
  KEY `idx_pricing_tier_type` (`pricing_id`, `tier_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='阶梯区间明细表';

-- ----------------------------
-- Table structure for tiered_pricing_resolution
-- ----------------------------
DROP TABLE IF EXISTS `tiered_pricing_resolution`;
CREATE TABLE `tiered_pricing_resolution` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `pricing_id` bigint(20) NOT NULL COMMENT '主表ID',
  `resolution_type` varchar(32) CHARACTER SET utf8 NOT NULL COMMENT '类型: image_output/video_input/video_output',
  `tier_name` varchar(64) CHARACTER SET utf8 DEFAULT NULL COMMENT '档位名称, 如 512*512, 1024*1024, 2K, 4K',
  `width` int(11) DEFAULT 0 COMMENT '宽度像素',
  `height` int(11) DEFAULT 0 COMMENT '高度像素',
  `price_multiplier` decimal(10,4) DEFAULT 1.0000 COMMENT '溢价系数',
  `fixed_price` decimal(18,6) DEFAULT NULL COMMENT '固定单价, 可选',
  `sort_order` int(11) DEFAULT 0 COMMENT '排序',
  `created_at` datetime DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_pricing_id` (`pricing_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='分辨率档位表';

-- ----------------------------
-- Table structure for tiered_pricing_duration
-- ----------------------------
DROP TABLE IF EXISTS `tiered_pricing_duration`;
CREATE TABLE `tiered_pricing_duration` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `pricing_id` bigint(20) NOT NULL COMMENT '主表ID',
  `duration_type` varchar(32) CHARACTER SET utf8 NOT NULL COMMENT '类型: video_input/video_output',
  `min_seconds` int(11) DEFAULT 0 COMMENT '最小时长秒',
  `max_seconds` int(11) DEFAULT -1 COMMENT '最大时长秒, -1表示无上限',
  `price_multiplier` decimal(10,4) DEFAULT 1.0000 COMMENT '溢价系数',
  `sort_order` int(11) DEFAULT 0 COMMENT '排序',
  `created_at` datetime DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_pricing_id` (`pricing_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='视频时长档位表';

-- ----------------------------
-- Table structure for tiered_pricing_history
-- ----------------------------
DROP TABLE IF EXISTS `tiered_pricing_history`;
CREATE TABLE `tiered_pricing_history` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `pricing_id` bigint(20) NOT NULL COMMENT '主表ID',
  `version` varchar(32) CHARACTER SET utf8 NOT NULL COMMENT '版本号',
  `snapshot_data` text CHARACTER SET utf8 COMMENT '快照数据JSON',
  `change_summary` varchar(255) CHARACTER SET utf8 DEFAULT NULL COMMENT '修改摘要',
  `operator_id` bigint(20) DEFAULT NULL COMMENT '操作人ID',
  `created_at` datetime DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_pricing_id` (`pricing_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='定价历史版本表';

SET FOREIGN_KEY_CHECKS = 1;
