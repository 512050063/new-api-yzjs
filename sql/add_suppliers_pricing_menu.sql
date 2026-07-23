-- 添加供应商模型定价菜单
INSERT INTO `menu` (`id`, `pid`, `name`, `url`, `authority`, `type`, `open_style`, `icon`, `sort`, `created_at`, `updated_at`, `deleted`) 
VALUES (29, 12, '供应商模型定价', '/app/suppliers-pricing', '', 0, 0, 'Coin', 5, SYSDATE(), SYSDATE(), 0);

-- 给超级管理员分配供应商模型定价菜单
INSERT INTO `role_menu` (`role_id`, `menu_id`, `created_at`, `updated_at`, `deleted`) 
VALUES (1, 29, SYSDATE(), SYSDATE(), 0);
