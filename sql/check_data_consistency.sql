-- F8 数据一致性治理：只读校验脚本
-- 运行方式：mysql -h... -u... -p newapi_local < check_data_consistency.sql
-- 输出为 3 个结果集，每张表返回 issue_count；issue_count=0 表示该维度一致。

-- 1) 定价表中有价格但无可用渠道的模型
SELECT 'pricing_without_channel' AS check_item, COUNT(*) AS issue_count
FROM pricing p
WHERE p.deleted = 0
  AND NOT EXISTS (
    SELECT 1 FROM channels c
    WHERE c.deleted = 0 AND c.status = 1
      AND FIND_IN_SET(p.model_name, REPLACE(c.models, ' ', '')) > 0
  );

-- 2) abilities 指向已删除渠道
SELECT 'abilities_orphan_channel' AS check_item, COUNT(*) AS issue_count
FROM abilities a
JOIN channels c ON a.channel_id = c.id
WHERE c.deleted = 1;

-- 3) 启用渠道的模型未在 models 表登记
SELECT 'channel_model_not_in_models' AS check_item, COUNT(*) AS issue_count
FROM (
  SELECT DISTINCT TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(c.models, ',', n), ',', -1)) AS model
  FROM channels c
  JOIN (SELECT 1 n UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5
        UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9 UNION ALL SELECT 10) nums
  ON CHAR_LENGTH(c.models) - CHAR_LENGTH(REPLACE(c.models, ',', '')) >= n - 1
  WHERE c.deleted = 0 AND c.status = 1
) cm
WHERE cm.model <> '' AND NOT EXISTS (
  SELECT 1 FROM models m WHERE m.deleted = 0 AND m.model_name = cm.model
);
