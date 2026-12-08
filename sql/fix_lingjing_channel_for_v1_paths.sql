-- 增量修复：灵境 base_url 多写了 /v1，平台转发时会拼出 /v1/v1/...
-- 作用：对话/生图渠道去掉 /v1；视频任务补一个 SEEDANCE 类型渠道
-- 可重复执行

UPDATE `channels`
SET `base_url` = 'https://ai.ljvideo.cn/api/open',
    `remark` = '灵境对话/生图：聊天与图片路径自带 /v1，base_url 只能到 /api/open；价格同步走 /api/ratio_config',
    `updated_at` = UNIX_TIMESTAMP()
WHERE `name` = '灵境上游（占位）' AND `deleted` = b'0';

INSERT INTO `channels` (`type`,`key`,`status`,`name`,`weight`,`base_url`,`models`,`group`,`priority`,`auto_ban`,`remark`,`created_at`,`updated_at`,`deleted`)
SELECT 59, 'REPLACE_ME_LINGJING_KEY', 0, '灵境视频任务（占位）', 0,
       'https://ai.ljvideo.cn', '', 'default', 0, 0,
       '灵境视频：type=59(SEEDANCE)，OpenAIAdaptor 会拼成 https://ai.ljvideo.cn/api/v3/...', UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `channels` WHERE `name` = '灵境视频任务（占位）' AND `deleted` = b'0');
