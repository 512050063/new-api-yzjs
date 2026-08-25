-- 策略统计菜单
-- pid=12（系统管理），sort=8（排在渠道阶梯模型定价 sort=7 之后）
INSERT INTO `menu` (`id`, `pid`, `name`, `url`, `authority`, `type`, `open_style`, `icon`, `sort`, `created_at`, `updated_at`, `deleted`) VALUES
(101, 12, '策略统计', '/app/strategy-statistics', '', 0, 0, 'DataLine', 8, NOW(), NOW(), 0);

-- 授予超级管理员（role_id=1）访问权限
INSERT INTO `role_menu` (`id`, `role_id`, `menu_id`, `created_at`, `updated_at`, `deleted`) VALUES
(500, 1, 101, NOW(), NOW(), 0);
