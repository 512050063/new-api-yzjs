package com.newapi.yzjs.billing;

import com.newapi.yzjs.entity.dto.PricingContext;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BillingExpressionEngineTest {

    private final BillingExpressionEngine engine = new BillingExpressionEngine();

    @Test
    void shouldEvaluateBasicArithmetic() {
        PricingContext ctx = PricingContext.builder().inputTokens(1000L).outputTokens(500).build();
        BigDecimal result = engine.evaluate("input_tokens * 0.001 + output_tokens * 0.002", ctx);
        assertEquals(new BigDecimal("2.000000"), result);
    }

    @Test
    void shouldEvaluateFunctions() {
        PricingContext ctx = PricingContext.builder().inputTokens(100L).outputTokens(50).build();
        assertEquals(new BigDecimal("2.000000"), engine.evaluate("max(input_tokens, output_tokens) / 50", ctx));
        assertEquals(new BigDecimal("1.000000"), engine.evaluate("min(input_tokens, output_tokens) / 50", ctx));
        assertEquals(new BigDecimal("3.000000"), engine.evaluate("ceil(2.1) + floor(0.9)", ctx));
    }

    @Test
    void shouldHandleZeroContext() {
        assertEquals(new BigDecimal("0.000000"), engine.evaluate("input_tokens * 0.01", new PricingContext()));
    }

    @Test
    void shouldRejectUnknownVariableAndFunction() {
        PricingContext ctx = new PricingContext();
        assertThrows(RuntimeException.class, () -> engine.evaluate("unknown_var * 2", ctx));
        assertThrows(RuntimeException.class, () -> engine.evaluate("eval(1)", ctx));
    }

    @Test
    void shouldReportEnabled() {
        assertTrue(engine.isEnabled("input_tokens * 0.01"));
        assertTrue(!engine.isEnabled(""));
        assertTrue(!engine.isEnabled(null));
    }
}
