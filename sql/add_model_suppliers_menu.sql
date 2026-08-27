-- 供应商管理菜单
-- pid=12（系统管理），sort=4（排在模型管理 sort=3 之后）
INSERT INTO `menu` (`id`, `pid`, `name`, `url`, `authority`, `type`, `open_style`, `icon`, `sort`, `created_at`, `updated_at`, `deleted`) VALUES
(102, 12, '供应商管理', '/app/suppliers', '', 0, 0, 'Box', 4, NOW(), NOW(), 0);

-- 授予超级管理员（role_id=1）访问权限
INSERT INTO `role_menu` (`id`, `role_id`, `menu_id`, `created_at`, `updated_at`, `deleted`) VALUES
(501, 1, 102, NOW(), NOW(), 0);
