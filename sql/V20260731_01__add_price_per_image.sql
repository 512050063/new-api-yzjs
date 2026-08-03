-- ============================================================
-- V20260731_01__add_price_per_image.sql
-- 阶梯定价分辨率表 tiered_pricing_resolution 扩展 price_per_image 字段
-- ============================================================

-- 判空：使用存储过程检查列是否存在后再 ADD
DELIMITER $$

DROP PROCEDURE IF EXISTS add_column_if_not_exists$$

CREATE PROCEDURE add_column_if_not_exists(
    IN table_name VARCHAR(128),
    IN column_name VARCHAR(128),
    IN column_def TEXT
)
BEGIN
    DECLARE col_exists INT;
    SELECT COUNT(*) INTO col_exists
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = table_name
      AND COLUMN_NAME = column_name;

    IF col_exists = 0 THEN
        SET @sql = CONCAT('ALTER TABLE ', table_name, ' ADD COLUMN ', column_name, ' ', column_def);
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$

DELIMITER ;

-- 添加新字段
CALL add_column_if_not_exists('tiered_pricing_resolution', 'price_per_image', 'DECIMAL(18,6) DEFAULT NULL COMMENT ''单张图片价格(元/张), image_output 类型使用''');

-- 清理临时存储过程
DROP PROCEDURE IF EXISTS add_column_if_not_exists;

-- ============================================================
-- ROLLBACK（注释，需手动执行）：
-- ============================================================
-- ALTER TABLE tiered_pricing_resolution DROP COLUMN IF EXISTS price_per_image;
