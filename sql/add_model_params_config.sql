-- 模型参数配置 - 建表脚本

-- 分组表
DROP TABLE IF EXISTS `model_groups`;
CREATE TABLE `model_groups` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(255) CHARACTER SET utf8 NOT NULL COMMENT '分组名称',
  `created_at` bigint(20) DEFAULT NULL COMMENT '创建时间',
  `updated_at` bigint(20) DEFAULT NULL COMMENT '更新时间',
  `deleted` int(1) DEFAULT 0 COMMENT '删除标记 0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='模型分组表';

-- 供应商表
DROP TABLE IF EXISTS `model_suppliers`;
CREATE TABLE `model_suppliers` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(255) CHARACTER SET utf8 NOT NULL COMMENT '供应商名称',
  `created_at` bigint(20) DEFAULT NULL COMMENT '创建时间',
  `updated_at` bigint(20) DEFAULT NULL COMMENT '更新时间',
  `deleted` int(1) DEFAULT 0 COMMENT '删除标记 0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='模型供应商表';

-- 模型标签表
DROP TABLE IF EXISTS `model_tags`;
CREATE TABLE `model_tags` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(255) CHARACTER SET utf8 NOT NULL COMMENT '标签名称',
  `created_at` bigint(20) DEFAULT NULL COMMENT '创建时间',
  `updated_at` bigint(20) DEFAULT NULL COMMENT '更新时间',
  `deleted` int(1) DEFAULT 0 COMMENT '删除标记 0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='模型标签表';

-- 添加模型参数配置菜单
INSERT INTO `menu` (`id`, `pid`, `name`, `url`, `authority`, `type`, `open_style`, `icon`, `sort`, `created_at`, `updated_at`, `deleted`) 
VALUES (29, 12, '模型参数配置', '/app/model-params-config', '', 0, 0, 'PriceTag', 5, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);

-- 给超级管理员分配模型参数配置菜单
INSERT INTO `role_menu` (`role_id`, `menu_id`, `created_at`, `updated_at`, `deleted`) 
VALUES (1, 29, UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0);
