-- 添加充值订单菜单
INSERT INTO `menu` (`id`, `pid`, `name`, `url`, `authority`, `type`, `open_style`, `icon`, `sort`, `created_at`, `updated_at`, `deleted`) 
VALUES (34, 12, '充值订单', '/app/recharge-orders', '', 0, 0, 'Money', 10, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);

-- 给超级管理员分配充值订单菜单
INSERT INTO `role_menu` (`role_id`, `menu_id`, `created_at`, `updated_at`, `deleted`) 
VALUES (1, 34, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
