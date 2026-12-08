-- 三家上游平台的占位配置（仅用于跑通流程）
-- 执行顺序：create_price_sync_tables.sql -> create_task_plugin_table.sql
--          -> add_task_plugin_adapter_columns.sql -> 本文件
--
-- 【需要你填的内容】把下面 3 个 REPLACE_ME_* 换成真实密钥：
--   1. REPLACE_ME_LINGJING_KEY  灵境 API Key（同时用于渠道与价格同步账号价）
--   2. REPLACE_ME_YUANQI_KEY    元启 sk- 密钥
--   3. REPLACE_ME_KANHAI_KEY    看海完整密钥（形如 koko_live_xxx，必须是本站 API 管理里生成的完整串）
-- 占位渠道默认 status=0（禁用），填好真实密钥后再改为 1 启用；任务插件按 channel_id 直接取账号，不受该状态影响。

-- ① 灵境：OpenAI 兼容渠道 + 倍率价格来源
INSERT INTO `channels` (`type`,`key`,`status`,`name`,`weight`,`base_url`,`models`,`group`,`priority`,`auto_ban`,`remark`,`created_at`,`updated_at`,`deleted`)
SELECT 1, 'REPLACE_ME_LINGJING_KEY', 0, '灵境上游（占位）', 0,
       'https://ai.ljvideo.cn/api/open', '', 'default', 0, 0,
       '灵境对话/生图：聊天与图片路径自带 /v1，base_url 只能到 /api/open；价格同步走 /api/ratio_config', UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `channels` WHERE `name` = '灵境上游（占位）' AND `deleted` = b'0');

-- 灵境视频任务单独渠道：/v3/contents/generations/tasks 需要 SEEDANCE 类型拼接 /api 前缀
INSERT INTO `channels` (`type`,`key`,`status`,`name`,`weight`,`base_url`,`models`,`group`,`priority`,`auto_ban`,`remark`,`created_at`,`updated_at`,`deleted`)
SELECT 59, 'REPLACE_ME_LINGJING_KEY', 0, '灵境视频任务（占位）', 0,
       'https://ai.ljvideo.cn', '', 'default', 0, 0,
       '灵境视频：type=59(SEEDANCE)，OpenAIAdaptor 会拼成 https://ai.ljvideo.cn/api/v3/...', UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `channels` WHERE `name` = '灵境视频任务（占位）' AND `deleted` = b'0');

INSERT INTO `price_source` (`name`,`type`,`base_url`,`endpoint_type`,`enabled`,`extra_config`,`created_at`,`updated_at`,`deleted`)
SELECT '灵境倍率价（占位）', 'custom', 'https://ai.ljvideo.cn/api/ratio_config', 'ratio_config', 1,
       JSON_OBJECT('apiKey', 'REPLACE_ME_LINGJING_KEY'), UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0
WHERE NOT EXISTS (SELECT 1 FROM `price_source` WHERE `name` = '灵境倍率价（占位）' AND `deleted` = 0);

-- ② 元启：聊天走 OpenAI/Anthropic/Gemini 渠道；媒体走 yuanqi_media 适配器
INSERT INTO `channels` (`type`,`key`,`status`,`name`,`weight`,`base_url`,`models`,`group`,`priority`,`auto_ban`,`remark`,`created_at`,`updated_at`,`deleted`)
SELECT 1, 'REPLACE_ME_YUANQI_KEY', 0, '元启上游（占位）', 0,
       'https://api.lk888.ai', '', 'default', 0, 0,
       '元启：聊天协议兼容；媒体任务由 yuanqi_media 插件复用本渠道密钥', UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `channels` WHERE `name` = '元启上游（占位）' AND `deleted` = b'0');

SET @yuanqi_channel_id := (SELECT `id` FROM `channels` WHERE `name` = '元启上游（占位）' AND `deleted` = b'0' LIMIT 1);

INSERT INTO `task_plugin` (`plugin_key`,`name`,`description`,`models`,`usage_fields`,`billing_expr`,`status_endpoint`,`adapter_type`,`channel_id`,`create_endpoint`,`extra_config`,`enabled`,`version`,`created_at`,`updated_at`,`deleted`)
SELECT 'yuanqi-media', '元启媒体生成', 'POST /v1/media/generate + GET /v1/skills/task-status',
       '', '{"task_id":"string","state":"string","is_final":"boolean","result_urls":"array","cost":"number"}', NULL,
       '/v1/skills/task-status', 'yuanqi_media', @yuanqi_channel_id, '/v1/media/generate',
       JSON_OBJECT('notify_url', ''), 1, '1.0', UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0
WHERE NOT EXISTS (SELECT 1 FROM `task_plugin` WHERE `plugin_key` = 'yuanqi-media' AND `deleted` = 0);

-- ③ 看海：私有任务型 API，base_url 必须带 /openapi/v1
INSERT INTO `channels` (`type`,`key`,`status`,`name`,`weight`,`base_url`,`models`,`group`,`priority`,`auto_ban`,`remark`,`created_at`,`updated_at`,`deleted`)
SELECT 1, 'REPLACE_ME_KANHAI_KEY', 0, '看海上游（占位）', 0,
       'https://yioapp.top/openapi/v1', '', 'default', 0, 0,
       '看海：密钥必须是本站 API 管理生成的完整 koko_live_ 串', UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `channels` WHERE `name` = '看海上游（占位）' AND `deleted` = b'0');

SET @kanhai_channel_id := (SELECT `id` FROM `channels` WHERE `name` = '看海上游（占位）' AND `deleted` = b'0' LIMIT 1);

INSERT INTO `task_plugin` (`plugin_key`,`name`,`description`,`models`,`usage_fields`,`billing_expr`,`status_endpoint`,`adapter_type`,`channel_id`,`create_endpoint`,`extra_config`,`enabled`,`version`,`created_at`,`updated_at`,`deleted`)
SELECT 'kanhai-video', '看海视频任务', 'POST /videos + GET /videos/{id}',
       '', '{"id":"string","status":"string","video_url":"string","points":"number"}', NULL,
       '/videos/{id}', 'kanhai_video', @kanhai_channel_id, '/videos',
       NULL, 1, '1.0', UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0
WHERE NOT EXISTS (SELECT 1 FROM `task_plugin` WHERE `plugin_key` = 'kanhai-video' AND `deleted` = 0);
