-- Keep quota_data.quota precision aligned with Java BigDecimal fields and dashboard amount aggregation.
ALTER TABLE `quota_data`
    MODIFY COLUMN quota DECIMAL(20,8) DEFAULT 0.00000000;
