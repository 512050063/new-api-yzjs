package com.newapi.service.impl;

import com.newapi.dto.TextQuotaSummary;
import com.newapi.dto.openai.Usage;
import com.newapi.entity.Log;
import com.newapi.entity.Pricing;
import com.newapi.entity.Token;
import com.newapi.entity.User;
import com.newapi.exception.BusinessException;
import com.newapi.mapper.LogMapper;
import com.newapi.mapper.PricingMapper;
import com.newapi.mapper.TokenMapper;
import com.newapi.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BillingServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PricingMapper pricingMapper;

    @Mock
    private LogMapper logMapper;

    @Mock
    private TokenMapper tokenMapper;

    @InjectMocks
    private BillingServiceImpl billingService;

    private User testUser;
    private Pricing testPricing;
    private Token testToken;
    private Log testLog;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setQuota(10000);
        testUser.setUsedQuota(5000);

        testPricing = new Pricing();
        testPricing.setModelName("gpt-4");
        testPricing.setModelRatio(2.0);
        testPricing.setCompletionRatio(3.0);
        testPricing.setCacheRatio(0.5);
        testPricing.setCreateCacheRatio(1.5);
        testPricing.setImageRatio(1.0);
        testPricing.setAudioRatio(0.8);

        testToken = new Token();
        testToken.setId(1L);
        testToken.setUserId(1L);
        testToken.setUnlimitedQuota(false);
        testToken.setRemainQuota(5000L);
        testToken.setUsedQuota(2000L);

        testLog = new Log();
        testLog.setUserId(1);
        testLog.setContent("test log");
    }

    @Test
    void testCalculateQuotaWithPricing_NullPricing() {
        int quota = billingService.calculateQuotaWithPricing(null, 100, 50, 2, 30, false, false);
        assertEquals(2350, quota);
    }

    @Test
    void testCalculateQuotaWithPricing_WithPricing() {
        int quota = billingService.calculateQuotaWithPricing(testPricing, 100, 50, 2, 30, false, false);
        assertEquals(500, quota);
    }

    @Test
    void testCalculateQuotaWithPricing_WithCached() {
        int quota = billingService.calculateQuotaWithPricing(testPricing, 100, 50, 0, 0, true, false);
        assertEquals(400, quota);
    }

    @Test
    void testCalculateQuotaWithPricing_WithCacheCreated() {
        int quota = billingService.calculateQuotaWithPricing(testPricing, 100, 50, 0, 0, false, true);
        assertEquals(600, quota);
    }

    @Test
    void testCalculateTextQuotaSummary() {
        Usage usage = new Usage();
        usage.setPromptTokens(100);
        usage.setCompletionTokens(50);
        usage.setTotalTokens(150);

        TextQuotaSummary summary = billingService.calculateTextQuotaSummary(testPricing, usage, 1.0);

        assertNotNull(summary);
        assertEquals("gpt-4", summary.getModelName());
        assertEquals(100, summary.getPromptTokens());
        assertEquals(50, summary.getCompletionTokens());
        assertEquals(150, summary.getTotalTokens());
        assertTrue(summary.getQuota() > 0);
    }

    @Test
    void testConsumeQuota_Success() {
        when(userMapper.selectById(1L)).thenReturn(testUser);

        boolean result = billingService.consumeQuota(1L, 1000, testLog);

        assertTrue(result);
        assertEquals(9000, testUser.getQuota());
        assertEquals(6000, testUser.getUsedQuota());
        verify(userMapper).updateById(testUser);
        verify(logMapper).insert(any(Log.class));
    }

    @Test
    void testConsumeQuota_UserNotFound() {
        when(userMapper.selectById(1L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            billingService.consumeQuota(1L, 1000, testLog);
        });

        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    void testConsumeQuota_QuotaNotEnough() {
        testUser.setQuota(500);
        when(userMapper.selectById(1L)).thenReturn(testUser);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            billingService.consumeQuota(1L, 1000, testLog);
        });

        assertEquals("配额不足", exception.getMessage());
    }

    @Test
    void testConsumeQuota_ZeroQuota() {
        boolean result = billingService.consumeQuota(1L, 0, testLog);

        assertTrue(result);
        verify(userMapper, never()).selectById(any());
        verify(logMapper, never()).insert(any());
    }

    @Test
    void testCheckQuota_Enough() {
        when(userMapper.selectById(1L)).thenReturn(testUser);

        boolean result = billingService.checkQuota(1L, 1000);

        assertTrue(result);
    }

    @Test
    void testCheckQuota_NotEnough() {
        testUser.setQuota(500);
        when(userMapper.selectById(1L)).thenReturn(testUser);

        boolean result = billingService.checkQuota(1L, 1000);

        assertFalse(result);
    }

    @Test
    void testCheckQuota_UserNotFound() {
        when(userMapper.selectById(1L)).thenReturn(null);

        boolean result = billingService.checkQuota(1L, 1000);

        assertFalse(result);
    }

    @Test
    void testRefundQuota_Success() {
        when(userMapper.selectById(1L)).thenReturn(testUser);

        billingService.refundQuota(1L, 1000, testLog);

        assertEquals(11000, testUser.getQuota());
        assertEquals(4000, testUser.getUsedQuota());
        verify(userMapper).updateById(testUser);
        verify(logMapper).insert(any(Log.class));
    }

    @Test
    void testRefundQuota_UserNotFound() {
        when(userMapper.selectById(1L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            billingService.refundQuota(1L, 1000, testLog);
        });

        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    void testRefundQuota_ZeroQuota() {
        billingService.refundQuota(1L, 0, testLog);

        verify(userMapper, never()).selectById(any());
        verify(logMapper, never()).insert(any());
    }

    @Test
    void testTopUp_Success() {
        when(userMapper.selectById(1L)).thenReturn(testUser);

        boolean result = billingService.topUp(1L, 5000, "test top up");

        assertTrue(result);
        assertEquals(15000, testUser.getQuota());
        verify(userMapper).updateById(testUser);
        verify(logMapper).insert(any(Log.class));
    }

    @Test
    void testTopUp_UserNotFound() {
        when(userMapper.selectById(1L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            billingService.topUp(1L, 5000, "test top up");
        });

        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    void testTopUp_ZeroQuota() {
        boolean result = billingService.topUp(1L, 0, "test top up");

        assertFalse(result);
    }

    @Test
    void testGetUserQuota() {
        when(userMapper.selectById(1L)).thenReturn(testUser);

        int quota = billingService.getUserQuota(1L);

        assertEquals(10000, quota);
    }

    @Test
    void testGetUserQuota_UserNotFound() {
        when(userMapper.selectById(1L)).thenReturn(null);

        int quota = billingService.getUserQuota(1L);

        assertEquals(0, quota);
    }

    @Test
    void testGetUserUsedQuota() {
        when(userMapper.selectById(1L)).thenReturn(testUser);

        int usedQuota = billingService.getUserUsedQuota(1L);

        assertEquals(5000, usedQuota);
    }

    @Test
    void testGetUserUsedQuota_UserNotFound() {
        when(userMapper.selectById(1L)).thenReturn(null);

        int usedQuota = billingService.getUserUsedQuota(1L);

        assertEquals(0, usedQuota);
    }

    @Test
    void testQuotaToCurrency() {
        double currency = billingService.quotaToCurrency(500000);
        assertEquals(1.0, currency, 0.001);
    }

    @Test
    void testCurrencyToQuota() {
        int quota = billingService.currencyToQuota(1.0);
        assertEquals(500000, quota);
    }

    @Test
    void testPreConsume_Success() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(tokenMapper.selectById(1L)).thenReturn(testToken);
        when(tokenMapper.decreaseTokenQuota(1L, 1000)).thenReturn(1);

        int result = billingService.preConsume(1L, 1L, 1000, testLog);

        assertEquals(1000, result);
        assertEquals(9000, testUser.getQuota());
        verify(userMapper).updateById(testUser);
        verify(tokenMapper).decreaseTokenQuota(1L, 1000);
        verify(logMapper).insert(any(Log.class));
    }

    @Test
    void testPreConsume_UserNotFound() {
        when(userMapper.selectById(1L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            billingService.preConsume(1L, 1L, 1000, testLog);
        });

        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    void testPreConsume_UserQuotaNotEnough() {
        testUser.setQuota(500);
        when(userMapper.selectById(1L)).thenReturn(testUser);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            billingService.preConsume(1L, 1L, 1000, testLog);
        });

        assertEquals("用户配额不足", exception.getMessage());
    }

    @Test
    void testPreConsume_TokenNotFound() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(tokenMapper.selectById(1L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            billingService.preConsume(1L, 1L, 1000, testLog);
        });

        assertEquals("Token不存在", exception.getMessage());
    }

    @Test
    void testPreConsume_TokenQuotaNotEnough() {
        testToken.setRemainQuota(500L);
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(tokenMapper.selectById(1L)).thenReturn(testToken);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            billingService.preConsume(1L, 1L, 1000, testLog);
        });

        assertEquals("Token配额不足", exception.getMessage());
    }

    @Test
    void testPreConsume_WithUnlimitedToken() {
        testToken.setUnlimitedQuota(true);
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(tokenMapper.selectById(1L)).thenReturn(testToken);

        int result = billingService.preConsume(1L, 1L, 1000, testLog);

        assertEquals(1000, result);
        verify(tokenMapper, never()).decreaseTokenQuota(any(), anyInt());
    }

    @Test
    void testPreConsume_ZeroQuota() {
        int result = billingService.preConsume(1L, 1L, 0, testLog);

        assertEquals(0, result);
        verify(userMapper, never()).selectById(any());
    }

    @Test
    void testSettle_AddQuota() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(tokenMapper.selectById(1L)).thenReturn(testToken);
        when(tokenMapper.decreaseTokenQuota(1L, 500)).thenReturn(1);

        int result = billingService.settle(1L, 1L, 1500, 1000, testLog);

        assertEquals(500, result);
        assertEquals(9500, testUser.getQuota());
        assertEquals(5500, testUser.getUsedQuota());
        verify(userMapper).updateById(testUser);
        verify(tokenMapper).decreaseTokenQuota(1L, 500);
        verify(logMapper).insert(any(Log.class));
    }

    @Test
    void testSettle_RefundQuota() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(tokenMapper.selectById(1L)).thenReturn(testToken);
        when(tokenMapper.increaseTokenQuota(1L, 500)).thenReturn(1);

        int result = billingService.settle(1L, 1L, 500, 1000, testLog);

        assertEquals(-500, result);
        assertEquals(10500, testUser.getQuota());
        assertEquals(4500, testUser.getUsedQuota());
        verify(userMapper).updateById(testUser);
        verify(tokenMapper).increaseTokenQuota(1L, 500);
        verify(logMapper).insert(any(Log.class));
    }

    @Test
    void testSettle_SameQuota() {
        int result = billingService.settle(1L, 1L, 1000, 1000, testLog);

        assertEquals(0, result);
        verify(userMapper, never()).selectById(any());
        verify(logMapper, never()).insert(any());
    }

    @Test
    void testRefund_Success() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(tokenMapper.selectById(1L)).thenReturn(testToken);
        when(tokenMapper.increaseTokenQuota(1L, 1000)).thenReturn(1);

        billingService.refund(1L, 1L, 1000, testLog);

        assertEquals(11000, testUser.getQuota());
        assertEquals(4000, testUser.getUsedQuota());
        verify(userMapper).updateById(testUser);
        verify(tokenMapper).increaseTokenQuota(1L, 1000);
        verify(logMapper).insert(any(Log.class));
    }

    @Test
    void testRefund_UserNotFound() {
        when(userMapper.selectById(1L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            billingService.refund(1L, 1L, 1000, testLog);
        });

        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    void testRefund_ZeroQuota() {
        billingService.refund(1L, 1L, 0, testLog);

        verify(userMapper, never()).selectById(any());
    }

    @Test
    void testCheckTokenQuota_Enough() {
        when(tokenMapper.selectById(1L)).thenReturn(testToken);

        boolean result = billingService.checkTokenQuota(1L, 1000);

        assertTrue(result);
    }

    @Test
    void testCheckTokenQuota_NotEnough() {
        testToken.setRemainQuota(500L);
        when(tokenMapper.selectById(1L)).thenReturn(testToken);

        boolean result = billingService.checkTokenQuota(1L, 1000);

        assertFalse(result);
    }

    @Test
    void testCheckTokenQuota_Unlimited() {
        testToken.setUnlimitedQuota(true);
        when(tokenMapper.selectById(1L)).thenReturn(testToken);

        boolean result = billingService.checkTokenQuota(1L, 1000);

        assertTrue(result);
    }

    @Test
    void testCheckTokenQuota_TokenNotFound() {
        when(tokenMapper.selectById(1L)).thenReturn(null);

        boolean result = billingService.checkTokenQuota(1L, 1000);

        assertFalse(result);
    }

    @Test
    void testCheckTokenQuota_ZeroQuota() {
        boolean result = billingService.checkTokenQuota(1L, 0);

        assertTrue(result);
    }

    @Test
    void testCheckUserAndTokenQuota_AllGood() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(tokenMapper.selectById(1L)).thenReturn(testToken);

        boolean result = billingService.checkUserAndTokenQuota(1L, 1L, 1000);

        assertTrue(result);
    }

    @Test
    void testCheckUserAndTokenQuota_UserNotEnough() {
        testUser.setQuota(500);
        when(userMapper.selectById(1L)).thenReturn(testUser);

        boolean result = billingService.checkUserAndTokenQuota(1L, 1L, 1000);

        assertFalse(result);
    }

    @Test
    void testGetBillingInfo() {
        when(userMapper.selectById(1L)).thenReturn(testUser);

        var result = billingService.getBillingInfo(1L);

        assertNotNull(result);
        assertEquals(1L, result.get("userId"));
        assertEquals("testuser", result.get("username"));
        assertEquals(10000, result.get("quota"));
        assertEquals(5000, result.get("usedQuota"));
    }

    @Test
    void testGetBillingInfo_UserNotFound() {
        when(userMapper.selectById(1L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            billingService.getBillingInfo(1L);
        });

        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    void testGetPricing() {
        when(pricingMapper.selectOne(any())).thenReturn(testPricing);

        Pricing pricing = billingService.getPricing("gpt-4");

        assertNotNull(pricing);
        assertEquals("gpt-4", pricing.getModelName());
    }

    @Test
    void testGetPricing_EmptyModelName() {
        Pricing pricing = billingService.getPricing("");

        assertNull(pricing);
    }

    @Test
    void testCreateLog() {
        testLog.setCreatedAt(null);

        billingService.createLog(testLog);

        assertNotNull(testLog.getCreatedAt());
        verify(logMapper).insert(testLog);
    }

    @Test
    void testCreateLog_WithCreatedAt() {
        Long timestamp = System.currentTimeMillis() / 1000 - 1000;
        testLog.setCreatedAt(timestamp);

        billingService.createLog(testLog);

        assertEquals(timestamp, testLog.getCreatedAt());
        verify(logMapper).insert(testLog);
    }
}
