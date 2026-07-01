/*
 Navicat Premium Dump SQL

 Source Server         : 10.10.1.139
 Source Server Type    : PostgreSQL
 Target Server Type    : MySQL
 Target Server Version : 5.0
 File Encoding         : 65001

 Date: 21/05/2026 13:33:52
*/

SET NAMES utf8;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for abilities
-- ----------------------------
DROP TABLE IF EXISTS `abilities`;
CREATE TABLE `abilities` (
  `group` varchar(64) CHARACTER SET utf8 NOT NULL,
  `model` varchar(255) CHARACTER SET utf8 NOT NULL,
  `channel_id` bigint(20) NOT NULL,
  `enabled` tinyint(1) DEFAULT NULL,
  `priority` bigint(20) DEFAULT 0,
  `weight` bigint(20) DEFAULT 0,
  `tag` text CHARACTER SET utf8
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of abilities
-- ----------------------------
INSERT INTO `abilities` VALUES ('default', 'deepseek-chat', 1, 0, 0, 0, '');
INSERT INTO `abilities` VALUES ('default', 'deepseek-reasoner', 1, 0, 0, 0, '');
INSERT INTO `abilities` VALUES ('default', 'deepseek-v4-flash', 1, 0, 0, 0, '');
INSERT INTO `abilities` VALUES ('default', 'deepseek-v4-flash-none', 1, 0, 0, 0, '');
INSERT INTO `abilities` VALUES ('default', 'deepseek-v4-flash-max', 1, 0, 0, 0, '');
INSERT INTO `abilities` VALUES ('default', 'deepseek-v4-pro', 1, 0, 0, 0, '');
INSERT INTO `abilities` VALUES ('default', 'deepseek-v4-pro-none', 1, 0, 0, 0, '');
INSERT INTO `abilities` VALUES ('default', 'deepseek-v4-pro-max', 1, 0, 0, 0, '');
INSERT INTO `abilities` VALUES ('default', 'qwen3-vl:8b-instruct-q4_k_m', 2, 0, 0, 0, '');
INSERT INTO `abilities` VALUES ('default', 'qwen3-vl:8b', 2, 0, 0, 0, '');
INSERT INTO `abilities` VALUES ('default', 'zyw0605688/gte-large-zh:latest', 2, 0, 0, 0, '');

-- ----------------------------
-- Table structure for channels
-- ----------------------------
DROP TABLE IF EXISTS `channels`;
CREATE TABLE `channels` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `type` bigint(20) DEFAULT 0,
  `key` text CHARACTER SET utf8 NOT NULL,
  `open_ai_organization` text CHARACTER SET utf8,
  `test_model` text CHARACTER SET utf8,
  `status` bigint(20) DEFAULT 1,
  `name` text CHARACTER SET utf8,
  `weight` bigint(20) DEFAULT 0,
  `created_time` bigint(20),
  `test_time` bigint(20),
  `response_time` bigint(20),
  `base_url` TEXT CHARACTER SET utf8 ,
  `other` text CHARACTER SET utf8,
  `balance` decimal(10,0) DEFAULT NULL,
  `balance_updated_time` bigint(20),
  `models` text CHARACTER SET utf8,
  `group` varchar(64) CHARACTER SET utf8 DEFAULT 'default',
  `used_quota` bigint(20) DEFAULT 0,
  `model_mapping` text CHARACTER SET utf8,
  `status_code_mapping` varchar(1024) CHARACTER SET utf8 ,
  `priority` bigint(20) DEFAULT 0,
  `auto_ban` bigint(20) DEFAULT 1,
  `other_info` text CHARACTER SET utf8,
  `tag` text CHARACTER SET utf8,
  `setting` text CHARACTER SET utf8,
  `param_override` text CHARACTER SET utf8,
  `header_override` text CHARACTER SET utf8,
  `remark` varchar(255) CHARACTER SET utf8,
  `channel_info` TEXT CHARACTER SET utf8, -- MySQL5.0无JSON类型，改用TEXT
  `settings` text CHARACTER SET utf8,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of channels
-- ----------------------------
INSERT INTO `channels` VALUES (1, 43, 'sk-3bb5275f92ba448093e8c770115f3899', NULL, '', 1, 'laoyu', 0, 1779239894, 1779239898, 727, '', '', 0, 0, 'deepseek-chat,deepseek-reasoner,deepseek-v4-flash,deepseek-v4-flash-none,deepseek-v4-flash-max,deepseek-v4-pro,deepseek-v4-pro-none,deepseek-v4-pro-max', 'default', 460, '', '', 0, 1, '', '', '{"force_format":false,"thinking_to_content":false,"proxy":"","pass_through_body_enabled":false,"system_prompt":"","system_prompt_override":false}', '', NULL, NULL, '{"is_multi_key":false,"multi_key_size":0,"multi_key_status_list":null,"multi_key_polling_index":0,"multi_key_mode":""}', '{"upstream_model_update_check_enabled":false,"upstream_model_update_auto_sync_enabled":false,"upstream_model_update_ignored_models":[],"upstream_model_update_last_detected_models":[],"upstream_model_update_last_check_time":0}');
INSERT INTO `channels` VALUES (2, 4, '0', NULL, '', 1, 'ollama', 0, 1779256125, 1779256530, 2971, 'http://576861ev11zo.vicp.fun', '', 0, 0, 'qwen3-vl:8b-instruct-q4_k_m,qwen3-vl:8b,zyw0605688/gte-large-zh:latest', 'default', 41, '', '', 0, 1, '', '', '{"force_format":false,"thinking_to_content":false,"proxy":"","pass_through_body_enabled":false,"system_prompt":"","system_prompt_override":false}', '', NULL, NULL, '{"is_multi_key":false,"multi_key_size":0,"multi_key_status_list":null,"multi_key_polling_index":0,"multi_key_mode":""}', '{"upstream_model_update_check_enabled":false,"upstream_model_update_auto_sync_enabled":false,"upstream_model_update_ignored_models":[],"upstream_model_update_last_detected_models":[],"upstream_model_update_last_check_time":0}');

-- ----------------------------
-- Table structure for checkins
-- ----------------------------
DROP TABLE IF EXISTS `checkins`;
CREATE TABLE `checkins` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `checkin_date` varchar(10) CHARACTER SET utf8 NOT NULL,
  `quota_awarded` bigint(20) NOT NULL,
  `created_at` bigint(20),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of checkins
-- ----------------------------

-- ----------------------------
-- Table structure for custom_oauth_providers
-- ----------------------------
DROP TABLE IF EXISTS `custom_oauth_providers`;
CREATE TABLE `custom_oauth_providers` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(64) CHARACTER SET utf8 NOT NULL,
  `slug` varchar(64) CHARACTER SET utf8 NOT NULL,
  `icon` varchar(128) CHARACTER SET utf8 ,
  `enabled` tinyint(1) DEFAULT 0,
  `client_id` varchar(256) CHARACTER SET utf8,
  `client_secret` varchar(512) CHARACTER SET utf8,
  `authorization_endpoint` varchar(512) CHARACTER SET utf8,
  `token_endpoint` varchar(512) CHARACTER SET utf8,
  `user_info_endpoint` varchar(512) CHARACTER SET utf8,
  `scopes` varchar(256) CHARACTER SET utf8 DEFAULT 'openid profile email',
  `user_id_field` varchar(128) CHARACTER SET utf8 DEFAULT 'sub',
  `username_field` varchar(128) CHARACTER SET utf8 DEFAULT 'preferred_username',
  `display_name_field` varchar(128) CHARACTER SET utf8 DEFAULT 'name',
  `email_field` varchar(128) CHARACTER SET utf8 DEFAULT 'email',
  `well_known` varchar(512) CHARACTER SET utf8,
  `auth_style` bigint(20) DEFAULT 0,
  `access_policy` text CHARACTER SET utf8,
  `access_denied_message` varchar(512) CHARACTER SET utf8,
  `created_at` datetime, -- PostgreSQL timestamptz转为MySQL datetime
  `updated_at` datetime,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of custom_oauth_providers
-- ----------------------------

-- ----------------------------
-- Table structure for logs
-- ----------------------------
DROP TABLE IF EXISTS `logs`;
CREATE TABLE `logs` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20),
  `created_at` bigint(20),
  `type` bigint(20),
  `content` text CHARACTER SET utf8,
  `username` text CHARACTER SET utf8 ,
  `token_name` text CHARACTER SET utf8 ,
  `model_name` text CHARACTER SET utf8 ,
  `quota` bigint(20) DEFAULT 0,
  `prompt_tokens` bigint(20) DEFAULT 0,
  `completion_tokens` bigint(20) DEFAULT 0,
  `use_time` bigint(20) DEFAULT 0,
  `is_stream` tinyint(1),
  `channel_id` bigint(20),
  `channel_name` text CHARACTER SET utf8,
  `token_id` bigint(20) DEFAULT 0,
  `group` text CHARACTER SET utf8,
  `ip` text CHARACTER SET utf8 ,
  `request_id` varchar(64) CHARACTER SET utf8 ,
  `upstream_request_id` varchar(128) CHARACTER SET utf8 ,
  `other` text CHARACTER SET utf8,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of logs
-- ----------------------------
INSERT INTO `logs` VALUES (1, 1, 1779239898, 2, '模型测试', 'root', '模型测试', 'deepseek-chat', 2, 5, 9, 0, 0, 1, NULL, 0, 'default', '', '', '', '{"admin_info":{"use_channel":null},"cache_ratio":0.25,"cache_tokens":0,"completion_ratio":1,"frt":-1000,"group_ratio":1,"model_price":-1,"model_ratio":0.135,"request_conversion":["OpenAI Compatible"],"request_path":"/v1/chat/completions","user_group_ratio":-1}');
INSERT INTO `logs` VALUES (2, 2, 1779241344, 1, '通过兑换码充值 ＄0.500000 额度，兑换码ID 1', 'laoyu', '', '', 0, 0, 0, 0, 0, 0, NULL, 0, '', '', '', '', '');
INSERT INTO `logs` VALUES (3, 1, 1779241985, 2, '', 'root', 'playground-default', 'deepseek-chat', 4, 18, 15, 1, 0, 1, NULL, 0, 'default', '', '202605200153043135507318268d9d6EszcJgl0', '', '{"admin_info":{"use_channel":["1"]},"billing_source":"wallet","cache_ratio":0.25,"cache_tokens":0,"completion_ratio":1,"frt":82,"group_ratio":1,"model_price":-1,"model_ratio":0.135,"request_conversion":["OpenAI Compatible"],"request_path":"/pg/chat/completions","stream_status":{"end_reason":"done","status":"ok"},"user_group_ratio":-1}');
INSERT INTO `logs` VALUES (4, 1, 1779243741, 2, '', 'root', 'playground-default', 'deepseek-chat', 11, 20, 59, 2, 0, 1, NULL, 0, 'default', '', '202605200222195088968768268d9d6cygzuYUK', '', '{"admin_info":{"use_channel":["1"]},"billing_source":"wallet","cache_ratio":0.25,"cache_tokens":0,"completion_ratio":1,"frt":101,"group_ratio":1,"model_price":-1,"model_ratio":0.135,"request_conversion":["OpenAI Compatible"],"request_path":"/pg/chat/completions","stream_status":{"end_reason":"done","status":"ok"},"user_group_ratio":-1}');
INSERT INTO `logs` VALUES (5, 1, 1779256530, 2, '模型测试', 'root', '模型测试', 'qwen3-vl:8b-instruct-q4_k_m', 23, 9, 16, 2, 0, 2, NULL, 0, 'default', '', '', '', '{"admin_info":{"use_channel":null},"cache_ratio":1,"cache_tokens":0,"completion_ratio":1,"frt":-1000,"group_ratio":1,"model_price":-1,"model_ratio":0.9072,"request_conversion":["OpenAI Compatible"],"request_path":"/v1/chat/completions","user_group_ratio":-1}');
INSERT INTO `logs` VALUES (6, 3, 1779257053, 1, '通过兑换码充值 ＄0.500000 额度，兑换码ID 2', 'yqm', '', '', 0, 0, 0, 0, 0, 0, NULL, 0, '', '', '', '', '');
INSERT INTO `logs` VALUES (7, 3, 1779257372, 2, '', 'yqm', 'ollama', 'qwen3-vl:8b-instruct-q4_k_m', 41, 9, 36, 3, 0, 2, NULL, 6, 'default', '', '202605200609291266238498268d9d6O26y3Ijv', '', '{"admin_info":{"use_channel":["2"]},"billing_source":"wallet","cache_ratio":1,"cache_tokens":0,"completion_ratio":1,"frt":-1000,"group_ratio":1,"model_price":-1,"model_ratio":0.9072,"request_conversion":["OpenAI Compatible"],"request_path":"/v1/chat/completions","user_group_ratio":-1}');
INSERT INTO `logs` VALUES (8, 2, 1779270327, 2, '', 'laoyu', 'playground-default', 'deepseek-v4-flash', 445, 213, 232, 5, 0, 1, NULL, 0, 'default', '', '202605200945229971122718268d9d68Qg0VKq4', '', '{"admin_info":{"use_channel":["1"]},"billing_source":"wallet","cache_ratio":1,"cache_tokens":0,"completion_ratio":1,"frt":88,"group_ratio":1,"model_price":-1,"model_ratio":1,"request_conversion":["OpenAI Compatible"],"request_path":"/pg/chat/completions","stream_status":{"end_reason":"done","status":"ok"},"user_group_ratio":-1}');

-- ----------------------------
-- Table structure for midjourneys
-- ----------------------------
DROP TABLE IF EXISTS `midjourneys`;
CREATE TABLE `midjourneys` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `code` bigint(20),
  `user_id` bigint(20),
  `action` varchar(40) CHARACTER SET utf8,
  `mj_id` text CHARACTER SET utf8,
  `prompt` text CHARACTER SET utf8,
  `prompt_en` text CHARACTER SET utf8,
  `description` text CHARACTER SET utf8,
  `state` text CHARACTER SET utf8,
  `submit_time` bigint(20),
  `start_time` bigint(20),
  `finish_time` bigint(20),
  `image_url` text CHARACTER SET utf8,
  `video_url` text CHARACTER SET utf8,
  `video_urls` text CHARACTER SET utf8,
  `status` varchar(20) CHARACTER SET utf8,
  `progress` varchar(30) CHARACTER SET utf8,
  `fail_reason` text CHARACTER SET utf8,
  `channel_id` bigint(20),
  `quota` bigint(20),
  `buttons` text CHARACTER SET utf8,
  `properties` text CHARACTER SET utf8,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of midjourneys
-- ----------------------------

-- ----------------------------
-- Table structure for models
-- ----------------------------
DROP TABLE IF EXISTS `models`;
CREATE TABLE `models` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `model_name` varchar(128) CHARACTER SET utf8 NOT NULL,
  `description` text CHARACTER SET utf8,
  `icon` varchar(128) CHARACTER SET utf8,
  `tags` varchar(255) CHARACTER SET utf8,
  `vendor_id` bigint(20),
  `endpoints` text CHARACTER SET utf8,
  `status` bigint(20) DEFAULT 1,
  `sync_official` bigint(20) DEFAULT 1,
  `created_time` bigint(20),
  `updated_time` bigint(20),
  `deleted_at` datetime, -- PostgreSQL timestamptz转为MySQL datetime
  `name_rule` bigint(20) DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of models
-- ----------------------------
INSERT INTO `models` VALUES (1, 'DeepSeek', 'DeepSeek 发布 V4正式版，显著强化了 Agent 和推理能力，在主流测试中达到 GPT-5 水平并支持思考模式下的工具调用；同时推出的 Speciale 探索版在多项国际竞赛中取得金牌级表现。模型已全面开放使用。', '', '', 1, '[]', 1, 1, 1779239739, 1779269987, NULL, 0);

-- ----------------------------
-- Table structure for options
-- ----------------------------
DROP TABLE IF EXISTS `options`;
CREATE TABLE `options` (
  `key` text CHARACTER SET utf8 NOT NULL,
  `value` text CHARACTER SET utf8,
  PRIMARY KEY (`key`(100)) -- MySQL5.0 TEXT主键需指定长度
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of options
-- ----------------------------
INSERT INTO `options` VALUES ('SelfUseModeEnabled', 'false');
INSERT INTO `options` VALUES ('DemoSiteEnabled', 'false');
INSERT INTO `options` VALUES ('payment_setting.compliance_confirmed_at', '1779240254');
INSERT INTO `options` VALUES ('payment_setting.compliance_confirmed_by', '1');
INSERT INTO `options` VALUES ('payment_setting.compliance_confirmed_ip', '10.10.1.3');
INSERT INTO `options` VALUES ('payment_setting.compliance_confirmed', 'true');
INSERT INTO `options` VALUES ('payment_setting.compliance_terms_version', 'v1');
INSERT INTO `options` VALUES ('AudioCompletionRatio', '{
  "gpt-4o-mini-realtime": 2,
  "gpt-4o-realtime": 2
}');
INSERT INTO `options` VALUES ('CompletionRatio', '{
  "deepseek-v4-flash": 1,
  "360GPT_S2_V9": 1.102292768959,
  "gpt-4-all": 2,
  "gpt-4o-gizmo-*": 3,
  "gpt-image-1": 8
}');
INSERT INTO `options` VALUES ('ImageRatio', '{
  "deepseek-v4-flash": 1.5,
  "360GPT_S2_V9": 1.102292768959,
  "gpt-image-1": 2
}');
INSERT INTO `options` VALUES ('billing_setting.billing_expr', '{}');
INSERT INTO `options` VALUES ('billing_setting.billing_mode', '{}');
INSERT INTO `options` VALUES ('ModelPrice', '{
  "black-forest-labs/flux-1.1-pro": 0.04,
  "dall-e-3": 0.04,
  "gpt-4-gizmo-*": 0.1,
  "gpt-4o-mini-tts": 0.3,
  "imagen-3.0-generate-002": 0.03,
  "mj_blend": 0.1,
  "mj_custom_zoom": 0,
  "mj_describe": 0.05,
  "mj_edits": 0.1,
  "mj_high_variation": 0.1,
  "mj_imagine": 0.1,
  "mj_inpaint": 0,
  "mj_low_variation": 0.1,
  "mj_modal": 0.1,
  "mj_pan": 0.1,
  "mj_reroll": 0.1,
  "mj_shorten": 0.1,
  "mj_upload": 0.05,
  "mj_upscale": 0.05,
  "mj_variation": 0.1,
  "mj_video": 0.8,
  "mj_zoom": 0.1,
  "sora-2": 0.3,
  "sora-2-pro": 0.5,
  "suno_lyrics": 0.01,
  "suno_music": 0.1,
  "swap_face": 0.05,
  "veo-3.0-fast-generate-001": 0.15,
  "veo-3.0-generate-001": 0.4,
  "veo-3.1-fast-generate-preview": 0.15,
  "veo-3.1-generate-preview": 0.4
}');
INSERT INTO `options` VALUES ('ModelRatio', '{
  "deepseek-v4-flash": 1,
  "360GPT_S2_V9": 0.9072,
  "360gpt-pro": 0.8572,
  "360gpt-turbo": 0.0858,
  "360gpt-turbo-responsibility-8k": 0.8572,
  "360gpt2-pro": 0.8572,
  "ada": 10,
  "babbage": 10,
  "babbage-002": 0.2,
  "bge-large-en": 0.13698630137,
  "bge-large-zh": 0.13698630137,
  "BLOOMZ-7B": 0.27397260274,
  "chatglm_lite": 0.1429,
  "chatglm_pro": 0.7143,
  "chatglm_std": 0.3572,
  "chatglm_turbo": 0.3572,
  "chatgpt-4o-latest": 2.5,
  "claude-3-5-haiku-20241022": 0.5,
  "claude-3-5-sonnet-20240620": 1.5,
  "claude-3-5-sonnet-20241022": 1.5,
  "claude-3-7-sonnet-20250219": 1.5,
  "claude-3-7-sonnet-20250219-thinking": 1.5,
  "claude-3-haiku-20240307": 0.125,
  "claude-3-opus-20240229": 7.5,
  "claude-3-sonnet-20240229": 1.5,
  "claude-haiku-4-5-20251001": 0.5,
  "claude-opus-4-1-20250805": 7.5,
  "claude-opus-4-20250514": 7.5,
  "claude-opus-4-5-20251101": 2.5,
  "claude-opus-4-6": 2.5,
  "claude-opus-4-6-high": 2.5,
  "claude-opus-4-6-low": 2.5,
  "claude-opus-4-6-max": 2.5,
  "claude-opus-4-6-medium": 2.5,
  "claude-opus-4-7": 2.5,
  "claude-opus-4-7-high": 2.5,
  "claude-opus-4-7-low": 2.5,
  "claude-opus-4-7-max": 2.5,
  "claude-opus-4-7-medium": 2.5,
  "claude-opus-4-7-xhigh": 2.5,
  "claude-sonnet-4-20250514": 1.5,
  "claude-sonnet-4-5-20250929": 1.5,
  "code-davinci-edit-001": 10,
  "command": 0.5,
  "command-light": 0.5,
  "command-light-nightly": 0.5,
  "command-nightly": 0.5,
  "command-r": 0.25,
  "command-r-08-2024": 0.075,
  "command-r-plus": 1.5,
  "command-r-plus-08-2024": 1.25,
  "curie": 10,
  "davinci": 10,
  "davinci-002": 1,
  "deepseek-ai/DeepSeek-R1": 0.8,
  "deepseek-ai/DeepSeek-R1-0528": 0.8,
  "deepseek-ai/DeepSeek-V3-0324": 0.8,
  "deepseek-ai/DeepSeek-V3.1": 0.8,
  "deepseek-chat": 0.135,
  "deepseek-coder": 0.135,
  "deepseek-reasoner": 0.275,
  "embedding_s1_v1": 0.0715,
  "embedding-bert-512-v1": 0.0715,
  "Embedding-V1": 0.13698630137,
  "ERNIE-3.5-4K-0205": 0.821917808219,
  "ERNIE-3.5-8K": 0.821917808219,
  "ERNIE-3.5-8K-0205": 1.643835616438,
  "ERNIE-3.5-8K-1222": 0.821917808219,
  "ERNIE-4.0-8K": 8.219178082192,
  "ERNIE-Bot-8K": 1.643835616438,
  "ERNIE-Lite-8K-0308": 0.205479452055,
  "ERNIE-Lite-8K-0922": 0.547945205479,
  "ERNIE-Speed-128K": 0.27397260274,
  "ERNIE-Speed-8K": 0.27397260274,
  "ERNIE-Tiny-8K": 0.068493150685,
  "gemini-1.5-flash-latest": 0.075,
  "gemini-1.5-pro-latest": 1.25,
  "gemini-2.0-flash": 0.05,
  "gemini-2.5-flash": 0.15,
  "gemini-2.5-flash-lite-preview-06-17": 0.05,
  "gemini-2.5-flash-lite-preview-thinking-*": 0.05,
  "gemini-2.5-flash-preview-04-17": 0.075,
  "gemini-2.5-flash-preview-04-17-nothinking": 0.075,
  "gemini-2.5-flash-preview-04-17-thinking": 0.075,
  "gemini-2.5-flash-preview-05-20": 0.075,
  "gemini-2.5-flash-preview-05-20-nothinking": 0.075,
  "gemini-2.5-flash-preview-05-20-thinking": 0.075,
  "gemini-2.5-flash-thinking-*": 0.075,
  "gemini-2.5-pro": 0.625,
  "gemini-2.5-pro-exp-03-25": 0.625,
  "gemini-2.5-pro-preview-03-25": 0.625,
  "gemini-2.5-pro-thinking-*": 0.625,
  "gemini-embedding-001": 0.075,
  "gemini-robotics-er-1.5-preview": 0.15,
  "glm-3-turbo": 0.3572,
  "glm-4": 7.143,
  "glm-4-0520": 6.849315068493,
  "glm-4-air": 0.068493150685,
  "glm-4-airx": 0.684931506849,
  "glm-4-alltools": 6.849315068493,
  "glm-4-flash": 0,
  "glm-4-long": 0.068493150685,
  "glm-4-plus": 3.424657534247,
  "glm-4v": 3.424657534247,
  "glm-4v-plus": 0.684931506849,
  "gpt-3.5-turbo": 0.25,
  "gpt-3.5-turbo-0125": 0.25,
  "gpt-3.5-turbo-0613": 0.75,
  "gpt-3.5-turbo-1106": 0.5,
  "gpt-3.5-turbo-16k": 1.5,
  "gpt-3.5-turbo-16k-0613": 1.5,
  "gpt-3.5-turbo-instruct": 0.75,
  "gpt-4": 15,
  "gpt-4-0125-preview": 5,
  "gpt-4-0613": 15,
  "gpt-4-1106-preview": 5,
  "gpt-4-1106-vision-preview": 5,
  "gpt-4-32k": 30,
  "gpt-4-32k-0613": 30,
  "gpt-4-all": 15,
  "gpt-4-turbo": 5,
  "gpt-4-turbo-2024-04-09": 5,
  "gpt-4-turbo-preview": 5,
  "gpt-4-vision-preview": 5,
  "gpt-4.1": 1,
  "gpt-4.1-2025-04-14": 1,
  "gpt-4.1-mini": 0.2,
  "gpt-4.1-mini-2025-04-14": 0.2,
  "gpt-4.1-nano": 0.05,
  "gpt-4.1-nano-2025-04-14": 0.05,
  "gpt-4.5-preview": 37.5,
  "gpt-4.5-preview-2025-02-27": 37.5,
  "gpt-4o": 1.25,
  "gpt-4o-2024-05-13": 2.5,
  "gpt-4o-2024-08-06": 1.25,
  "gpt-4o-2024-11-20": 1.25,
  "gpt-4o-all": 15,
  "gpt-4o-audio-preview": 1.25,
  "gpt-4o-audio-preview-2024-10-01": 1.25,
  "gpt-4o-gizmo-*": 2.5,
  "gpt-4o-mini": 0.075,
  "gpt-4o-mini-2024-07-18": 0.075,
  "gpt-4o-mini-realtime-preview": 0.3,
  "gpt-4o-mini-realtime-preview-2024-12-17": 0.3,
  "gpt-4o-realtime-preview": 2.5,
  "gpt-4o-realtime-preview-2024-10-01": 2.5,
  "gpt-4o-realtime-preview-2024-12-17": 2.5,
  "gpt-5": 0.625,
  "gpt-5-2025-08-07": 0.625,
  "gpt-5-chat-latest": 0.625,
  "gpt-5-mini": 0.125,
  "gpt-5-mini-2025-08-07": 0.125,
  "gpt-5-nano": 0.025,
  "gpt-5-nano-2025-08-07": 0.025,
  "gpt-image-1": 2.5,
  "grok-2": 1,
  "grok-2-vision": 1,
  "grok-3-beta": 1.5,
  "grok-3-fast-beta": 2.5,
  "grok-3-mini-beta": 0.15,
  "grok-3-mini-fast-beta": 0.3,
  "grok-beta": 2.5,
  "grok-vision-beta": 2.5,
  "hunyuan": 7.143,
  "llama-3-sonar-large-32k-chat": 0,
  "llama-3-sonar-large-32k-online": 0,
  "llama-3-sonar-small-32k-chat": 0.1,
  "llama-3-sonar-small-32k-online": 0.1,
  "NousResearch/Hermes-4-405B-FP8": 0.8,
  "o1": 7.5,
  "o1-2024-12-17": 7.5,
  "o1-mini": 0.55,
  "o1-mini-2024-09-12": 0.55,
  "o1-preview": 7.5,
  "o1-preview-2024-09-12": 7.5,
  "o1-pro": 75,
  "o1-pro-2025-03-19": 75,
  "o3": 1,
  "o3-2025-04-16": 1,
  "o3-deep-research": 5,
  "o3-deep-research-2025-06-26": 5,
  "o3-mini": 0.55,
  "o3-mini-2025-01-31": 0.55,
  "o3-mini-2025-01-31-high": 0.55,
  "o3-mini-2025-01-31-low": 0.55,
  "o3-mini-2025-01-31-medium": 0.55,
  "o3-mini-high": 0.55,
  "o3-mini-low": 0.55,
  "o3-mini-medium": 0.55,
  "o3-pro": 10,
  "o3-pro-2025-06-10": 10,
  "o4-mini": 0.55,
  "o4-mini-2025-04-16": 0.55,
  "o4-mini-deep-research": 1,
  "o4-mini-deep-research-2025-06-26": 1,
  "openai/gpt-oss-120b": 0.5,
  "PaLM-2": 1,
  "qwen-plus": 10,
  "qwen-turbo": 0.8572,
  "Qwen/Qwen3-235B-A22B-Instruct-2507": 0.3,
  "Qwen/Qwen3-235B-A22B-Thinking-2507": 0.6,
  "Qwen/Qwen3-Coder-480B-A35B-Instruct-FP8": 0.8,
  "qwen3-vl:8b-instruct-q4_k_m": 0.9072,
  "semantic_similarity_s1_v1": 0.0715,
  "SparkDesk-v1.1": 1.2858,
  "SparkDesk-v2.1": 1.2858,
  "SparkDesk-v3.1": 1.2858,
  "SparkDesk-v3.5": 1.2858,
  "SparkDesk-v4.0": 1.2858,
  "tao-8k": 0.13698630137,
  "text-ada-001": 0.2,
  "text-babbage-001": 0.25,
  "text-curie-001": 1,
  "text-davinci-edit-001": 10,
  "text-embedding-004": 0.001,
  "text-embedding-3-large": 0.065,
  "text-embedding-3-small": 0.01,
  "text-embedding-ada-002": 0.05,
  "text-embedding-v1": 0.05,
  "text-moderation-latest": 0.1,
  "text-moderation-stable": 0.1,
  "text-search-ada-doc-001": 10,
  "tts-1": 7.5,
  "tts-1-1106": 7.5,
  "tts-1-hd": 15,
  "tts-1-hd-1106": 15,
  "whisper-1": 15,
  "yi-34b-chat-0205": 0.18,
  "yi-34b-chat-200k": 0.864,
  "yi-large": 1.369863013698,
  "yi-large-preview": 1.369863013698,
  "yi-large-rag": 1.712328767123,
  "yi-large-rag-preview": 1.712328767123,
  "yi-large-turbo": 0.821917808219,
  "yi-medium": 0.171232876713,
  "yi-medium-200k": 0.821917808219,
  "yi-spark": 0.068493150685,
  "yi-vision": 0.410958904109,
  "yi-vl-plus": 0.432,
  "zai-org/GLM-4.5-FP8": 0.8
}');
INSERT INTO `options` VALUES ('CreateCacheRatio', '{
  "deepseek-v4-flash": 1,
  "360GPT_S2_V9": 1.102292768959,
  "claude-3-5-haiku-20241022": 1.25,
  "claude-3-5-sonnet-20240620": 1.25,
  "claude-3-5-sonnet-20241022": 1.25,
  "claude-3-7-sonnet-20250219": 1.25,
  "claude-3-7-sonnet-20250219-thinking": 1.25,
  "claude-3-haiku-20240307": 1.25,
  "claude-3-opus-20240229": 1.25,
  "claude-3-sonnet-20240229": 1.25,
  "claude-haiku-4-5-20251001": 1.25,
  "claude-opus-4-1-20250805": 1.25,
  "claude-opus-4-20250514": 1.25,
  "claude-opus-4-20250514-thinking": 1.25,
  "claude-opus-4-5-20251101": 1.25,
  "claude-opus-4-5-20251101-thinking": 1.25,
  "claude-opus-4-6": 1.25,
  "claude-opus-4-6-high": 1.25,
  "claude-opus-4-6-low": 1.25,
  "claude-opus-4-6-max": 1.25,
  "claude-opus-4-6-medium": 1.25,
  "claude-opus-4-6-thinking": 1.25,
  "claude-opus-4-7": 1.25,
  "claude-opus-4-7-high": 1.25,
  "claude-opus-4-7-low": 1.25,
  "claude-opus-4-7-max": 1.25,
  "claude-opus-4-7-medium": 1.25,
  "claude-opus-4-7-thinking": 1.25,
  "claude-opus-4-7-xhigh": 1.25,
  "claude-sonnet-4-20250514": 1.25,
  "claude-sonnet-4-20250514-thinking": 1.25,
  "claude-sonnet-4-5-20250929": 1.25,
  "claude-sonnet-4-5-20250929-thinking": 1.25
}');
INSERT INTO `options` VALUES ('CacheRatio', '{
  "deepseek-v4-flash": 1,
  "360GPT_S2_V9": 1.102292768959,
  "claude-3-5-haiku-20241022": 0.1,
  "claude-3-5-sonnet-20240620": 0.1,
  "claude-3-5-sonnet-20241022": 0.1,
  "claude-3-7-sonnet-20250219": 0.1,
  "claude-3-7-sonnet-20250219-thinking": 0.1,
  "claude-3-haiku-20240307": 0.1,
  "claude-3-opus-20240229": 0.1,
  "claude-3-sonnet-20240229": 0.1,
  "claude-haiku-4-5-20251001": 0.1,
  "claude-opus-4-1-20250805": 0.1,
  "claude-opus-4-1-20250805-thinking": 0.1,
  "claude-opus-4-20250514": 0.1,
  "claude-opus-4-20250514-thinking": 0.1,
  "claude-opus-4-5-20251101": 0.1,
  "claude-opus-4-5-20251101-thinking": 0.1,
  "claude-opus-4-6": 0.1,
  "claude-opus-4-6-high": 0.1,
  "claude-opus-4-6-low": 0.1,
  "claude-opus-4-6-max": 0.1,
  "claude-opus-4-6-medium": 0.1,
  "claude-opus-4-6-thinking": 0.1,
  "claude-opus-4-7": 0.1,
  "claude-opus-4-7-high": 0.1,
  "claude-opus-4-7-low": 0.1,
  "claude-opus-4-7-max": 0.1,
  "claude-opus-4-7-medium": 0.1,
  "claude-opus-4-7-thinking": 0.1,
  "claude-opus-4-7-xhigh": 0.1,
  "claude-sonnet-4-20250514": 0.1,
  "claude-sonnet-4-20250514-thinking": 0.1,
  "claude-sonnet-4-5-20250929": 0.1,
  "claude-sonnet-4-5-20250929-thinking": 0.1,
  "deepseek-chat": 0.25,
  "deepseek-coder": 0.25,
  "deepseek-reasoner": 0.25,
  "gemini-3-flash-preview": 0.1,
  "gemini-3-pro-preview": 0.1,
  "gemini-3.1-pro-preview": 0.1,
  "gpt-4": 0.5,
  "gpt-4.1": 0.25,
  "gpt-4.1-mini": 0.25,
  "gpt-4.1-nano": 0.25,
  "gpt-4.5-preview": 0.5,
  "gpt-4.5-preview-2025-02-27": 0.5,
  "gpt-4o": 0.5,
  "gpt-4o-2024-08-06": 0.5,
  "gpt-4o-2024-11-20": 0.5,
  "gpt-4o-mini": 0.5,
  "gpt-4o-mini-2024-07-18": 0.5,
  "gpt-4o-mini-realtime-preview": 0.5,
  "gpt-4o-realtime-preview": 0.5,
  "gpt-5": 0.1,
  "gpt-5-2025-08-07": 0.1,
  "gpt-5-chat-latest": 0.1,
  "gpt-5-mini": 0.1,
  "gpt-5-mini-2025-08-07": 0.1,
  "gpt-5-nano": 0.1,
  "gpt-5-nano-2025-08-07": 0.1,
  "o1": 0.5,
  "o1-2024-12-17": 0.5,
  "o1-mini": 0.5,
  "o1-mini-2024-09-12": 0.5,
  "o1-preview": 0.5,
  "o1-preview-2024-09-12": 0.5,
  "o3-mini": 0.5,
  "o3-mini-2025-01-31": 0.5
}');
INSERT INTO `options` VALUES ('AudioRatio', '{
  "deepseek-v4-flash": 1.5,
  "360GPT_S2_V9": 1.102292768959,
  "gpt-4o-audio-preview": 16,
  "gpt-4o-mini-audio-preview": 66.67,
  "gpt-4o-mini-realtime-preview": 16.67,
  "gpt-4o-realtime-preview": 8
}');

-- ----------------------------
-- Table structure for passkey_credentials
-- ----------------------------
DROP TABLE IF EXISTS `passkey_credentials`;
CREATE TABLE `passkey_credentials` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `credential_id` varchar(512) CHARACTER SET utf8 NOT NULL,
  `public_key` text CHARACTER SET utf8 NOT NULL,
  `attestation_type` varchar(255) CHARACTER SET utf8,
  `aa_guid` varchar(512) CHARACTER SET utf8,
  `sign_count` bigint(20) DEFAULT 0,
  `clone_warning` tinyint(1),
  `user_present` tinyint(1),
  `user_verified` tinyint(1),
  `backup_eligible` tinyint(1),
  `backup_state` tinyint(1),
  `transports` text CHARACTER SET utf8,
  `attachment` varchar(32) CHARACTER SET utf8,
  `last_used_at` datetime,
  `created_at` datetime,
  `updated_at` datetime,
  `deleted_at` datetime,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of passkey_credentials
-- ----------------------------

-- ----------------------------
-- Table structure for perf_metrics
-- ----------------------------
DROP TABLE IF EXISTS `perf_metrics`;
CREATE TABLE `perf_metrics` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `model_name` varchar(128) CHARACTER SET utf8,
  `group` varchar(64) CHARACTER SET utf8,
  `bucket_ts` bigint(20),
  `request_count` bigint(20) DEFAULT 0,
  `success_count` bigint(20) DEFAULT 0,
  `total_latency_ms` bigint(20) DEFAULT 0,
  `ttft_sum_ms` bigint(20) DEFAULT 0,
  `ttft_count` bigint(20) DEFAULT 0,
  `output_tokens` bigint(20) DEFAULT 0,
  `generation_ms` bigint(20) DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of perf_metrics
-- ----------------------------
INSERT INTO `perf_metrics` VALUES (1, 'deepseek-chat', 'default', 1779238800, 1, 1, 748, 81, 1, 15, 666);
INSERT INTO `perf_metrics` VALUES (2, 'deepseek-chat', 'default', 1779242400, 1, 1, 1669, 101, 1, 59, 1568);
INSERT INTO `perf_metrics` VALUES (3, 'qwen3-vl:8b-instruct-q4_k_m', 'default', 1779256800, 1, 1, 3531, 0, 0, 36, 3531);
INSERT INTO `perf_metrics` VALUES (4, 'deepseek-v4-flash', 'default', 1779267600, 1, 1, 4504, 87, 1, 232, 4416);

-- ----------------------------
-- Table structure for prefill_groups
-- ----------------------------
DROP TABLE IF EXISTS `prefill_groups`;
CREATE TABLE `prefill_groups` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(64) CHARACTER SET utf8 NOT NULL,
  `type` varchar(32) CHARACTER SET utf8 NOT NULL,
  `items` text CHARACTER SET utf8, -- MySQL5.0无JSON类型，改用TEXT
  `description` varchar(255) CHARACTER SET utf8,
  `created_time` bigint(20),
  `updated_time` bigint(20),
  `deleted_at` datetime,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of prefill_groups
-- ----------------------------

-- ----------------------------
-- Table structure for quota_data
-- ----------------------------
DROP TABLE IF EXISTS `quota_data`;
CREATE TABLE `quota_data` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20),
  `username` varchar(64) CHARACTER SET utf8 ,
  `model_name` varchar(64) CHARACTER SET utf8 ,
  `created_at` bigint(20),
  `token_used` bigint(20) DEFAULT 0,
  `count` bigint(20) DEFAULT 0,
  `quota` decimal(20,8) DEFAULT 0.00000000,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of quota_data
-- ----------------------------
INSERT INTO `quota_data` VALUES (1, 1, 'root', 'deepseek-chat', 1779238800, 47, 2, 6);
INSERT INTO `quota_data` VALUES (2, 1, 'root', 'deepseek-chat', 1779242400, 79, 1, 11);
INSERT INTO `quota_data` VALUES (3, 1, 'root', 'qwen3-vl:8b-instruct-q4_k_m', 1779253200, 25, 1, 23);
INSERT INTO `quota_data` VALUES (4, 3, 'yqm', 'qwen3-vl:8b-instruct-q4_k_m', 1779256800, 45, 1, 41);
INSERT INTO `quota_data` VALUES (5, 2, 'laoyu', 'deepseek-v4-flash', 1779267600, 445, 1, 445);

-- ----------------------------
-- Table structure for redemptions
-- ----------------------------
DROP TABLE IF EXISTS `redemptions`;
CREATE TABLE `redemptions` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20),
  `key` char(32) CHARACTER SET utf8,
  `status` bigint(20) DEFAULT 1,
  `name` text CHARACTER SET utf8,
  `quota` bigint(20) DEFAULT 100,
  `created_time` bigint(20),
  `redeemed_time` bigint(20),
  `used_user_id` bigint(20),
  `deleted_at` datetime,
  `expired_time` bigint(20),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of redemptions
-- ----------------------------
INSERT INTO `redemptions` VALUES (3, 1, 'a8f64b63a4a34c3cb9fa2a1b9d41c4c7', 1, 'DeepSeek邀请体验测试', 250000, 1779240747, 0, 0, NULL, 1780191132);
INSERT INTO `redemptions` VALUES (4, 1, '5145506d4d1a4b0899f226133d39d0bf', 1, 'DeepSeek邀请体验测试', 250000, 1779240747, 0, 0, NULL, 1780191132);
INSERT INTO `redemptions` VALUES (1, 1, '08980480653f442994f187e8b2dda773', 3, 'DeepSeek邀请体验测试', 250000, 1779240747, 1779241344, 2, NULL, 1780191132);
INSERT INTO `redemptions` VALUES (2, 1, 'b63129afd26a4bf1b3f78a1c6e78bd2e', 3, 'DeepSeek邀请体验测试', 250000, 1779240747, 1779257053, 3, NULL, 1780191132);

-- ----------------------------
-- Table structure for setups
-- ----------------------------
DROP TABLE IF EXISTS `setups`;
CREATE TABLE `setups` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `version` varchar(50) CHARACTER SET utf8 NOT NULL,
  `initialized_at` bigint(20) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of setups
-- ----------------------------
INSERT INTO `setups` VALUES (1, 'v1.0.0-rc.7', 1779238111);

-- ----------------------------
-- Table structure for subscription_orders
-- ----------------------------
DROP TABLE IF EXISTS `subscription_orders`;
CREATE TABLE `subscription_orders` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20),
  `plan_id` bigint(20),
  `money` decimal(10,0) DEFAULT NULL,
  `trade_no` varchar(255) CHARACTER SET utf8,
  `payment_method` varchar(50) CHARACTER SET utf8,
  `payment_provider` varchar(50) CHARACTER SET utf8 ,
  `status` text CHARACTER SET utf8,
  `create_time` bigint(20),
  `complete_time` bigint(20),
  `provider_payload` text CHARACTER SET utf8,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of subscription_orders
-- ----------------------------

-- ----------------------------
-- Table structure for subscription_plans
-- ----------------------------
DROP TABLE IF EXISTS `subscription_plans`;
CREATE TABLE `subscription_plans` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(128) CHARACTER SET utf8 NOT NULL,
  `subtitle` varchar(255) CHARACTER SET utf8 ,
  `price_amount` decimal(10,6) NOT NULL DEFAULT 0.000000,
  `currency` varchar(8) CHARACTER SET utf8 NOT NULL DEFAULT 'USD',
  `duration_unit` varchar(16) CHARACTER SET utf8 NOT NULL DEFAULT 'month',
  `duration_value` bigint(20) NOT NULL DEFAULT 1,
  `custom_seconds` bigint(20) NOT NULL DEFAULT 0,
  `enabled` tinyint(1) DEFAULT 1,
  `sort_order` bigint(20) DEFAULT 0,
  `stripe_price_id` varchar(128) CHARACTER SET utf8 ,
  `creem_product_id` varchar(128) CHARACTER SET utf8 ,
  `max_purchase_per_user` bigint(20) DEFAULT 0,
  `upgrade_group` varchar(64) CHARACTER SET utf8 ,
  `total_amount` bigint(20) NOT NULL DEFAULT 0,
  `quota_reset_period` varchar(16) CHARACTER SET utf8 DEFAULT 'never',
  `quota_reset_custom_seconds` bigint(20) DEFAULT 0,
  `created_at` bigint(20),
  `updated_at` bigint(20),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of subscription_plans
-- ----------------------------
INSERT INTO `subscription_plans` VALUES (1, '基础套餐', '基础套餐DeepSeek', 10.000000, 'USD', 'month', 1, 0, 0, 0, '', '', 0, '', 5000000, 'never', 0, 1779241949, 1779241949);

-- ----------------------------
-- Table structure for subscription_pre_consume_records
-- ----------------------------
DROP TABLE IF EXISTS `subscription_pre_consume_records`;
CREATE TABLE `subscription_pre_consume_records` (
  -- 原脚本此处未完整定义，保持空表结构
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Table structure for role
-- ----------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(64) CHARACTER SET utf8 DEFAULT NULL COMMENT '角色名称',
  `remark` varchar(255) CHARACTER SET utf8 DEFAULT NULL COMMENT '备注',
  `data_scope` int(11) DEFAULT NULL COMMENT '数据范围',
  `org_id` bigint(20) DEFAULT NULL COMMENT '机构ID',
  `project_id` bigint(20) DEFAULT NULL COMMENT '租户ID',
  `created_at` bigint(20) DEFAULT NULL COMMENT '创建时间',
  `updated_at` bigint(20) DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8 COMMENT='角色表';

-- ----------------------------
-- Records of role
-- ----------------------------
INSERT INTO `role` VALUES (1, '超级管理员', '拥有所有权限', 1, NULL, NULL, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role` VALUES (2, '普通用户', '普通用户权限', 2, NULL, NULL, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);

-- ----------------------------
-- Table structure for menu
-- ----------------------------
DROP TABLE IF EXISTS `menu`;
CREATE TABLE `menu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `pid` bigint(20) DEFAULT 0 COMMENT '上级ID，一级菜单为0',
  `name` varchar(64) CHARACTER SET utf8 DEFAULT NULL COMMENT '菜单名称',
  `url` varchar(255) CHARACTER SET utf8 DEFAULT NULL COMMENT '菜单URL',
  `authority` varchar(255) CHARACTER SET utf8 DEFAULT NULL COMMENT '授权标识',
  `type` int(11) DEFAULT 0 COMMENT '类型 0：菜单 1：按钮 2：接口',
  `open_style` int(11) DEFAULT 0 COMMENT '打开方式 0：内部 1：外部',
  `icon` varchar(64) CHARACTER SET utf8 DEFAULT NULL COMMENT '菜单图标',
  `sort` int(11) DEFAULT 0 COMMENT '排序',
  `created_at` bigint(20) DEFAULT NULL COMMENT '创建时间',
  `updated_at` bigint(20) DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8 COMMENT='菜单表';

-- ----------------------------
-- Records of menu
-- ----------------------------
INSERT INTO `menu` VALUES (1, 0, '聊天', '', '', 0, 0, 'ChatDotRound', 1, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (2, 1, '操练场', '/app/playground', '', 0, 0, 'Box', 1, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);

INSERT INTO `menu` VALUES (3, 0, '控制台', '', '', 0, 0, 'Platform', 2, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (4, 3, '数据看板', '/app/dashboard', '', 0, 0, 'TrendCharts', 1, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (5, 3, '令牌管理', '/app/tokens', '', 0, 0, 'Key', 2, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (6, 3, '使用日志', '', '', 0, 0, 'Document', 3, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (7, 6, '通用日志', '/app/usage-logs/common', '', 0, 0, 'Document', 1, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (8, 6, '任务日志', '/app/usage-logs/task', '', 0, 0, 'List', 2, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);

INSERT INTO `menu` VALUES (9, 0, '个人中心', '', '', 0, 0, 'User', 3, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (10, 9, '钱包管理', '/app/wallet', '', 0, 0, 'Wallet', 1, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (11, 9, '个人设置', '/app/profile', '', 0, 0, 'User', 2, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);

INSERT INTO `menu` VALUES (12, 0, '系统管理', '', '', 0, 0, 'Tools', 4, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (13, 12, '渠道管理', '/app/channels', '', 0, 0, 'Link', 1, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (14, 12, '订阅管理', '/app/subscriptions', '', 0, 0, 'Wallet', 2, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (15, 12, '模型管理', '/app/models/metadata', '', 0, 0, 'Goods', 3, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (28, 12, '模型定价', '/app/model-pricing', '', 0, 0, 'PriceTag', 4, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (16, 12, '兑换码管理', '/app/redemption-codes', '', 0, 0, 'Ticket', 5, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (17, 12, '用户管理', '/app/users', '', 0, 0, 'UserFilled', 6, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (18, 12, '角色管理', '/app/roles', '', 0, 0, 'UserFilled', 7, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (19, 12, '菜单管理', '/app/menus', '', 0, 0, 'Menu', 8, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (20, 12, '系统设置', '', '', 0, 0, 'Tools', 9, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (21, 20, '站点与品牌', '/app/system-settings/site', '', 0, 0, 'Tools', 1, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (22, 20, '认证设置', '/app/system-settings/auth', '', 0, 0, 'Lock', 2, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (23, 20, '账单与支付', '/app/system-settings/billing', '', 0, 0, 'Wallet', 3, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (24, 20, '模型与路由', '/app/system-settings/models', '', 0, 0, 'Box', 4, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (25, 20, '安全与限制', '/app/system-settings/security', '', 0, 0, 'Tools', 5, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (26, 20, '控制台内容', '/app/system-settings/content', '', 0, 0, 'Grid', 6, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `menu` VALUES (27, 20, '运营管理', '/app/system-settings/operations', '', 0, 0, 'Tools', 7, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);

-- ----------------------------
-- Table structure for user_role
-- ----------------------------
DROP TABLE IF EXISTS `user_role`;
CREATE TABLE `user_role` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户ID',
  `role_id` bigint(20) DEFAULT NULL COMMENT '角色ID',
  `created_at` bigint(20) DEFAULT NULL COMMENT '创建时间',
  `updated_at` bigint(20) DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8 COMMENT='用户角色关系表';

-- ----------------------------
-- Records of user_role
-- ----------------------------
INSERT INTO `user_role` VALUES (1, 1, 1, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);

-- ----------------------------
-- Table structure for role_menu
-- ----------------------------
DROP TABLE IF EXISTS `role_menu`;
CREATE TABLE `role_menu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `role_id` bigint(20) DEFAULT NULL COMMENT '角色ID',
  `menu_id` bigint(20) DEFAULT NULL COMMENT '菜单ID',
  `created_at` bigint(20) DEFAULT NULL COMMENT '创建时间',
  `updated_at` bigint(20) DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8 COMMENT='角色菜单关系表';

-- ----------------------------
-- Records of role_menu - 给超级管理员分配所有菜单
-- ----------------------------
INSERT INTO `role_menu` VALUES (1, 1, 1, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (2, 1, 2, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (3, 1, 3, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (4, 1, 4, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (5, 1, 5, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (6, 1, 6, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (7, 1, 7, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (8, 1, 8, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (9, 1, 9, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (10, 1, 10, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (11, 1, 11, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (12, 1, 12, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (13, 1, 13, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (14, 1, 14, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (15, 1, 15, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (16, 1, 16, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (17, 1, 17, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (18, 1, 18, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (19, 1, 19, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (20, 1, 20, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (21, 1, 21, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (22, 1, 22, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (23, 1, 23, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (24, 1, 24, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (25, 1, 25, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (26, 1, 26, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (27, 1, 27, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
INSERT INTO `role_menu` VALUES (28, 1, 28, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);

-- ----------------------------
-- Table structure for migration_history
-- ----------------------------
DROP TABLE IF EXISTS `migration_history`;
CREATE TABLE `migration_history` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `migration_type` varchar(100) DEFAULT NULL COMMENT '迁移类型',
  `model_name` varchar(255) DEFAULT NULL COMMENT '模型名称',
  `source_table` varchar(100) DEFAULT NULL COMMENT '源表',
  `target_table` varchar(100) DEFAULT NULL COMMENT '目标表',
  `status` int(11) DEFAULT NULL COMMENT '状态：0-失败，1-成功，2-跳过',
  `error_message` text COMMENT '错误信息',
  `data_hash` varchar(100) DEFAULT NULL COMMENT '数据哈希',
  `migrated_by` varchar(100) DEFAULT NULL COMMENT '迁移操作者',
  `created_at` bigint(20) DEFAULT NULL COMMENT '创建时间',
  `updated_at` bigint(20) DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_migration_type` (`migration_type`),
  KEY `idx_model_name` (`model_name`),
  KEY `idx_status` (`status`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='迁移历史表';

-- ----------------------------
-- Indexes for pricing table
-- ----------------------------
ALTER TABLE `pricing` ADD INDEX IF NOT EXISTS `idx_model_name` (`model_name`);
ALTER TABLE `pricing` ADD INDEX IF NOT EXISTS `idx_vendor_id` (`vendor_id`);
ALTER TABLE `pricing` ADD INDEX IF NOT EXISTS `idx_quota_type` (`quota_type`);

SET FOREIGN_KEY_CHECKS = 1;
