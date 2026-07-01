package com.newapi.yzjs.controller;

import com.newapi.yzjs.service.IAbilityService;
import com.newapi.yzjs.service.IChannelService;
import com.newapi.yzjs.service.ILogService;
import com.newapi.yzjs.service.IModelService;
import com.newapi.yzjs.service.IOptionService;
import com.newapi.yzjs.service.IUserService;
import com.newapi.yzjs.service.impl.CaptchaService;
import com.newapi.yzjs.service.impl.EmailService;
import com.newapi.yzjs.service.impl.EmailVerificationService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SuppressWarnings("unchecked")
class UserControllerBatchQuotaTest {

    private final IUserService userService = mock(IUserService.class);
    private final UserController controller = new UserController(
            userService,
            mock(IModelService.class),
            mock(ILogService.class),
            mock(IAbilityService.class),
            mock(IOptionService.class),
            mock(IChannelService.class),
            mock(CaptchaService.class),
            mock(EmailVerificationService.class),
            mock(EmailService.class)
    );

    @Test
    void batchAdjustQuotaConvertsJsonNumberIdsToLongs() {
        when(userService.batchAdjustQuota(List.of(1L, 2L), 10)).thenReturn(true);

        controller.batchAdjustQuota(Map.of("ids", List.of(1, 2), "quota", 10));

        ArgumentCaptor<List<Long>> idsCaptor = ArgumentCaptor.forClass(List.class);
        verify(userService).batchAdjustQuota(idsCaptor.capture(), org.mockito.ArgumentMatchers.eq(10));
        assertThat(idsCaptor.getValue()).containsExactly(1L, 2L);
    }

    @Test
    void batchOverrideQuotaConvertsJsonNumberIdsToLongs() {
        when(userService.batchOverrideQuota(List.of(3L, 4L), 20)).thenReturn(true);

        controller.batchOverrideQuota(Map.of("ids", List.of(3, 4), "quota", 20));

        ArgumentCaptor<List<Long>> idsCaptor = ArgumentCaptor.forClass(List.class);
        verify(userService).batchOverrideQuota(idsCaptor.capture(), org.mockito.ArgumentMatchers.eq(20));
        assertThat(idsCaptor.getValue()).containsExactly(3L, 4L);
    }
}
