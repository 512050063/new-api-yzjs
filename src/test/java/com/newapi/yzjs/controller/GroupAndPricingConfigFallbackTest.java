package com.newapi.yzjs.controller;

import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.service.IOptionService;
import com.newapi.yzjs.service.IUserService;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GroupAndPricingConfigFallbackTest {

    @Test
    void groupControllerFallsBackWhenGroupOptionsParseToNull() {
        IOptionService optionService = optionServiceReturningJsonNull();
        GroupController controller = new GroupController(optionService, mock(IUserService.class));

        assertThatCode(controller::getUserGroups).doesNotThrowAnyException();

        Result<Map<String, Map<String, Object>>> result = controller.getUserGroups();
        assertThat(result.getSuccess()).isTrue();
        assertThat(result.getData()).containsKey("default");
    }



    private IOptionService optionServiceReturningJsonNull() {
        IOptionService optionService = mock(IOptionService.class);
        when(optionService.getOptionValue(eq("GroupRatio"), anyString())).thenReturn("null");
        when(optionService.getOptionValue(eq("GroupGroupRatio"), anyString())).thenReturn("null");
        when(optionService.getOptionValue(eq("UserUsableGroups"), anyString())).thenReturn("null");
        when(optionService.getOptionValue(eq("AutoGroups"), anyString())).thenReturn("null");
        return optionService;
    }
}
