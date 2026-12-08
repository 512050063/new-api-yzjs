-- F8 数据一致性治理：修复"启用渠道的模型未在 models 表登记"
-- 幂等脚本：仅插入缺失记录，不修改已有数据。
-- 执行前建议先备份，并先用 check_data_consistency.sql 确认问题存在。

INSERT INTO models (model_name, description, icon, status, created_at, updated_at, deleted)
SELECT DISTINCT
  TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(c.models, ',', n), ',', -1)) AS model_name,
  NULL, NULL, 1,
  UNIX_TIMESTAMP(), UNIX_TIMESTAMP(), 0
FROM channels c
JOIN (SELECT 1 n UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5
      UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9 UNION ALL SELECT 10) nums
  ON CHAR_LENGTH(c.models) - CHAR_LENGTH(REPLACE(c.models, ',', '')) >= n - 1
WHERE c.deleted = 0 AND c.status = 1
  AND TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(c.models, ',', n), ',', -1)) <> ''
  AND NOT EXISTS (
    SELECT 1 FROM models m
    WHERE m.deleted = 0
      AND m.model_name = TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(c.models, ',', n), ',', -1))
  );
