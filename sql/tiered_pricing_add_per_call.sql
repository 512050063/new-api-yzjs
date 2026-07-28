-- 按次收费功能新增字段
ALTER TABLE `tiered_pricing`
ADD COLUMN `per_call_price` decimal(18,6) DEFAULT NULL COMMENT '按次单价(元/次)' AFTER `pricing_mode`;
