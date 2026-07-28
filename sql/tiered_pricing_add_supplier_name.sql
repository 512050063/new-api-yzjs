-- 供应商名称字段新增
ALTER TABLE `tiered_pricing`
ADD COLUMN `supplier_name` varchar(128) CHARACTER SET utf8 DEFAULT NULL COMMENT '供应商名称' AFTER `business_scenario`;
