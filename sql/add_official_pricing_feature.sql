-- ============================================================
-- 官方模型定价功能 · 数据库变更
-- 目标库：newapi1（或当前实际库）
-- 说明：
--   1) 为 tiered_pricing 主表新增 official_ref_id 列，用于「记录引用模式」关联官方参考定价
--   2) 新增「官方模型定价」菜单及超级管理员授权
-- 幂等性：
--   - ALTER 使用 ADD COLUMN，重复执行会因列已存在而报错（符合预期，仅需执行一次）
--   - 菜单 INSERT 固定 id=103 / role_menu id=502，重复执行会因主键冲突报错（仅需执行一次）
-- ============================================================

ALTER TABLE `tiered_pricing`
  ADD COLUMN `official_ref_id` BIGINT NULL COMMENT '关联的官方参考定价主表ID(pricing_scope=-1)' AFTER `channel_id`;

-- 官方模型定价菜单：pid=12（系统管理），sort=9（紧随策略统计 sort=8 之后）
INSERT INTO `menu` (`id`, `pid`, `name`, `url`, `authority`, `type`, `open_style`, `icon`, `sort`, `created_at`, `updated_at`, `deleted`) VALUES
(103, 12, '官方模型定价', '/app/official-pricing', '', 0, 0, 'PriceTag', 9, NOW(), NOW(), 0);

-- 授予超级管理员（role_id=1）访问权限
INSERT INTO `role_menu` (`id`, `role_id`, `menu_id`, `created_at`, `updated_at`, `deleted`) VALUES
(502, 1, 103, NOW(), NOW(), 0);
