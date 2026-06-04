-- 添加模型定价菜单
INSERT INTO `menu` (`id`, `pid`, `name`, `url`, `authority`, `type`, `open_style`, `icon`, `sort`, `created_at`, `updated_at`, `deleted`) 
VALUES (28, 12, '模型定价', '/app/model-pricing', '', 0, 0, 'PriceTag', 4, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);

-- 给超级管理员分配模型定价菜单
INSERT INTO `role_menu` (`role_id`, `menu_id`, `created_at`, `updated_at`, `deleted`) 
VALUES (1, 28, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
