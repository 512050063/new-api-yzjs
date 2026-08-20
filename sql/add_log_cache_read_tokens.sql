-- logs 表新增缓存读取 Token 量字段（配合 tiered_pricing_tier.cache_read_price 缓存读取计费）
ALTER TABLE logs ADD COLUMN cache_read_tokens bigint(20) NULL DEFAULT 0 COMMENT '缓存读取Token';