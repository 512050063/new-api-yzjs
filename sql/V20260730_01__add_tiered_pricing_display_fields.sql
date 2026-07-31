-- ============================================================
-- V20260730_01__add_tiered_pricing_display_fields.sql
-- 阶梯定价主表 tiered_pricing 扩展 6 个展示字段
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

-- 依次添加 6 个新字段
CALL add_column_if_not_exists('tiered_pricing', 'model_icon', 'VARCHAR(500) COMMENT ''模型Logo图片URL(MinIO路径)''');
CALL add_column_if_not_exists('tiered_pricing', 'context_length', 'BIGINT COMMENT ''最大上下文长度Token数''');
CALL add_column_if_not_exists('tiered_pricing', 'input_modalities', 'VARCHAR(100) COMMENT ''输入模态逗号分隔text/image/audio/video/file''');
CALL add_column_if_not_exists('tiered_pricing', 'output_modalities', 'VARCHAR(100) COMMENT ''输出模态逗号分隔''');
CALL add_column_if_not_exists('tiered_pricing', 'capabilities', 'VARCHAR(255) COMMENT ''能力标签逗号分隔''');
CALL add_column_if_not_exists('tiered_pricing', 'batch_limit', 'INT COMMENT ''单次批量上限张次''');

-- 清理临时存储过程
DROP PROCEDURE IF EXISTS add_column_if_not_exists;

-- ============================================================
-- ROLLBACK（注释，需手动执行）：
-- ============================================================
-- ALTER TABLE tiered_pricing DROP COLUMN IF EXISTS model_icon;
-- ALTER TABLE tiered_pricing DROP COLUMN IF EXISTS context_length;
-- ALTER TABLE tiered_pricing DROP COLUMN IF EXISTS input_modalities;
-- ALTER TABLE tiered_pricing DROP COLUMN IF EXISTS output_modalities;
-- ALTER TABLE tiered_pricing DROP COLUMN IF EXISTS capabilities;
-- ALTER TABLE tiered_pricing DROP COLUMN IF EXISTS batch_limit;
