-- 为 tiered_pricing_tier 表增加缓存写入/读取价格字段
ALTER TABLE `tiered_pricing_tier`
    ADD COLUMN `cache_write_price` decimal(18, 6) NULL DEFAULT NULL COMMENT '缓存写入价格 元/MToken' AFTER `unit_price`,
    ADD COLUMN `cache_read_price` decimal(18, 6) NULL DEFAULT NULL COMMENT '缓存读取价格 元/MToken' AFTER `cache_write_price`;
