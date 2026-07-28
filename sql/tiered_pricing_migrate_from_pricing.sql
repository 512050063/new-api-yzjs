-- ============================================================================
-- 老定价表(pricing) 数据迁移到新阶梯定价表(tiered_pricing)
-- ============================================================================

-- 1. 迁移主表数据
INSERT INTO `tiered_pricing` (
    `id`,
    `model_name`,
    `model_id`,
    `model_category`,
    `model_version`,
    `business_scenario`,
    `supplier_name`,
    `pricing_status`,
    `pricing_mode`,
    `per_call_price`,
    `effective_time`,
    `expire_time`,
    `remark`,
    `created_at`,
    `updated_at`,
    `deleted`
)
SELECT
    p.`id`,
    p.`model_name`,
    p.`model_name`,
    CASE
        WHEN p.`tag_name` LIKE '%图片%' THEN 'vision'
        WHEN p.`tag_name` LIKE '%视频%' THEN 'vision'
        WHEN p.`tag_name` LIKE '%多模态%' THEN 'vision'
        WHEN p.`tag_name` LIKE '%语音%' THEN 'voice'
        WHEN p.`tag_name` LIKE '%向量%' THEN 'embedding'
        WHEN p.`tag_name` LIKE '%文本%' THEN 'text'
        WHEN p.`tag_name` LIKE '%对话%' THEN 'text'
        ELSE 'text'
    END AS `model_category`,
    '' AS `model_version`,
    IFNULL(p.`description`, '') AS `business_scenario`,
    IFNULL(p.`suppliers_name`, '') AS `supplier_name`,
    1 AS `pricing_status`,
    CASE
        WHEN p.`billing_mode` = 'per_call' THEN 'per_call'
        ELSE 'single'
    END AS `pricing_mode`,
    CASE
        WHEN p.`billing_mode` = 'per_call' THEN p.`model_price`
        ELSE NULL
    END AS `per_call_price`,
    NULL AS `effective_time`,
    NULL AS `expire_time`,
    IFNULL(CONCAT(
        IF(p.`groups` IS NOT NULL AND p.`groups` != '', CONCAT('分组: ', p.`groups`), ''),
        IF(p.`owner_by` IS NOT NULL AND p.`owner_by` != '', CONCAT('; 归属人: ', p.`owner_by`), ''),
        IF(p.`description` IS NOT NULL AND p.`description` != '', CONCAT('; 描述: ', LEFT(p.`description`, 200)), '')
    ), '') AS `remark`,
    p.`created_at`,
    p.`updated_at`,
    p.`deleted`
FROM `pricing` p
WHERE p.`deleted` = 0;

-- 2. 迁移文本输入阶梯(单一价模式: per_usage)
INSERT INTO `tiered_pricing_tier` (
    `pricing_id`,
    `tier_type`,
    `min_tokens`,
    `max_tokens`,
    `unit_price`,
    `is_closed`,
    `sort_order`,
    `created_at`,
    `updated_at`,
    `deleted`
)
SELECT
    p.`id` AS `pricing_id`,
    'text_input' AS `tier_type`,
    0 AS `min_tokens`,
    -1 AS `max_tokens`,
    IFNULL(p.`model_ratio`, 0) AS `unit_price`,
    0 AS `is_closed`,
    0 AS `sort_order`,
    p.`created_at`,
    p.`updated_at`,
    0 AS `deleted`
FROM `pricing` p
WHERE p.`deleted` = 0
  AND p.`billing_mode` = 'per_usage'
  AND p.`model_ratio` IS NOT NULL;

-- 3. 迁移文本输出阶梯(单一价模式: per_usage)
INSERT INTO `tiered_pricing_tier` (
    `pricing_id`,
    `tier_type`,
    `min_tokens`,
    `max_tokens`,
    `unit_price`,
    `is_closed`,
    `sort_order`,
    `created_at`,
    `updated_at`,
    `deleted`
)
SELECT
    p.`id` AS `pricing_id`,
    'text_output' AS `tier_type`,
    0 AS `min_tokens`,
    -1 AS `max_tokens`,
    IFNULL(p.`completion_ratio`, 0) AS `unit_price`,
    0 AS `is_closed`,
    0 AS `sort_order`,
    p.`created_at`,
    p.`updated_at`,
    0 AS `deleted`
FROM `pricing` p
WHERE p.`deleted` = 0
  AND p.`billing_mode` = 'per_usage'
  AND p.`completion_ratio` IS NOT NULL;

-- 4. 迁移图片输出阶梯(视觉模型的图片输出，使用 image_ratio)
INSERT INTO `tiered_pricing_tier` (
    `pricing_id`,
    `tier_type`,
    `min_tokens`,
    `max_tokens`,
    `unit_price`,
    `is_closed`,
    `sort_order`,
    `created_at`,
    `updated_at`,
    `deleted`
)
SELECT
    p.`id` AS `pricing_id`,
    'image_output' AS `tier_type`,
    0 AS `min_tokens`,
    -1 AS `max_tokens`,
    IFNULL(p.`image_ratio`, 0) AS `unit_price`,
    0 AS `is_closed`,
    0 AS `sort_order`,
    p.`created_at`,
    p.`updated_at`,
    0 AS `deleted`
FROM `pricing` p
WHERE p.`deleted` = 0
  AND p.`billing_mode` = 'per_usage'
  AND p.`image_ratio` IS NOT NULL
  AND (p.`tag_name` LIKE '%图片%' OR p.`tag_name` LIKE '%多模态%' OR p.`tag_name` LIKE '%视觉%');

-- 5. 迁移视频输入阶梯(视觉模型的视频输入，使用 audio_ratio 作为参考)
INSERT INTO `tiered_pricing_tier` (
    `pricing_id`,
    `tier_type`,
    `min_tokens`,
    `max_tokens`,
    `unit_price`,
    `is_closed`,
    `sort_order`,
    `created_at`,
    `updated_at`,
    `deleted`
)
SELECT
    p.`id` AS `pricing_id`,
    'video_input' AS `tier_type`,
    0 AS `min_tokens`,
    -1 AS `max_tokens`,
    IFNULL(p.`audio_ratio`, 0) AS `unit_price`,
    0 AS `is_closed`,
    0 AS `sort_order`,
    p.`created_at`,
    p.`updated_at`,
    0 AS `deleted`
FROM `pricing` p
WHERE p.`deleted` = 0
  AND p.`billing_mode` = 'per_usage'
  AND p.`audio_ratio` IS NOT NULL
  AND (p.`tag_name` LIKE '%视频%' OR p.`tag_name` LIKE '%多模态%');

-- 6. 迁移视频输出阶梯(视觉模型的视频输出，使用 audio_completion_ratio 作为参考)
INSERT INTO `tiered_pricing_tier` (
    `pricing_id`,
    `tier_type`,
    `min_tokens`,
    `max_tokens`,
    `unit_price`,
    `is_closed`,
    `sort_order`,
    `created_at`,
    `updated_at`,
    `deleted`
)
SELECT
    p.`id` AS `pricing_id`,
    'video_output' AS `tier_type`,
    0 AS `min_tokens`,
    -1 AS `max_tokens`,
    IFNULL(p.`audio_completion_ratio`, 0) AS `unit_price`,
    0 AS `is_closed`,
    0 AS `sort_order`,
    p.`created_at`,
    p.`updated_at`,
    0 AS `deleted`
FROM `pricing` p
WHERE p.`deleted` = 0
  AND p.`billing_mode` = 'per_usage'
  AND p.`audio_completion_ratio` IS NOT NULL
  AND (p.`tag_name` LIKE '%视频%' OR p.`tag_name` LIKE '%多模态%');
