-- 添加支付设置菜单
INSERT INTO `menu` (`id`, `pid`, `name`, `url`, `authority`, `type`, `open_style`, `icon`, `sort`, `created_at`, `updated_at`, `deleted`) 
VALUES (30, 12, '支付设置', '', '', 0, 0, 'Money', 10, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);

INSERT INTO `menu` (`id`, `pid`, `name`, `url`, `authority`, `type`, `open_style`, `icon`, `sort`, `created_at`, `updated_at`, `deleted`) 
VALUES (31, 30, '微信设置', '/app/payment-settings/wechat', '', 0, 0, 'ChatDotRound', 1, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);

INSERT INTO `menu` (`id`, `pid`, `name`, `url`, `authority`, `type`, `open_style`, `icon`, `sort`, `created_at`, `updated_at`, `deleted`) 
VALUES (32, 30, '支付宝设置', '/app/payment-settings/alipay', '', 0, 0, 'Wallet', 2, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);

INSERT INTO `menu` (`id`, `pid`, `name`, `url`, `authority`, `type`, `open_style`, `icon`, `sort`, `created_at`, `updated_at`, `deleted`) 
VALUES (33, 30, '微信支付配置', '/app/payment-settings/wechat-payment', '', 0, 0, 'Money', 3, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);

-- 给超级管理员分配支付设置菜单
INSERT INTO `role_menu` (`role_id`, `menu_id`, `created_at`, `updated_at`, `deleted`) 
VALUES (1, 30, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);

INSERT INTO `role_menu` (`role_id`, `menu_id`, `created_at`, `updated_at`, `deleted`) 
VALUES (1, 31, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);

INSERT INTO `role_menu` (`role_id`, `menu_id`, `created_at`, `updated_at`, `deleted`) 
VALUES (1, 32, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);

INSERT INTO `role_menu` (`role_id`, `menu_id`, `created_at`, `updated_at`, `deleted`) 
VALUES (1, 33, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
