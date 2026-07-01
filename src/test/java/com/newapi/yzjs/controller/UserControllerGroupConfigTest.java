package com.newapi.yzjs.controller;

import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.Channel;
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

import java.util.Map;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserControllerGroupConfigTest {

    private final IOptionService optionService = mock(IOptionService.class);
    private final IAbilityService abilityService = mock(IAbilityService.class);
    private final IChannelService channelService = mock(IChannelService.class);
    private final UserController controller = new UserController(
            mock(IUserService.class),
            mock(IModelService.class),
            mock(ILogService.class),
            abilityService,
            optionService,
            channelService,
            mock(CaptchaService.class),
            mock(EmailVerificationService.class),
            mock(EmailService.class)
    );

    @Test
    void getUserGroupsFallsBackWhenGroupOptionsParseToNull() {
        when(optionService.getOptionValue(eq("GroupRatio"), anyString())).thenReturn("null");
        when(optionService.getOptionValue(eq("GroupGroupRatio"), anyString())).thenReturn("null");
        when(optionService.getOptionValue(eq("UserUsableGroups"), anyString())).thenReturn("null");
        when(optionService.getOptionValue(eq("AutoGroups"), anyString())).thenReturn("null");

        assertThatCode(controller::getUserGroups).doesNotThrowAnyException();

        Result<Map<String, Map<String, Object>>> result = controller.getUserGroups();
        assertThat(result.getSuccess()).isTrue();
        assertThat(result.getData()).containsKey("default");
    }

    @Test
    void getUserModelsFallsBackWhenUsableGroupsParseToNull() {
        when(optionService.getOptionValue(eq("UserUsableGroups"), anyString())).thenReturn("null");
        when(abilityService.getEnabledModelsByGroup(anyString())).thenReturn(List.of());
        when(channelService.getEnabledChannels()).thenReturn(List.<Channel>of());

        assertThatCode(controller::getUserModels).doesNotThrowAnyException();

        Result<List<String>> result = controller.getUserModels();
        assertThat(result.getSuccess()).isTrue();
        assertThat(result.getData()).isEmpty();
    }
}
