-- 添加阶梯模型定价菜单
INSERT INTO `menu` (`id`, `pid`, `name`, `url`, `authority`, `type`, `open_style`, `icon`, `sort`, `created_at`, `updated_at`, `deleted`) 
VALUES (30, 12, '阶梯模型定价', '/app/tiered-pricing', '', 0, 0, 'PriceTag', 6, SYSDATE(), SYSDATE(), 0);

-- 给超级管理员分配阶梯模型定价菜单
INSERT INTO `role_menu` (`role_id`, `menu_id`, `created_at`, `updated_at`, `deleted`) 
VALUES (1, 30, SYSDATE(), SYSDATE(), 0);
