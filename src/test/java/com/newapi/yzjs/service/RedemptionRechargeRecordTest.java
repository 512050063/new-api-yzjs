package com.newapi.yzjs.service;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RedemptionRechargeRecordTest {

    private static final Path REDEMPTION_SERVICE = Path.of(
            "src/main/java/com/newapi/yzjs/service/impl/RedemptionServiceImpl.java");

    private static final Path RECHARGE_ENTITY = Path.of(
            "src/main/java/com/newapi/payment/entity/Recharge.java");

    @Test
    void redemptionWritesPaidRechargeRecordInsteadOfLegacyTopUp() throws IOException {
        String source = Files.readString(REDEMPTION_SERVICE, StandardCharsets.UTF_8);

        assertTrue(source.contains("com.newapi.payment.entity.Recharge"),
                "兑换成功应写入充值订单 token_recharge 对应的 Recharge 实体");
        assertTrue(source.contains("RechargeService"),
                "兑换成功应复用现有充值订单服务");
        assertTrue(source.contains("setPayStatus(PayStatusEnum.PAID.name())"),
                "兑换生成的充值订单必须是已支付状态");
        assertTrue(source.contains("setPaymentPluginId(\"redemption_code\")"),
                "兑换生成的充值订单必须标识来源为 redemption_code");
        assertFalse(source.contains("new TopUp()"),
                "兑换码充值不应再写入旧 TopUp/top_ups 账本");
    }

    @Test
    void rechargeEntityMapsToTokenRechargeTable() throws IOException {
        String source = Files.readString(RECHARGE_ENTITY, StandardCharsets.UTF_8);

        assertTrue(source.contains("@TableName(\"token_recharge\")"),
                "充值订单实体必须映射 token_recharge 表");
        assertTrue(source.contains("@TableField(\"recharge_sn\")"),
                "充值订单号字段必须映射 recharge_sn");
        assertTrue(source.contains("@TableField(\"recharge_money\")"),
                "充值金额字段必须映射 recharge_money");
        assertTrue(source.contains("@TableField(\"pay_status\")"),
                "支付状态字段必须映射 pay_status");
    }
}
