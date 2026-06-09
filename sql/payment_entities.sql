/*
 Navicat Premium Dump SQL

 Source Server         : 10.10.1.139
 Source Server Type    : PostgreSQL
 Target Server Type    : MySQL
 Target Server Version : 5.0
 File Encoding         : 65001

 Date: 2026-06-09
*/

SET NAMES utf8;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for token_after_sale
-- ----------------------------
DROP TABLE IF EXISTS `token_after_sale`;
CREATE TABLE `token_after_sale` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `sn` varchar(64) DEFAULT '' COMMENT '售后单号',
  `trade_sn` varchar(64) DEFAULT '' COMMENT '交易单号',
  `user_id` varchar(64) DEFAULT '' COMMENT '用户ID',
  `user_name` varchar(255) DEFAULT '' COMMENT '用户名',
  `num` int(11) DEFAULT 0 COMMENT '数量',
  `goods_image` text COMMENT '商品图片',
  `goods_name` text COMMENT '商品名称',
  `specs` text COMMENT '规格',
  `flow_price` double DEFAULT 0 COMMENT '实际支付价格',
  `reason` text COMMENT '售后原因',
  `problem_desc` text COMMENT '问题描述',
  `service_type` varchar(32) DEFAULT '' COMMENT '服务类型',
  `service_status` varchar(32) DEFAULT '' COMMENT '售后状态',
  `refund_way` varchar(32) DEFAULT '' COMMENT '退款方式',
  `account_type` varchar(32) DEFAULT '' COMMENT '账户类型',
  `bank_account_number` varchar(128) DEFAULT '' COMMENT '银行账号',
  `bank_account_name` varchar(128) DEFAULT '' COMMENT '开户人姓名',
  `bank_deposit_name` varchar(255) DEFAULT '' COMMENT '开户行名称',
  `audit_remark` text COMMENT '审核备注',
  `pay_order_no` varchar(128) DEFAULT '' COMMENT '支付订单号',
  `apply_refund_price` double DEFAULT 0 COMMENT '申请退款金额',
  `actual_refund_price` double DEFAULT 0 COMMENT '实际退款金额',
  `refund_point` int(11) DEFAULT 0 COMMENT '退款积分',
  `refund_time` datetime DEFAULT NULL COMMENT '退款时间',
  `created_at` bigint(20) DEFAULT 0 COMMENT '创建时间',
  `updated_at` bigint(20) DEFAULT 0 COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='售后表';

-- ----------------------------
-- Table structure for token_order
-- ----------------------------
DROP TABLE IF EXISTS `token_order`;
CREATE TABLE `token_order` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `sn` varchar(64) DEFAULT '' COMMENT '订单号',
  `trade_sn` varchar(64) DEFAULT '' COMMENT '交易单号',
  `user_id` varchar(64) DEFAULT '' COMMENT '用户ID',
  `user_name` varchar(255) DEFAULT '' COMMENT '用户名',
  `pay_status` varchar(32) DEFAULT '' COMMENT '支付状态',
  `receivable_no` varchar(128) DEFAULT '' COMMENT '收款单号',
  `payment_method` varchar(32) DEFAULT '' COMMENT '支付方式',
  `payment_time` datetime DEFAULT NULL COMMENT '支付时间',
  `flow_price` double DEFAULT 0 COMMENT '实际支付价格',
  `goods_price` double DEFAULT 0 COMMENT '商品价格',
  `remark` text COMMENT '买家备注',
  `seller_remark` text COMMENT '卖家备注',
  `cancel_reason` text COMMENT '取消原因',
  `complete_time` datetime DEFAULT NULL COMMENT '完成时间',
  `logistics_time` datetime DEFAULT NULL COMMENT '物流时间',
  `pay_order_no` varchar(128) DEFAULT '' COMMENT '支付订单号',
  `client_type` varchar(32) DEFAULT '' COMMENT '客户端类型',
  `need_receipt` tinyint(1) DEFAULT 0 COMMENT '是否需要发票',
  `parent_order_sn` varchar(64) DEFAULT '' COMMENT '父订单号',
  `promotion_id` varchar(64) DEFAULT '' COMMENT '活动ID',
  `order_type` varchar(32) DEFAULT '' COMMENT '订单类型',
  `order_promotion_type` varchar(32) DEFAULT '' COMMENT '订单活动类型',
  `price_detail` text COMMENT '价格详情',
  `can_return` tinyint(1) DEFAULT 0 COMMENT '是否可退货',
  `created_at` bigint(20) DEFAULT 0 COMMENT '创建时间',
  `updated_at` bigint(20) DEFAULT 0 COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='订单表';

-- ----------------------------
-- Table structure for token_recharge
-- ----------------------------
DROP TABLE IF EXISTS `token_recharge`;
CREATE TABLE `token_recharge` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `recharge_sn` varchar(64) DEFAULT '' COMMENT '充值单号',
  `user_id` varchar(64) DEFAULT '' COMMENT '用户ID',
  `user_name` varchar(255) DEFAULT '' COMMENT '用户名',
  `recharge_money` double DEFAULT 0 COMMENT '充值金额',
  `recharge_way` varchar(32) DEFAULT '' COMMENT '充值方式',
  `pay_status` varchar(32) DEFAULT '' COMMENT '支付状态',
  `payment_plugin_id` varchar(128) DEFAULT '' COMMENT '支付插件ID',
  `receivable_no` varchar(128) DEFAULT '' COMMENT '收款单号',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `created_at` bigint(20) DEFAULT 0 COMMENT '创建时间',
  `updated_at` bigint(20) DEFAULT 0 COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='充值记录表';

-- ----------------------------
-- Table structure for token_refund_log
-- ----------------------------
DROP TABLE IF EXISTS `token_refund_log`;
CREATE TABLE `token_refund_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` varchar(64) DEFAULT '' COMMENT '用户ID',
  `after_sale_no` varchar(64) DEFAULT '' COMMENT '售后单号',
  `order_sn` varchar(64) DEFAULT '' COMMENT '订单号',
  `total_amount` double DEFAULT 0 COMMENT '总金额',
  `pay_price` double DEFAULT 0 COMMENT '支付价格',
  `is_refund` tinyint(1) DEFAULT 0 COMMENT '是否已退款',
  `payment_name` varchar(32) DEFAULT '' COMMENT '支付名称',
  `payment_receivable_no` varchar(128) DEFAULT '' COMMENT '支付收款单号',
  `out_order_no` varchar(128) DEFAULT '' COMMENT '外部订单号',
  `receivable_no` varchar(128) DEFAULT '' COMMENT '收款单号',
  `refund_reason` text COMMENT '退款原因',
  `error_message` text COMMENT '错误信息',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `created_at` bigint(20) DEFAULT 0 COMMENT '创建时间',
  `updated_at` bigint(20) DEFAULT 0 COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='退款日志表';

-- ----------------------------
-- Table structure for token_setting
-- ----------------------------
DROP TABLE IF EXISTS `token_setting`;
CREATE TABLE `token_setting` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `key` varchar(64) DEFAULT '' COMMENT '配置键',
  `setting_value` text COMMENT '配置值',
  `created_at` bigint(20) DEFAULT 0 COMMENT '创建时间',
  `updated_at` bigint(20) DEFAULT 0 COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='配置表';

-- ----------------------------
-- Table structure for token_trade
-- ----------------------------
DROP TABLE IF EXISTS `token_trade`;
CREATE TABLE `token_trade` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `sn` varchar(64) DEFAULT '' COMMENT '交易单号',
  `user_id` varchar(64) DEFAULT '' COMMENT '用户ID',
  `user_name` varchar(255) DEFAULT '' COMMENT '用户名',
  `payment_method` varchar(32) DEFAULT '' COMMENT '支付方式',
  `pay_status` varchar(32) DEFAULT '' COMMENT '支付状态',
  `flow_price` double DEFAULT 0 COMMENT '实际支付价格',
  `goods_price` double DEFAULT 0 COMMENT '商品价格',
  `freight_price` double DEFAULT 0 COMMENT '运费',
  `discount_price` double DEFAULT 0 COMMENT '优惠金额',
  `delivery_method` varchar(32) DEFAULT '' COMMENT '配送方式',
  `consignee_name` varchar(128) DEFAULT '' COMMENT '收货人姓名',
  `consignee_mobile` varchar(32) DEFAULT '' COMMENT '收货人手机',
  `consignee_address_path` text COMMENT '收货地址路径',
  `consignee_address_id_path` text COMMENT '收货地址ID路径',
  `created_at` bigint(20) DEFAULT 0 COMMENT '创建时间',
  `updated_at` bigint(20) DEFAULT 0 COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='交易表';

-- ----------------------------
-- Table structure for token_wallet_log
-- ----------------------------
DROP TABLE IF EXISTS `token_wallet_log`;
CREATE TABLE `token_wallet_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` varchar(64) DEFAULT '' COMMENT '用户ID',
  `user_name` varchar(255) DEFAULT '' COMMENT '用户名',
  `money` double DEFAULT 0 COMMENT '金额',
  `service_type` varchar(32) DEFAULT '' COMMENT '服务类型',
  `detail` text COMMENT '详情',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `created_at` bigint(20) DEFAULT 0 COMMENT '创建时间',
  `updated_at` bigint(20) DEFAULT 0 COMMENT '更新时间',
  `deleted` int(11) DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='钱包日志表';

SET FOREIGN_KEY_CHECKS = 1;
