/*
 Navicat Premium Dump SQL

 Source Server         : YOUR_DB_HOST
 Source Server Type    : MySQL
 Source Server Version : 50744 (5.7.44-log)
 Source Host           : YOUR_DB_HOST:3306
 Source Schema         : newapi1

 Target Server Type    : MySQL
 Target Server Version : 50744 (5.7.44-log)
 File Encoding         : 65001

 Date: 07/08/2026 15:16:34
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for abilities
-- ----------------------------
DROP TABLE IF EXISTS `abilities`;
CREATE TABLE `abilities`  (
  `group` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `model` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `channel_id` bigint(20) NOT NULL,
  `enabled` tinyint(1) NULL DEFAULT NULL,
  `priority` bigint(20) NULL DEFAULT 0,
  `weight` bigint(20) NULL DEFAULT 0,
  `tag` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for channels
-- ----------------------------
DROP TABLE IF EXISTS `channels`;
CREATE TABLE `channels`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `type` bigint(20) NULL DEFAULT 0 COMMENT '渠道类型',
  `key` text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '密钥',
  `open_ai_organization` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT 'OpenAI组织ID',
  `test_model` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '测试模型',
  `status` bigint(20) NULL DEFAULT 1 COMMENT '状态',
  `name` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '渠道名称',
  `weight` bigint(20) NULL DEFAULT 0 COMMENT '权重',
  `created_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `test_time` datetime NULL DEFAULT NULL COMMENT '测试时间',
  `response_time` bigint(20) NULL DEFAULT NULL COMMENT '响应时间',
  `base_url` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '基础URL',
  `other` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '其他信息',
  `balance` decimal(10, 0) NULL DEFAULT NULL,
  `balance_updated_time` datetime NULL DEFAULT NULL,
  `models` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '支持的模型',
  `group` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT 'default' COMMENT '渠道组',
  `used_quota` bigint(20) NULL DEFAULT 0,
  `model_mapping` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '模型映射',
  `status_code_mapping` varchar(1024) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '状态码映射',
  `priority` bigint(20) NULL DEFAULT 0 COMMENT '优先级',
  `auto_ban` bigint(20) NULL DEFAULT 1 COMMENT '自动禁用',
  `other_info` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '其他信息JSON',
  `tag` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `setting` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '渠道设置',
  `param_override` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '参数覆盖',
  `header_override` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '请求头覆盖',
  `remark` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '备注',
  `channel_info` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '渠道信息JSON',
  `settings` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '渠道其他设置',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` bit(1) NULL DEFAULT b'0',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for checkins
-- ----------------------------
DROP TABLE IF EXISTS `checkins`;
CREATE TABLE `checkins`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `checkin_date` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `quota_awarded` bigint(20) NOT NULL,
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for custom_oauth_providers
-- ----------------------------
DROP TABLE IF EXISTS `custom_oauth_providers`;
CREATE TABLE `custom_oauth_providers`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `slug` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `icon` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `enabled` tinyint(1) NULL DEFAULT 0,
  `client_id` varchar(256) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `client_secret` varchar(512) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `authorization_endpoint` varchar(512) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `token_endpoint` varchar(512) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `user_info_endpoint` varchar(512) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `scopes` varchar(256) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT 'openid profile email',
  `user_id_field` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT 'sub',
  `username_field` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT 'preferred_username',
  `display_name_field` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT 'name',
  `email_field` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT 'email',
  `well_known` varchar(512) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `auth_style` bigint(20) NULL DEFAULT 0,
  `access_policy` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `access_denied_message` varchar(512) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `created_at` datetime NULL DEFAULT NULL,
  `updated_at` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for dashboard_usage_stats
-- ----------------------------
DROP TABLE IF EXISTS `dashboard_usage_stats`;
CREATE TABLE `dashboard_usage_stats`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `username` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '用户名',
  `model_name` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '模型名称',
  `stat_date` date NOT NULL COMMENT '统计日期',
  `stat_year` int(11) NULL DEFAULT NULL COMMENT '年',
  `stat_month` int(11) NULL DEFAULT NULL COMMENT '月',
  `stat_day` int(11) NULL DEFAULT NULL COMMENT '日',
  `granularity` varchar(16) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT 'day' COMMENT '聚合粒度：day',
  `request_count` bigint(20) NULL DEFAULT 0 COMMENT '请求次数',
  `quota_used` decimal(20, 8) NULL DEFAULT 0.00000000 COMMENT '消耗额度',
  `token_used` bigint(20) NULL DEFAULT 0 COMMENT 'Token总量',
  `prompt_tokens` bigint(20) NULL DEFAULT 0 COMMENT '输入Token',
  `completion_tokens` bigint(20) NULL DEFAULT 0 COMMENT '输出Token',
  `success_count` bigint(20) NULL DEFAULT 0 COMMENT '成功次数',
  `fail_count` bigint(20) NULL DEFAULT 0 COMMENT '失败次数',
  `avg_response_time` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '平均响应时间(ms)',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_model_date_gran`(`user_id`, `model_name`, `stat_date`, `granularity`) USING BTREE,
  INDEX `idx_user_date`(`user_id`, `stat_date`) USING BTREE,
  INDEX `idx_user_model`(`user_id`, `model_name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 263 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '数据看板用量统计表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for logs
-- ----------------------------
DROP TABLE IF EXISTS `logs`;
CREATE TABLE `logs`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NULL DEFAULT NULL,
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `type` bigint(20) NULL DEFAULT NULL,
  `in_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '入参',
  `content` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `username` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `token_name` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `model_name` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `quota` decimal(9, 7) NULL DEFAULT 0.0000000,
  `prompt_tokens` bigint(20) NULL DEFAULT 0,
  `completion_tokens` bigint(20) NULL DEFAULT 0,
  `cache_read_tokens` bigint(20) NULL DEFAULT 0 COMMENT '缓存读取Token',
  `use_time` bigint(20) NULL DEFAULT 0,
  `is_stream` tinyint(1) NULL DEFAULT NULL,
  `channel_id` bigint(20) NULL DEFAULT NULL,
  `channel_name` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `token_id` bigint(20) NULL DEFAULT 0,
  `group` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `ip` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `request_id` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `upstream_request_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `task_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `other` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `channel` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `task_status` varchar(2) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '0' COMMENT '任务状态0未执行，1已执行',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 831 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for menu
-- ----------------------------
DROP TABLE IF EXISTS `menu`;
CREATE TABLE `menu`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `pid` bigint(20) NULL DEFAULT 0 COMMENT '上级ID，一级菜单为0',
  `name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '菜单名称',
  `url` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '菜单URL',
  `authority` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '授权标识',
  `type` int(11) NULL DEFAULT 0 COMMENT '类型 0：菜单 1：按钮 2：接口',
  `open_style` int(11) NULL DEFAULT 0 COMMENT '打开方式 0：内部 1：外部',
  `icon` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '菜单图标',
  `sort` int(11) NULL DEFAULT 0 COMMENT '排序',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 101 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '菜单表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for midjourneys
-- ----------------------------
DROP TABLE IF EXISTS `midjourneys`;
CREATE TABLE `midjourneys`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `code` bigint(20) NULL DEFAULT NULL,
  `user_id` bigint(20) NULL DEFAULT NULL,
  `action` varchar(40) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `mj_id` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `prompt` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `prompt_en` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `description` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `state` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `submit_time` bigint(20) NULL DEFAULT NULL,
  `start_time` bigint(20) NULL DEFAULT NULL,
  `finish_time` bigint(20) NULL DEFAULT NULL,
  `image_url` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `video_url` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `video_urls` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `status` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `progress` varchar(30) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `fail_reason` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `channel_id` bigint(20) NULL DEFAULT NULL,
  `quota` bigint(20) NULL DEFAULT NULL,
  `buttons` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `properties` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for migration_history
-- ----------------------------
DROP TABLE IF EXISTS `migration_history`;
CREATE TABLE `migration_history`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `migration_type` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '迁移类型',
  `model_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '模型名称',
  `source_table` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '源表',
  `target_table` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '目标表',
  `status` int(11) NULL DEFAULT NULL COMMENT '状态：0-失败，1-成功，2-跳过',
  `error_message` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '错误信息',
  `data_hash` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '数据哈希',
  `migrated_by` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '迁移操作者',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_migration_type`(`migration_type`) USING BTREE,
  INDEX `idx_model_name`(`model_name`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_created_at`(`created_at`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 273 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '迁移历史表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for model_groups
-- ----------------------------
DROP TABLE IF EXISTS `model_groups`;
CREATE TABLE `model_groups`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '分组名称',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(1) NULL DEFAULT 0 COMMENT '删除标记 0-未删除 1-已删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_name`(`name`, `deleted`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '模型分组表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for model_suppliers
-- ----------------------------
DROP TABLE IF EXISTS `model_suppliers`;
CREATE TABLE `model_suppliers`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '供应商名称',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(1) NULL DEFAULT 0 COMMENT '删除标记 0-未删除 1-已删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_name`(`name`, `deleted`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '模型供应商表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for model_tags
-- ----------------------------
DROP TABLE IF EXISTS `model_tags`;
CREATE TABLE `model_tags`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '标签名称',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(1) NULL DEFAULT 0 COMMENT '删除标记 0-未删除 1-已删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_name`(`name`, `deleted`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '模型标签表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for models
-- ----------------------------
DROP TABLE IF EXISTS `models`;
CREATE TABLE `models`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `model_name` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `description` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `icon` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `tags` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `vendor_id` bigint(20) NULL DEFAULT NULL,
  `endpoints` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `status` bigint(20) NULL DEFAULT 1,
  `sync_official` bigint(20) NULL DEFAULT 1,
  `created_time` bigint(20) NULL DEFAULT NULL,
  `updated_time` bigint(20) NULL DEFAULT NULL,
  `deleted` bit(1) NULL DEFAULT b'0',
  `name_rule` bigint(20) NULL DEFAULT 0,
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for options
-- ----------------------------
DROP TABLE IF EXISTS `options`;
CREATE TABLE `options`  (
  `key` text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `value` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  PRIMARY KEY (`key`(100)) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for passkey_credentials
-- ----------------------------
DROP TABLE IF EXISTS `passkey_credentials`;
CREATE TABLE `passkey_credentials`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `credential_id` varchar(512) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `public_key` text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `attestation_type` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `aa_guid` varchar(512) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `sign_count` bigint(20) NULL DEFAULT 0,
  `clone_warning` tinyint(1) NULL DEFAULT NULL,
  `user_present` tinyint(1) NULL DEFAULT NULL,
  `user_verified` tinyint(1) NULL DEFAULT NULL,
  `backup_eligible` tinyint(1) NULL DEFAULT NULL,
  `backup_state` tinyint(1) NULL DEFAULT NULL,
  `transports` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `attachment` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `last_used_at` datetime NULL DEFAULT NULL,
  `created_at` datetime NULL DEFAULT NULL,
  `updated_at` datetime NULL DEFAULT NULL,
  `deleted_at` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for perf_metrics
-- ----------------------------
DROP TABLE IF EXISTS `perf_metrics`;
CREATE TABLE `perf_metrics`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `model_name` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `group` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `bucket_ts` bigint(20) NULL DEFAULT NULL,
  `request_count` bigint(20) NULL DEFAULT 0,
  `success_count` bigint(20) NULL DEFAULT 0,
  `total_latency_ms` bigint(20) NULL DEFAULT 0,
  `ttft_sum_ms` bigint(20) NULL DEFAULT 0,
  `ttft_count` bigint(20) NULL DEFAULT 0,
  `output_tokens` bigint(20) NULL DEFAULT 0,
  `generation_ms` bigint(20) NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for prefill_groups
-- ----------------------------
DROP TABLE IF EXISTS `prefill_groups`;
CREATE TABLE `prefill_groups`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `type` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `items` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `description` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `created_time` bigint(20) NULL DEFAULT NULL,
  `updated_time` bigint(20) NULL DEFAULT NULL,
  `deleted_at` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for pricing
-- ----------------------------
DROP TABLE IF EXISTS `pricing`;
CREATE TABLE `pricing`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `model_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '模型名称',
  `description` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '描述',
  `icon` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '图标地址',
  `tag_name` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '标签',
  `suppliers_name` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '供应商名称',
  `groups` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '分组信息',
  `quota_type` int(11) NULL DEFAULT NULL COMMENT '配额类型',
  `model_ratio` double NULL DEFAULT NULL COMMENT '模型倍率(输入价格/单次价格)',
  `model_price` double NULL DEFAULT NULL COMMENT '模型单价',
  `owner_by` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '归属人',
  `completion_ratio` double NULL DEFAULT NULL COMMENT '完成倍率（输出价格/M）',
  `cache_ratio` double NULL DEFAULT NULL COMMENT '缓存倍率（输出价格/M）',
  `create_cache_ratio` double NULL DEFAULT NULL COMMENT '创建缓存倍率(缓存构建价格/M)',
  `image_ratio` double NULL DEFAULT NULL COMMENT '图片倍率（输入价格/M）',
  `audio_ratio` double NULL DEFAULT NULL COMMENT '音频倍率（输入价格/M）',
  `audio_completion_ratio` double NULL DEFAULT NULL COMMENT '音频完成倍率（输出价格/M）',
  `billing_mode` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '计费模式',
  `billing_expr` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '计费表达式',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NULL DEFAULT 0 COMMENT '逻辑删除标识',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 294 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '定价表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for quota_data
-- ----------------------------
DROP TABLE IF EXISTS `quota_data`;
CREATE TABLE `quota_data`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NULL DEFAULT NULL,
  `username` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `model_name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `token_used` bigint(20) NULL DEFAULT 0,
  `count` bigint(20) NULL DEFAULT 0,
  `quota` decimal(20, 8) NULL DEFAULT 0.00000000,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 252 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for redemptions
-- ----------------------------
DROP TABLE IF EXISTS `redemptions`;
CREATE TABLE `redemptions`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NULL DEFAULT NULL,
  `key` char(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `status` bigint(20) NULL DEFAULT 1,
  `name` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `quota` bigint(20) NULL DEFAULT 100,
  `created_time` datetime NULL DEFAULT NULL,
  `redeemed_time` datetime NULL DEFAULT NULL,
  `used_user_id` bigint(20) NULL DEFAULT NULL,
  `deleted` bit(1) NULL DEFAULT b'0',
  `expired_time` datetime NULL DEFAULT NULL,
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for role
-- ----------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '角色名称',
  `remark` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '备注',
  `data_scope` int(11) NULL DEFAULT NULL COMMENT '数据范围',
  `org_id` bigint(20) NULL DEFAULT NULL COMMENT '机构ID',
  `project_id` bigint(20) NULL DEFAULT NULL COMMENT '租户ID',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '角色表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for role_menu
-- ----------------------------
DROP TABLE IF EXISTS `role_menu`;
CREATE TABLE `role_menu`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `role_id` bigint(20) NULL DEFAULT NULL COMMENT '角色ID',
  `menu_id` bigint(20) NULL DEFAULT NULL COMMENT '菜单ID',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 413 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '角色菜单关系表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for setup
-- ----------------------------
DROP TABLE IF EXISTS `setup`;
CREATE TABLE `setup`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `version` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `initialized_at` datetime NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for subscription_orders
-- ----------------------------
DROP TABLE IF EXISTS `subscription_orders`;
CREATE TABLE `subscription_orders`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NULL DEFAULT NULL,
  `plan_id` bigint(20) NULL DEFAULT NULL,
  `money` decimal(10, 0) NULL DEFAULT NULL,
  `trade_no` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `payment_method` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `payment_provider` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `status` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `create_time` bigint(20) NULL DEFAULT NULL,
  `complete_time` bigint(20) NULL DEFAULT NULL,
  `provider_payload` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for subscription_plans
-- ----------------------------
DROP TABLE IF EXISTS `subscription_plans`;
CREATE TABLE `subscription_plans`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `subtitle` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `price_amount` decimal(10, 6) NOT NULL DEFAULT 0.000000,
  `currency` varchar(8) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT 'USD',
  `duration_unit` varchar(16) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT 'month',
  `duration_value` bigint(20) NOT NULL DEFAULT 1,
  `custom_seconds` bigint(20) NOT NULL DEFAULT 0,
  `enabled` tinyint(1) NULL DEFAULT 1,
  `sort_order` bigint(20) NULL DEFAULT 0,
  `stripe_price_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `creem_product_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `max_purchase_per_user` bigint(20) NULL DEFAULT 0,
  `upgrade_group` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `total_amount` bigint(20) NOT NULL DEFAULT 0,
  `quota_reset_period` varchar(16) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT 'never',
  `quota_reset_custom_seconds` bigint(20) NULL DEFAULT 0,
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` bit(1) NULL DEFAULT b'0',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for subscription_pre_consume_records
-- ----------------------------
DROP TABLE IF EXISTS `subscription_pre_consume_records`;
CREATE TABLE `subscription_pre_consume_records`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for suppliers_pricing
-- ----------------------------
DROP TABLE IF EXISTS `suppliers_pricing`;
CREATE TABLE `suppliers_pricing`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `model_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '模型名称',
  `description` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '描述',
  `icon` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '图标地址',
  `suppliers_name` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '供应商名称',
  `model_ratio` double NULL DEFAULT NULL COMMENT '模型倍率(输入价格/单次价格)',
  `model_price` double NULL DEFAULT NULL COMMENT '模型单价',
  `completion_ratio` double NULL DEFAULT NULL COMMENT '完成倍率（输出价格/M）',
  `cache_ratio` double NULL DEFAULT NULL COMMENT '缓存倍率（输出价格/M）',
  `create_cache_ratio` double NULL DEFAULT NULL COMMENT '创建缓存倍率(缓存构建价格/M)',
  `image_ratio` double NULL DEFAULT NULL COMMENT '图片倍率（输入价格/M）',
  `audio_ratio` double NULL DEFAULT NULL COMMENT '音频倍率（输入价格/M）',
  `audio_completion_ratio` double NULL DEFAULT NULL COMMENT '音频完成倍率（输出价格/M）',
  `billing_mode` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '计费模式',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NULL DEFAULT 0 COMMENT '逻辑删除标识',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 291 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '供应商定价表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tiered_pricing
-- ----------------------------
DROP TABLE IF EXISTS `tiered_pricing`;
CREATE TABLE `tiered_pricing`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `model_name` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '模型名称',
  `model_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '模型唯一ID',
  `model_icon` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '图标地址',
  `batch_limit` int(11) NULL DEFAULT NULL COMMENT '单次批量上限张次',
  `capabilities` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '能力标签逗号分隔',
  `output_modalities` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '输出模态逗号分隔',
  `input_modalities` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '输入模态逗号分隔text/image/audio/video/file',
  `context_length` bigint(20) NULL DEFAULT NULL COMMENT '最大上下文长度Token数',
  `model_category` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '模型品类: text/voice/vision/embedding',
  `model_version` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '模型版本',
  `business_scenario` varchar(2048) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '适用业务场景',
  `supplier_name` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '供应商名称',
  `pricing_status` tinyint(1) NULL DEFAULT 1 COMMENT '定价状态: 0-停用, 1-启用',
  `pricing_mode` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT 'tiered' COMMENT '定价模式: single-单一单价, tiered-阶梯定价',
  `billing_mode` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '计费模式: progressive-分段累进, flat-全额阶梯',
  `per_call_price` decimal(18, 6) NULL DEFAULT NULL COMMENT '按次单价(元/次)',
  `effective_time` datetime NULL DEFAULT NULL COMMENT '生效时间',
  `expire_time` datetime NULL DEFAULT NULL COMMENT '过期时间',
  `remark` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '备注',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) NULL DEFAULT 0 COMMENT '删除标记',
  `pricing_scope` tinyint(1) NOT NULL DEFAULT 0 COMMENT '定价范围: 0-全局阶梯(默认), 1-渠道阶梯',
  `channel_id` bigint(20) NULL DEFAULT NULL COMMENT '关联渠道ID(pricing_scope=1时必填)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_model_name`(`model_name`) USING BTREE,
  INDEX `idx_model_category`(`model_category`) USING BTREE,
  INDEX `idx_pricing_status`(`pricing_status`) USING BTREE,
  INDEX `idx_pricing_scope`(`pricing_scope`) USING BTREE,
  INDEX `idx_channel_id`(`channel_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 296 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '阶梯定价主表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tiered_pricing_duration
-- ----------------------------
DROP TABLE IF EXISTS `tiered_pricing_duration`;
CREATE TABLE `tiered_pricing_duration`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `pricing_id` bigint(20) NOT NULL COMMENT '主表ID',
  `duration_type` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '类型: video_input/video_output',
  `min_seconds` int(11) NULL DEFAULT 0 COMMENT '最小时长秒',
  `max_seconds` int(11) NULL DEFAULT -1 COMMENT '最大时长秒, -1表示无上限',
  `price_multiplier` decimal(10, 4) NULL DEFAULT 1.0000 COMMENT '溢价系数',
  `sort_order` int(11) NULL DEFAULT 0 COMMENT '排序',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_pricing_id`(`pricing_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '视频时长档位表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tiered_pricing_history
-- ----------------------------
DROP TABLE IF EXISTS `tiered_pricing_history`;
CREATE TABLE `tiered_pricing_history`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `pricing_id` bigint(20) NOT NULL COMMENT '主表ID',
  `version` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '版本号',
  `snapshot_data` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '快照数据JSON',
  `change_summary` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '修改摘要',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人ID',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_pricing_id`(`pricing_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 23 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '定价历史版本表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tiered_pricing_resolution
-- ----------------------------
DROP TABLE IF EXISTS `tiered_pricing_resolution`;
CREATE TABLE `tiered_pricing_resolution`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `pricing_id` bigint(20) NOT NULL COMMENT '主表ID',
  `resolution_type` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '类型: image_output/video_input/video_output',
  `tier_name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '档位名称, 如 512*512, 1024*1024, 2K, 4K',
  `width` int(11) NULL DEFAULT 0 COMMENT '宽度像素',
  `height` int(11) NULL DEFAULT 0 COMMENT '高度像素',
  `price_multiplier` decimal(10, 4) NULL DEFAULT 1.0000 COMMENT '溢价系数',
  `fixed_price` decimal(18, 6) NULL DEFAULT NULL COMMENT '固定单价, 可选',
  `price_per_image` decimal(18, 6) NULL DEFAULT NULL COMMENT '单张图片价格(元/张), image_output 类型使用',
  `sort_order` int(11) NULL DEFAULT 0 COMMENT '排序',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_pricing_id`(`pricing_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '分辨率档位表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tiered_pricing_tier
-- ----------------------------
DROP TABLE IF EXISTS `tiered_pricing_tier`;
CREATE TABLE `tiered_pricing_tier`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `pricing_id` bigint(20) NOT NULL COMMENT '主表ID',
  `tier_type` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '阶梯类型: text_input/text_output/video_input/voice_output/image_output/video_output/embedding_input/embedding_output',
  `min_tokens` bigint(20) NULL DEFAULT 0 COMMENT '区间下限Token数',
  `max_tokens` bigint(20) NULL DEFAULT -1 COMMENT '区间上限Token数, -1表示无上限',
  `unit_price` decimal(18, 6) NULL DEFAULT 0.000000 COMMENT '单价 元/MToken',
  `cache_write_price` decimal(18, 6) NULL DEFAULT NULL COMMENT '缓存写入价格 元/MToken',
  `cache_read_price` decimal(18, 6) NULL DEFAULT NULL COMMENT '缓存读取价格 元/MToken',
  `is_closed` tinyint(1) NULL DEFAULT 0 COMMENT '是否闭区间: 0-左开右闭, 1-双闭',
  `sort_order` int(11) NULL DEFAULT 0 COMMENT '排序',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_pricing_id`(`pricing_id`) USING BTREE,
  INDEX `idx_pricing_tier_type`(`pricing_id`, `tier_type`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 195 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '阶梯区间明细表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tiered_pricing_rate_rule
-- ----------------------------
DROP TABLE IF EXISTS `tiered_pricing_rate_rule`;
CREATE TABLE `tiered_pricing_rate_rule`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `pricing_id` bigint(20) NOT NULL COMMENT '主表ID(tiered_pricing.id)',
  `rule_type` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '规则类型: time_slot-每日时间段费率, date_priority-特殊日期费率(命中即覆盖其他规则), date_regular-常规日期范围费率(可与时间段费率乘算)',
  `rule_name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '规则名称, 如: 上班高峰、国庆折扣、淡季优惠',
  `start_time` varchar(5) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '时间段开始 HH:mm, 仅time_slot使用',
  `end_time` varchar(5) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '时间段结束 HH:mm, 含边界, end<=start视为跨天, 仅time_slot使用',
  `start_date` varchar(5) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '日期开始 MM-dd, 每年循环, 仅date_*使用',
  `end_date` varchar(5) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '日期结束 MM-dd, 含边界, end<=start视为跨年, 仅date_*使用',
  `rate_multiplier` decimal(10, 4) NOT NULL DEFAULT 1.0000 COMMENT '费率系数(倍): <1打折 >1加价',
  `priority` int(11) NOT NULL DEFAULT 0 COMMENT '优先级, 越大越优先; 同规则类型多条命中时取优先级最高的一条',
  `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '状态: 0-停用, 1-启用',
  `sort_order` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `remark` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '备注',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) NOT NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_pricing_id`(`pricing_id`) USING BTREE,
  INDEX `idx_rule_type`(`rule_type`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '阶梯定价费率规则表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for token_after_sale
-- ----------------------------
DROP TABLE IF EXISTS `token_after_sale`;
CREATE TABLE `token_after_sale`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `sn` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '售后单号',
  `trade_sn` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '交易单号',
  `user_id` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '用户ID',
  `user_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '用户名',
  `num` int(11) NULL DEFAULT 0 COMMENT '数量',
  `goods_image` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '商品图片',
  `goods_name` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '商品名称',
  `specs` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '规格',
  `flow_price` double NULL DEFAULT 0 COMMENT '实际支付价格',
  `reason` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '售后原因',
  `problem_desc` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '问题描述',
  `service_type` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '服务类型',
  `service_status` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '售后状态',
  `refund_way` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '退款方式',
  `account_type` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '账户类型',
  `bank_account_number` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '银行账号',
  `bank_account_name` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '开户人姓名',
  `bank_deposit_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '开户行名称',
  `audit_remark` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '审核备注',
  `pay_order_no` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '支付订单号',
  `apply_refund_price` double NULL DEFAULT 0 COMMENT '申请退款金额',
  `actual_refund_price` double NULL DEFAULT 0 COMMENT '实际退款金额',
  `refund_point` int(11) NULL DEFAULT 0 COMMENT '退款积分',
  `refund_time` datetime NULL DEFAULT NULL COMMENT '退款时间',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '售后表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for token_order
-- ----------------------------
DROP TABLE IF EXISTS `token_order`;
CREATE TABLE `token_order`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `sn` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '订单号',
  `trade_sn` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '交易单号',
  `user_id` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '用户ID',
  `user_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '用户名',
  `pay_status` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '支付状态',
  `receivable_no` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '收款单号',
  `payment_method` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '支付方式',
  `payment_time` datetime NULL DEFAULT NULL COMMENT '支付时间',
  `flow_price` double NULL DEFAULT 0 COMMENT '实际支付价格',
  `goods_price` double NULL DEFAULT 0 COMMENT '商品价格',
  `remark` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '买家备注',
  `seller_remark` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '卖家备注',
  `cancel_reason` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '取消原因',
  `complete_time` datetime NULL DEFAULT NULL COMMENT '完成时间',
  `logistics_time` datetime NULL DEFAULT NULL COMMENT '物流时间',
  `pay_order_no` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '支付订单号',
  `client_type` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '客户端类型',
  `need_receipt` tinyint(1) NULL DEFAULT 0 COMMENT '是否需要发票',
  `parent_order_sn` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '父订单号',
  `promotion_id` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '活动ID',
  `order_type` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '订单类型',
  `order_promotion_type` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '订单活动类型',
  `price_detail` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '价格详情',
  `can_return` tinyint(1) NULL DEFAULT 0 COMMENT '是否可退货',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '订单表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for token_recharge
-- ----------------------------
DROP TABLE IF EXISTS `token_recharge`;
CREATE TABLE `token_recharge`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `recharge_sn` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '充值单号',
  `user_id` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '用户ID',
  `user_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '用户名',
  `recharge_money` double NULL DEFAULT 0 COMMENT '充值金额',
  `recharge_way` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '充值方式',
  `pay_status` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '支付状态',
  `payment_plugin_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '支付插件ID',
  `receivable_no` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '收款单号',
  `pay_time` datetime NULL DEFAULT NULL COMMENT '支付时间',
  `reason` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '备注',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 47 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '充值记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for token_refund_log
-- ----------------------------
DROP TABLE IF EXISTS `token_refund_log`;
CREATE TABLE `token_refund_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '用户ID',
  `after_sale_no` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '售后单号',
  `order_sn` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '订单号',
  `total_amount` double NULL DEFAULT 0 COMMENT '总金额',
  `pay_price` double NULL DEFAULT 0 COMMENT '支付价格',
  `is_refund` tinyint(1) NULL DEFAULT 0 COMMENT '是否已退款',
  `payment_name` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '支付名称',
  `payment_receivable_no` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '支付收款单号',
  `out_order_no` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '外部订单号',
  `receivable_no` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '收款单号',
  `refund_reason` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '退款原因',
  `error_message` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '错误信息',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '退款日志表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for token_setting
-- ----------------------------
DROP TABLE IF EXISTS `token_setting`;
CREATE TABLE `token_setting`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `key` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '配置键',
  `setting_value` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '配置值',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for token_trade
-- ----------------------------
DROP TABLE IF EXISTS `token_trade`;
CREATE TABLE `token_trade`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `sn` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '交易单号',
  `user_id` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '用户ID',
  `user_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '用户名',
  `payment_method` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '支付方式',
  `pay_status` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '支付状态',
  `flow_price` double NULL DEFAULT 0 COMMENT '实际支付价格',
  `goods_price` double NULL DEFAULT 0 COMMENT '商品价格',
  `freight_price` double NULL DEFAULT 0 COMMENT '运费',
  `discount_price` double NULL DEFAULT 0 COMMENT '优惠金额',
  `delivery_method` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '配送方式',
  `consignee_name` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '收货人姓名',
  `consignee_mobile` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '收货人手机',
  `consignee_address_path` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '收货地址路径',
  `consignee_address_id_path` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '收货地址ID路径',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '交易表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for token_wallet_log
-- ----------------------------
DROP TABLE IF EXISTS `token_wallet_log`;
CREATE TABLE `token_wallet_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '用户ID',
  `user_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '用户名',
  `money` double NULL DEFAULT 0 COMMENT '金额',
  `service_type` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '服务类型',
  `detail` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '详情',
  `create_by` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '钱包日志表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tokens
-- ----------------------------
DROP TABLE IF EXISTS `tokens`;
CREATE TABLE `tokens`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户ID',
  `key` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '令牌密钥',
  `status` bigint(20) NULL DEFAULT 1 COMMENT '状态：1-有效，其他-无效',
  `name` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '令牌名称',
  `created_time` datetime NULL DEFAULT NULL COMMENT '创建时间（时间戳）',
  `accessed_time` datetime NULL DEFAULT NULL COMMENT '最后访问时间（时间戳）',
  `expired_time` datetime NULL DEFAULT NULL COMMENT '过期时间（时间戳，-1表示永久）',
  `unlimited_quota` tinyint(1) NULL DEFAULT 0 COMMENT '是否无限配额（0-否，1-是）',
  `model_limits_enabled` tinyint(1) NULL DEFAULT 0 COMMENT '是否启用模型限制（0-否，1-是）',
  `model_limits` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '限制的模型列表（逗号分隔）',
  `allow_ips` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '允许的IP列表（逗号分隔）',
  `remain_quota` decimal(20, 7) NULL DEFAULT 0.0000000 COMMENT '剩余配额(元)',
  `used_quota` decimal(20, 7) NULL DEFAULT 0.0000000 COMMENT '已使用配额(元)',
  `group` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '所属分组',
  `cross_group_retry` tinyint(1) NULL DEFAULT 0 COMMENT '是否跨分组重试（0-否，1-是）',
  `deleted` bit(1) NULL DEFAULT b'0' COMMENT '删除状态0正常1删除',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 20 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '令牌表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for top_ups
-- ----------------------------
DROP TABLE IF EXISTS `top_ups`;
CREATE TABLE `top_ups`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NULL DEFAULT NULL,
  `user_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '用户名称',
  `amount` bigint(20) NULL DEFAULT NULL,
  `money` decimal(10, 2) NULL DEFAULT NULL,
  `trade_no` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `payment_method` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '支付方式',
  `payment_provider` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '',
  `receivable_no` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '第三方流水',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `create_time` date NULL DEFAULT NULL,
  `complete_time` date NULL DEFAULT NULL,
  `status` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` bit(1) NULL DEFAULT b'0' COMMENT '删除状态0正常1删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for user_role
-- ----------------------------
DROP TABLE IF EXISTS `user_role`;
CREATE TABLE `user_role`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户ID',
  `role_id` bigint(20) NULL DEFAULT NULL COMMENT '角色ID',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '用户角色关系表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for user_subscriptions
-- ----------------------------
DROP TABLE IF EXISTS `user_subscriptions`;
CREATE TABLE `user_subscriptions`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户ID',
  `plan_id` bigint(20) NULL DEFAULT NULL COMMENT '套餐ID',
  `amount_total` bigint(20) NOT NULL DEFAULT 0 COMMENT '总用量',
  `amount_used` bigint(20) NOT NULL DEFAULT 0 COMMENT '已用用量',
  `start_time` bigint(20) NULL DEFAULT NULL COMMENT '生效时间（时间戳）',
  `end_time` bigint(20) NULL DEFAULT NULL COMMENT '过期时间（时间戳）',
  `status` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '订阅状态',
  `source` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT 'order' COMMENT '订阅来源',
  `last_reset_time` bigint(20) NULL DEFAULT 0 COMMENT '最后重置时间（时间戳）',
  `next_reset_time` bigint(20) NULL DEFAULT 0 COMMENT '下次重置时间（时间戳）',
  `upgrade_group` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '升级分组',
  `prev_user_group` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '' COMMENT '原用户分组',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` bit(1) NULL DEFAULT b'0',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_sub_active`(`user_id`, `status`, `end_time`) USING BTREE,
  INDEX `idx_user_subscriptions_end_time`(`end_time`) USING BTREE,
  INDEX `idx_user_subscriptions_next_reset_time`(`next_reset_time`) USING BTREE,
  INDEX `idx_user_subscriptions_plan_id`(`plan_id`) USING BTREE,
  INDEX `idx_user_subscriptions_status`(`status`) USING BTREE,
  INDEX `idx_user_subscriptions_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '用户订阅表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '用户名',
  `password` text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '密码（加密）',
  `display_name` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '显示名称',
  `role` bigint(20) NULL DEFAULT 1 COMMENT '角色（1：普通用户，100：管理员）',
  `status` bigint(20) NULL DEFAULT 1 COMMENT '状态（1：启用）',
  `email` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '邮箱',
  `github_id` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT 'GitHub ID',
  `discord_id` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT 'Discord ID',
  `oidc_id` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT 'OIDC ID',
  `wechat_id` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '微信ID',
  `telegram_id` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT 'Telegram ID',
  `access_token` char(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '访问令牌',
  `quota` decimal(20, 8) NULL DEFAULT 0.00000000 COMMENT '配额',
  `used_quota` decimal(20, 8) NULL DEFAULT 0.00000000 COMMENT '已使用配额',
  `request_count` bigint(20) NULL DEFAULT 0 COMMENT '请求次数',
  `group` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT 'default' COMMENT '用户分组',
  `aff_code` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '推广码',
  `aff_count` bigint(20) NULL DEFAULT 0 COMMENT '推广人数',
  `aff_quota` bigint(20) NULL DEFAULT 0 COMMENT '推广配额',
  `aff_history` bigint(20) NULL DEFAULT 0 COMMENT '推广历史',
  `inviter_id` bigint(20) NULL DEFAULT NULL COMMENT '邀请人ID',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT '删除时间',
  `linux_do_id` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT 'Linux DO ID',
  `setting` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '用户设置（JSON字符串）',
  `remark` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '备注',
  `stripe_customer` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT 'Stripe客户ID',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `last_login_at` datetime NULL DEFAULT NULL COMMENT '最后登录时间（时间戳）',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` bit(1) NULL DEFAULT b'0' COMMENT '删除状态0正常1删除',
  `two_fa_enabled` bit(1) NULL DEFAULT NULL,
  `two_fa_secret` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `backup_codes` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `passkeys` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `idx_users_access_token`(`access_token`) USING BTREE,
  UNIQUE INDEX `idx_users_aff_code`(`aff_code`) USING BTREE,
  UNIQUE INDEX `users_username_key`(`username`(64)) USING BTREE,
  INDEX `idx_users_deleted_at`(`deleted_at`) USING BTREE,
  INDEX `idx_users_discord_id`(`discord_id`(64)) USING BTREE,
  INDEX `idx_users_display_name`(`display_name`(64)) USING BTREE,
  INDEX `idx_users_email`(`email`(64)) USING BTREE,
  INDEX `idx_users_git_hub_id`(`github_id`(64)) USING BTREE,
  INDEX `idx_users_inviter_id`(`inviter_id`) USING BTREE,
  INDEX `idx_users_linux_do_id`(`linux_do_id`(64)) USING BTREE,
  INDEX `idx_users_oidc_id`(`oidc_id`(64)) USING BTREE,
  INDEX `idx_users_stripe_customer`(`stripe_customer`) USING BTREE,
  INDEX `idx_users_telegram_id`(`telegram_id`(64)) USING BTREE,
  INDEX `idx_users_username`(`username`(64)) USING BTREE,
  INDEX `idx_users_we_chat_id`(`wechat_id`(64)) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for vendors
-- ----------------------------
DROP TABLE IF EXISTS `vendors`;
CREATE TABLE `vendors`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '厂商名称',
  `description` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '厂商描述',
  `icon` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '厂商图标',
  `status` bigint(20) NULL DEFAULT 1 COMMENT '状态（1：启用，0：禁用）',
  `created_time` bigint(20) NULL DEFAULT NULL COMMENT '创建时间（时间戳）',
  `updated_time` bigint(20) NULL DEFAULT NULL COMMENT '更新时间（时间戳）',
  `deleted` bit(1) NULL DEFAULT b'0' COMMENT '软删除时间',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_vendor_name_delete_at`(`name`, `deleted`) USING BTREE,
  INDEX `idx_vendors_deleted_at`(`deleted`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '厂商信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Procedure structure for add_column_if_not_exists
-- ----------------------------
DROP PROCEDURE IF EXISTS `add_column_if_not_exists`;
delimiter ;;
CREATE PROCEDURE `add_column_if_not_exists`(IN table_name VARCHAR(128),
    IN column_name VARCHAR(128),
    IN column_def TEXT)
BEGIN
    DECLARE col_exists INT;
    SELECT COUNT(*) INTO col_exists
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = table_name
      AND COLUMN_NAME = column_name;

    IF col_exists = 0 THEN
        SET @sql = CONCAT('ALTER TABLE ', table_name, ' ADD COLUMN ', column_name, ' ', column_def);
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END
;;
delimiter ;

SET FOREIGN_KEY_CHECKS = 1;
