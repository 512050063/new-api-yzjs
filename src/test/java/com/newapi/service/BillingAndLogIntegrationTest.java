package com.newapi.service;

import com.newapi.dto.TextQuotaSummary;
import com.newapi.entity.Log;
import com.newapi.entity.Pricing;
import com.newapi.entity.Token;
import com.newapi.entity.User;
import com.newapi.mapper.LogMapper;
import com.newapi.mapper.PricingMapper;
import com.newapi.mapper.TokenMapper;
import com.newapi.mapper.UserMapper;
import com.newapi.service.impl.BillingServiceImpl;
import com.newapi.service.impl.LogServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BillingAndLogIntegrationTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PricingMapper pricingMapper;

    @Mock
    private LogMapper logMapper;

    @Mock
    private TokenMapper tokenMapper;

    @Mock
    private IUserService userService;

    @InjectMocks
    private BillingServiceImpl billingService;

    @InjectMocks
    private LogServiceImpl logService;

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
        testLog.setContent("test consume");
        testLog.setModelName("gpt-4");
    }

    @Test
    void testCompleteBillingWorkflow() {
        // 1. 获取定价
        when(pricingMapper.selectOne(any())).thenReturn(testPricing);

        Pricing pricing = billingService.getPricing("gpt-4");
        assertNotNull(pricing);
        assertEquals("gpt-4", pricing.getModelName());

        // 2. 计算配额
        int calculatedQuota = billingService.calculateQuotaWithPricing(pricing, 100, 50, 0, 0, false, false);
        assertTrue(calculatedQuota > 0);

        // 3. 检查用户和令牌配额
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(tokenMapper.selectById(1L)).thenReturn(testToken);

        boolean hasQuota = billingService.checkUserAndTokenQuota(1L, 1L, calculatedQuota);
        assertTrue(hasQuota);

        // 4. 预消费
        when(tokenMapper.decreaseTokenQuota(1L, calculatedQuota)).thenReturn(1);
        when(logMapper.insert(any(Log.class))).thenReturn(1);

        int preConsumed = billingService.preConsume(1L, 1L, calculatedQuota, testLog);
        assertEquals(calculatedQuota, preConsumed);

        // 5. 结算 - 假设实际消费更少
        int actualQuota = calculatedQuota - 100;
        when(tokenMapper.increaseTokenQuota(1L, 100)).thenReturn(1);

        int settleDelta = billingService.settle(1L, 1L, actualQuota, calculatedQuota, testLog);
        assertEquals(-100, settleDelta);

        // 验证调用顺序和次数
        InOrder inOrder = inOrder(pricingMapper, userMapper, tokenMapper, logMapper);
        inOrder.verify(pricingMapper).selectOne(any());
        inOrder.verify(userMapper, times(3)).selectById(1L);
        inOrder.verify(tokenMapper).selectById(1L);
        inOrder.verify(tokenMapper).decreaseTokenQuota(1L, calculatedQuota);
        inOrder.verify(logMapper).insert(any(Log.class));
        inOrder.verify(tokenMapper).increaseTokenQuota(1L, 100);
        inOrder.verify(logMapper).insert(any(Log.class));
    }

    @Test
    void testQuotaCalculationAndLoggingIntegration() {
        // 计算配额摘要
        when(pricingMapper.selectOne(any())).thenReturn(testPricing);
        when(userService.getById(1L)).thenReturn(testUser);
        when(logService.save(any(Log.class))).thenReturn(true);

        Pricing pricing = billingService.getPricing("gpt-4");
        TextQuotaSummary summary = billingService.calculateTextQuotaSummary(pricing, null, 1.0);

        assertNotNull(summary);
        assertNotNull(summary.getQuota());

        // 使用 LogService 记录消费
        boolean logRecorded = logService.recordLog(
                1L,
                com.newapi.constant.LogType.CONSUME,
                "API call: gpt-4, tokens: 150, quota: " + summary.getQuota()
        );

        assertTrue(logRecorded);

        verify(pricingMapper).selectOne(any());
        verify(userService).getById(1L);
        verify(logService).save(any(Log.class));
    }

    @Test
    void testRefundWithLogging() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(tokenMapper.selectById(1L)).thenReturn(testToken);
        when(tokenMapper.increaseTokenQuota(1L, 500)).thenReturn(1);
        when(logMapper.insert(any(Log.class))).thenReturn(1);

        billingService.refund(1L, 1L, 500, testLog);

        // 验证用户配额更新
        assertEquals(10500, testUser.getQuota());
        assertEquals(4500, testUser.getUsedQuota());

        verify(userMapper).selectById(1L);
        verify(tokenMapper).selectById(1L);
        verify(userMapper).updateById(testUser);
        verify(tokenMapper).increaseTokenQuota(1L, 500);
        verify(logMapper).insert(any(Log.class));
    }

    @Test
    void testTopUpWithBillingAndLog() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(logMapper.insert(any(Log.class))).thenReturn(1);

        boolean topUpSuccess = billingService.topUp(1L, 2000, "Test top up");

        assertTrue(topUpSuccess);
        assertEquals(12000, testUser.getQuota());

        // 获取账单信息
        var billingInfo = billingService.getBillingInfo(1L);
        assertNotNull(billingInfo);
        assertEquals(1L, billingInfo.get("userId"));
        assertEquals(12000, billingInfo.get("quota"));
        assertEquals(5000, billingInfo.get("usedQuota"));

        verify(userMapper, times(2)).selectById(1L);
        verify(userMapper).updateById(testUser);
        verify(logMapper).insert(any(Log.class));
    }

    @Test
    void testConsumeQuotaWithLogging() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(logMapper.insert(any(Log.class))).thenReturn(1);

        boolean consumeSuccess = billingService.consumeQuota(1L, 500, testLog);

        assertTrue(consumeSuccess);
        assertEquals(9500, testUser.getQuota());
        assertEquals(5500, testUser.getUsedQuota());

        verify(userMapper).selectById(1L);
        verify(userMapper).updateById(testUser);
        verify(logMapper).insert(any(Log.class));
    }

    @Test
    void testMultipleSettlementScenarios() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(tokenMapper.selectById(1L)).thenReturn(testToken);
        when(tokenMapper.decreaseTokenQuota(anyLong(), anyInt())).thenReturn(1);
        when(tokenMapper.increaseTokenQuota(anyLong(), anyInt())).thenReturn(1);
        when(logMapper.insert(any(Log.class))).thenReturn(1);

        // 场景1: 实际消费超过预消费
        int delta1 = billingService.settle(1L, 1L, 600, 500, testLog);
        assertEquals(100, delta1);

        // 场景2: 实际消费等于预消费
        int delta2 = billingService.settle(1L, 1L, 500, 500, testLog);
        assertEquals(0, delta2);

        // 场景3: 实际消费少于预消费
        int delta3 = billingService.settle(1L, 1L, 400, 500, testLog);
        assertEquals(-100, delta3);

        // 验证总调用次数
        verify(userMapper, times(2)).selectById(1L); // 只有需要补扣或退款时才会调用
        verify(tokenMapper, times(2)).selectById(1L);
        verify(tokenMapper).decreaseTokenQuota(1L, 100);
        verify(tokenMapper).increaseTokenQuota(1L, 100);
        verify(logMapper, times(2)).insert(any(Log.class));
    }

    @Test
    void testCurrencyConversionIntegration() {
        int quota = 500000;
        double currency = billingService.quotaToCurrency(quota);
        assertEquals(1.0, currency, 0.001);

        int convertedBack = billingService.currencyToQuota(currency);
        assertEquals(quota, convertedBack);

        // 小数转换测试
        double smallCurrency = 0.5;
        int smallQuota = billingService.currencyToQuota(smallCurrency);
        assertEquals(250000, smallQuota);
    }

    @Test
    void testCheckQuotaScenarios() {
        // 场景1: 配额充足
        when(userMapper.selectById(1L)).thenReturn(testUser);
        boolean enough = billingService.checkQuota(1L, 500);
        assertTrue(enough);

        // 场景2: 配额不足
        testUser.setQuota(200);
        boolean notEnough = billingService.checkQuota(1L, 500);
        assertFalse(notEnough);

        // 场景3: 用户不存在
        when(userMapper.selectById(999L)).thenReturn(null);
        boolean userNotFound = billingService.checkQuota(999L, 500);
        assertFalse(userNotFound);

        verify(userMapper).selectById(1L);
        verify(userMapper).selectById(999L);
    }

    @Test
    void testTokenQuotaCheckScenarios() {
        // 场景1: Token 配额充足
        when(tokenMapper.selectById(1L)).thenReturn(testToken);
        boolean enough = billingService.checkTokenQuota(1L, 500);
        assertTrue(enough);

        // 场景2: Token 配额不足
        testToken.setRemainQuota(200L);
        boolean notEnough = billingService.checkTokenQuota(1L, 500);
        assertFalse(notEnough);

        // 场景3: Token 无限配额
        testToken.setUnlimitedQuota(true);
        boolean unlimited = billingService.checkTokenQuota(1L, Integer.MAX_VALUE);
        assertTrue(unlimited);

        // 场景4: Token 不存在
        when(tokenMapper.selectById(999L)).thenReturn(null);
        boolean tokenNotFound = billingService.checkTokenQuota(999L, 500);
        assertFalse(tokenNotFound);

        verify(tokenMapper).selectById(1L);
        verify(tokenMapper).selectById(999L);
    }
}
