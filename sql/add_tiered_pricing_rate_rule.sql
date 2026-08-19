-- 新增阶梯定价费率规则表(时间段/日期费率)
-- 规则类型: time_slot-每日时间段费率, date_priority-特殊日期费率(命中即覆盖其他规则), date_regular-常规日期范围费率(可与时间段费率乘算)
-- ----------------------------
-- Table structure for tiered_pricing_rate_rule
-- ----------------------------
CREATE TABLE `tiered_pricing_rate_rule`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `pricing_id` bigint(20) NOT NULL COMMENT '主表ID(tiered_pricing.id)',
  `rule_type` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '规则类型: time_slot-每日时间段费率, date_priority-特殊日期费率(命中即覆盖其他规则), date_regular-常规日期范围费率(可与时间段费率乘算)',
  `rule_name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '规则名称, 如: 上班高峰、国庆折扣、淡季优惠',
  `start_time` varchar(5) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '时间段开始 HH:mm, 仅time_slot使用',
  `end_time` varchar(5) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '时间段结束 HH:mm, 含边界, end<=start视为跨天, 仅time_slot使用',
  `start_date` varchar(5) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '日期开始 MM-dd, 每年循环, 仅date_*使用',
  `end_date` varchar(5) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '日期结束 MM-dd, 含边界, end<=start视为跨年, 仅date_*使用',
  `rate_multiplier` decimal(10, 4) NOT NULL DEFAULT 1.0000 COMMENT '费率系数(倍): <1打折 >1加价',
  `priority` int(11) NOT NULL DEFAULT 0 COMMENT '优先级, 越大越优先; 同规则类型多条命中时取优先级最高的一条',
  `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '状态: 0-停用, 1-启用',
  `sort_order` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `remark` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '备注',
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` int(11) NOT NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_pricing_id`(`pricing_id`) USING BTREE,
  INDEX `idx_rule_type`(`rule_type`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '阶梯定价费率规则表' ROW_FORMAT = Dynamic;