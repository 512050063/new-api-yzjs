package com.newapi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.constant.LogType;
import com.newapi.entity.Log;
import com.newapi.entity.User;
import com.newapi.entity.dto.RecordConsumeLogParams;
import com.newapi.entity.qo.LogQo;
import com.newapi.entity.vo.LogVo;
import com.newapi.mapper.LogMapper;
import com.newapi.service.IUserService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LogServiceImplTest {

    @Mock
    private LogMapper logMapper;

    @Mock
    private IUserService userService;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private LogServiceImpl logService;

    private Log testLog;
    private User testUser;
    private RecordConsumeLogParams testParams;

    @BeforeEach
    void setUp() {
        testLog = new Log();
        testLog.setId(1L);
        testLog.setUserId(1);
        testLog.setUsername("testuser");
        testLog.setType(LogType.CONSUME);
        testLog.setContent("test consume");
        testLog.setModelName("gpt-4");
        testLog.setPromptTokens(100);
        testLog.setCompletionTokens(50);
        testLog.setQuota(500);
        testLog.setCreatedAt(System.currentTimeMillis() / 1000);

        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");

        testParams = new RecordConsumeLogParams();
        testParams.setContent("test consume");
        testParams.setModelName("gpt-4");
        testParams.setPromptTokens(100);
        testParams.setCompletionTokens(50);
        testParams.setQuota(500);
        testParams.setTokenId(1);
        testParams.setTokenName("test-token");
        testParams.setChannelId(1);
        testParams.setUseTimeSeconds(10);
        testParams.setIsStream(true);
        testParams.setGroup("default");
        testParams.setOther(new HashMap<>());
    }

    @Test
    void testGetLogsByTokenId() {
        when(logMapper.selectLogsByTokenId(1)).thenReturn(Collections.singletonList(testLog));

        List<LogVo> result = logService.getLogsByTokenId(1);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testLog.getId(), result.get(0).getId());
    }

    @Test
    void testGetLogsStat() {
        LogQo qo = new LogQo();
        qo.setType(LogType.CONSUME);
        when(logMapper.sumUsedQuota(any(), any(), any(), any(), any(), any(), any())).thenReturn(10000);
        when(logMapper.countRpm(any(), any(), any(), any(), any(), any())).thenReturn(100);
        when(logMapper.sumTpm(any(), any(), any(), any(), any(), any())).thenReturn(15000);

        Map<String, Object> result = logService.getLogsStat(qo);

        assertNotNull(result);
        assertEquals(10000, result.get("quota"));
        assertEquals(100, result.get("rpm"));
        assertEquals(15000, result.get("tpm"));
    }

    @Test
    void testGetLogsStat_NullValues() {
        LogQo qo = new LogQo();
        when(logMapper.sumUsedQuota(any(), any(), any(), any(), any(), any(), any())).thenReturn(null);
        when(logMapper.countRpm(any(), any(), any(), any(), any(), any())).thenReturn(null);
        when(logMapper.sumTpm(any(), any(), any(), any(), any(), any())).thenReturn(null);

        Map<String, Object> result = logService.getLogsStat(qo);

        assertNotNull(result);
        assertEquals(0, result.get("quota"));
        assertEquals(0, result.get("rpm"));
        assertEquals(0, result.get("tpm"));
    }

    @Test
    void testGetUserLogsStat() {
        LogQo qo = new LogQo();
        qo.setType(LogType.CONSUME);
        when(logMapper.sumUsedQuota(any(), any(), any(), any(), any(), any(), any())).thenReturn(10000);
        when(logMapper.countRpm(any(), any(), any(), any(), any(), any())).thenReturn(100);
        when(logMapper.sumTpm(any(), any(), any(), any(), any(), any())).thenReturn(15000);
        when(logService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(testLog));

        Map<String, Object> result = logService.getUserLogsStat(1L, qo);

        assertNotNull(result);
        assertEquals(500, result.get("quota"));
        assertEquals(150, result.get("tpm"));
    }

    @Test
    void testGetUserLogsStat_NullUserId() {
        LogQo qo = new LogQo();
        when(logMapper.sumUsedQuota(any(), any(), any(), any(), any(), any(), any())).thenReturn(10000);
        when(logMapper.countRpm(any(), any(), any(), any(), any(), any())).thenReturn(100);
        when(logMapper.sumTpm(any(), any(), any(), any(), any(), any())).thenReturn(15000);

        Map<String, Object> result = logService.getUserLogsStat(null, qo);

        assertNotNull(result);
        assertEquals(10000, result.get("quota"));
        assertEquals(15000, result.get("tpm"));
    }

    @Test
    void testRecordLog_WithUser() {
        when(userService.getById(1L)).thenReturn(testUser);
        when(logService.save(any(Log.class))).thenReturn(true);

        boolean result = logService.recordLog(1L, LogType.CONSUME, "test log");

        assertTrue(result);
        verify(logService).save(any(Log.class));
    }

    @Test
    void testRecordLog_WithoutUser() {
        when(logService.save(any(Log.class))).thenReturn(true);

        boolean result = logService.recordLog(null, LogType.CONSUME, "test log");

        assertTrue(result);
        verify(logService).save(any(Log.class));
    }

    @Test
    void testRecordLog_WithUserAndAdminInfo() {
        when(userService.getById(1L)).thenReturn(testUser);
        when(logService.save(any(Log.class))).thenReturn(true);

        Map<String, Object> adminInfo = new HashMap<>();
        adminInfo.put("operator", "admin");

        boolean result = logService.recordLog(1L, LogType.CONSUME, "test log", adminInfo);

        assertTrue(result);
        verify(logService).save(any(Log.class));
    }

    @Test
    void testRecordLog_WithAdminInfoOnly() {
        when(logService.save(any(Log.class))).thenReturn(true);

        Map<String, Object> adminInfo = new HashMap<>();
        adminInfo.put("operator", "admin");

        boolean result = logService.recordLog(null, LogType.CONSUME, "test log", adminInfo);

        assertTrue(result);
        verify(logService).save(any(Log.class));
    }

    @Test
    void testRecordConsumeLog() {
        when(userService.getById(1L)).thenReturn(testUser);
        when(request.getHeader("X-Forwarded-For")).thenReturn("192.168.1.1");
        when(logService.save(any(Log.class))).thenReturn(true);

        boolean result = logService.recordConsumeLog(request, 1L, testParams);

        assertTrue(result);
        verify(logService).save(any(Log.class));
    }

    @Test
    void testRecordConsumeLog_WithoutRequest() {
        when(userService.getById(1L)).thenReturn(testUser);
        when(logService.save(any(Log.class))).thenReturn(true);

        boolean result = logService.recordConsumeLog(null, 1L, testParams);

        assertTrue(result);
        verify(logService).save(any(Log.class));
    }

    @Test
    void testRecordConsumeLog_WithoutUser() {
        when(logService.save(any(Log.class))).thenReturn(true);

        boolean result = logService.recordConsumeLog(request, null, testParams);

        assertTrue(result);
        verify(logService).save(any(Log.class));
    }

    @Test
    void testRecordErrorLog() {
        when(userService.getById(1L)).thenReturn(testUser);
        when(request.getHeader("X-Forwarded-For")).thenReturn("192.168.1.1");
        when(logService.save(any(Log.class))).thenReturn(true);

        Map<String, Object> other = new HashMap<>();
        other.put("error", "test error");

        boolean result = logService.recordErrorLog(
                request, 1L, 1, "gpt-4", "test-token",
                "error message", 1, 5, true, "default", other
        );

        assertTrue(result);
        verify(logService).save(any(Log.class));
    }

    @Test
    void testRecordErrorLog_WithoutRequest() {
        when(userService.getById(1L)).thenReturn(testUser);
        when(logService.save(any(Log.class))).thenReturn(true);

        boolean result = logService.recordErrorLog(
                null, 1L, 1, "gpt-4", "test-token",
                "error message", 1, 5, true, "default", null
        );

        assertTrue(result);
        verify(logService).save(any(Log.class));
    }

    @Test
    void testRecordTopupLog() {
        when(userService.getById(1L)).thenReturn(testUser);
        when(logService.save(any(Log.class))).thenReturn(true);

        boolean result = logService.recordTopupLog(
                1L, "test top up", "192.168.1.1", "wechat", "alipay"
        );

        assertTrue(result);
        verify(logService).save(any(Log.class));
    }

    @Test
    void testRecordTopupLog_WithoutUser() {
        when(logService.save(any(Log.class))).thenReturn(true);

        boolean result = logService.recordTopupLog(
                null, "test top up", "192.168.1.1", "wechat", "alipay"
        );

        assertTrue(result);
        verify(logService).save(any(Log.class));
    }

    @Test
    void testRecordLog_WithLogEntity() {
        when(logService.save(any(Log.class))).thenReturn(true);

        testLog.setCreatedAt(null);

        boolean result = logService.recordLog(testLog);

        assertTrue(result);
        assertNotNull(testLog.getCreatedAt());
        verify(logService).save(any(Log.class));
    }

    @Test
    void testRecordLog_WithLogEntityAndCreatedAt() {
        Long timestamp = System.currentTimeMillis() / 1000 - 1000;
        testLog.setCreatedAt(timestamp);
        when(logService.save(any(Log.class))).thenReturn(true);

        boolean result = logService.recordLog(testLog);

        assertTrue(result);
        assertEquals(timestamp, testLog.getCreatedAt());
        verify(logService).save(any(Log.class));
    }

    @Test
    void testDeleteOldLogs() {
        Long timestamp = System.currentTimeMillis() / 1000 - 86400;
        when(logMapper.deleteOldLogs(timestamp, 100)).thenReturn(50);

        int result = logService.deleteOldLogs(timestamp, 100);

        assertEquals(50, result);
        verify(logMapper).deleteOldLogs(timestamp, 100);
    }

    @Test
    void testExportLogs() {
        LogQo qo = new LogQo();
        when(logService.page(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(
                new Page<>(1, 10, 2)
        );

        String result = logService.exportLogs(qo, 1, 10);

        assertNotNull(result);
        assertTrue(result.startsWith("ID,用户ID,创建时间,类型,内容,用户名,令牌名称,模型名称,配额,提示词Token,完成Token,用时,流式,渠道ID,令牌ID,组,IP,请求ID,其他"));
    }

    @Test
    void testExportUserLogs() {
        LogQo qo = new LogQo();
        when(logService.page(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(
                new Page<>(1, 10, 2)
        );

        String result = logService.exportUserLogs(1L, qo, 1, 10);

        assertNotNull(result);
        assertTrue(result.startsWith("ID,用户ID,创建时间,类型,内容,用户名,令牌名称,模型名称,配额,提示词Token,完成Token,用时,流式,渠道ID,令牌ID,组,IP,请求ID,其他"));
    }
}
