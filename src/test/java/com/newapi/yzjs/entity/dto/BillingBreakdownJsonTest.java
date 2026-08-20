package com.newapi.yzjs.entity.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * billing_details JSON 序列化结构测试（Task 7.4）
 * <p>
 * 构造与 spec.md「费用类型标签与来源配置 ID 格式」表格样例对齐的完整明细：
 * 文本输入基础行、文本输出基础行、图片分辨率溢价行、时段费率调整行，外加合计。
 * 断言序列化结果中的键名为 snake_case（total_cost/items/fee_type/source_id/unit_price/coefficient/amount），
 * 且 sum(items.amount) == total_cost。
 * </p>
 */
class BillingBreakdownJsonTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 构造完整 billing_details JSON 并断言 snake_case 键存在与结构正确
     */
    @Test
    void serialize_billingBreakdown_snakeCaseKeysAndStructure() throws Exception {
        BillingBreakdown breakdown = buildSampleBreakdown();

        String json = objectMapper.writeValueAsString(breakdown);

        // 顶层键：total_cost / items（snake_case）
        assertThat(json).contains("\"total_cost\"");
        assertThat(json).contains("\"items\"");
        // 明细行公共键（snake_case）
        assertThat(json).contains("\"fee_type\"");
        assertThat(json).contains("\"source_id\"");
        assertThat(json).contains("\"unit_price\"");
        assertThat(json).contains("\"coefficient\"");
        assertThat(json).contains("\"amount\"");

        // 来源配置 ID 格式：tier-{id} / res-{id} / rate-{id}
        assertThat(json).contains("tier-101");
        assertThat(json).contains("tier-102");
        assertThat(json).contains("res-2");
        assertThat(json).contains("rate-5");

        // 费用类型标签对齐 spec 表格
        assertThat(json).contains("文本输入 (0-10000token)");
        assertThat(json).contains("文本输出");
        assertThat(json).contains("图片分辨率溢价-2K");
        assertThat(json).contains("时段费率调整-早高峰");

        // 单价仅基础行存在（unitPrice 非空），合计值落在 total_cost
        assertThat(json).contains("\"unit_price\":0.5");
        assertThat(json).contains("\"unit_price\":0.6");
        assertThat(json).contains("\"total_cost\":27.28");
    }

    /**
     * 反序列化 round-trip：验证 total_cost / items 结构可还原且求和一致
     */
    @Test
    void deserialize_roundTrip_restoresTotalCostAndItems() throws Exception {
        BillingBreakdown breakdown = buildSampleBreakdown();

        String json = objectMapper.writeValueAsString(breakdown);
        BillingBreakdown restored = objectMapper.readValue(json, BillingBreakdown.class);

        assertThat(restored).isNotNull();
        assertThat(restored.getTotalCost()).isEqualByComparingTo(new BigDecimal("27.28"));
        assertThat(restored.getItems()).hasSize(4);

        // sum(items.amount) == total_cost
        BigDecimal sum = restored.getItems().stream()
                .map(BillingDetailItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(sum).isEqualByComparingTo(restored.getTotalCost());

        BillingDetailItem premium = restored.getItems().get(2);
        assertThat(premium.getFeeType()).isEqualTo("图片分辨率溢价-2K");
        assertThat(premium.getSourceId()).isEqualTo("res-2");
        assertThat(premium.getUnitPrice()).isNull();
        assertThat(premium.getCoefficient()).isEqualByComparingTo(new BigDecimal("1.8"));
        assertThat(premium.getAmount()).isEqualByComparingTo(new BigDecimal("3.84"));
    }

    /**
     * 构造样例：文本输入(5.0) + 文本输出(4.8) + 分辨率溢价(3.84) + 费率调整(13.64)，合计 27.28
     */
    private BillingBreakdown buildSampleBreakdown() {
        BillingDetailItem input = BillingDetailItem.builder()
                .feeType("文本输入 (0-10000token)")
                .sourceId("tier-101")
                .usage("10000")
                .unitPrice(new BigDecimal("0.5"))
                .coefficient(BigDecimal.ONE)
                .amount(new BigDecimal("5.0"))
                .build();

        BillingDetailItem output = BillingDetailItem.builder()
                .feeType("文本输出 (0以上token)")
                .sourceId("tier-102")
                .usage("8000")
                .unitPrice(new BigDecimal("0.6"))
                .coefficient(BigDecimal.ONE)
                .amount(new BigDecimal("4.8"))
                .build();

        // 分辨率溢价行：unitPrice 为 null，序列化时该键被 NON_NULL 省略
        BillingDetailItem resolutionPremium = BillingDetailItem.builder()
                .feeType("图片分辨率溢价-2K")
                .sourceId("res-2")
                .usage("1 张")
                .unitPrice(null)
                .coefficient(new BigDecimal("1.8"))
                .amount(new BigDecimal("3.84"))
                .build();

        // 时段费率调整行：amount = 累计基准(13.64) × (倍率2.0 - 1) = 13.64
        BillingDetailItem rateRule = BillingDetailItem.builder()
                .feeType("时段费率调整-早高峰")
                .sourceId("rate-5")
                .usage(null)
                .unitPrice(null)
                .coefficient(new BigDecimal("2.0"))
                .amount(new BigDecimal("13.64"))
                .build();

        return BillingBreakdown.builder()
                .totalCost(new BigDecimal("27.28"))
                .items(Arrays.asList(input, output, resolutionPremium, rateRule))
                .build();
    }
}