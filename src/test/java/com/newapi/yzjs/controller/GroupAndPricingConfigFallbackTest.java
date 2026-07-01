package com.newapi.yzjs.controller;

import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.vo.UsableGroupVo;
import com.newapi.yzjs.service.IAbilityService;
import com.newapi.yzjs.service.IModelService;
import com.newapi.yzjs.service.IOptionService;
import com.newapi.yzjs.service.IUserService;
import com.newapi.yzjs.service.IVendorService;
import com.newapi.yzjs.service.impl.PricingServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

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

    @Test
    void pricingServiceFallsBackWhenGroupOptionsParseToNull() {
        PricingServiceImpl pricingService = new PricingServiceImpl();
        ReflectionTestUtils.setField(pricingService, "optionService", optionServiceReturningJsonNull());
        ReflectionTestUtils.setField(pricingService, "abilityService", mock(IAbilityService.class));
        ReflectionTestUtils.setField(pricingService, "modelService", mock(IModelService.class));
        ReflectionTestUtils.setField(pricingService, "vendorService", mock(IVendorService.class));

        assertThatCode(() -> pricingService.getGroupRatio(null)).doesNotThrowAnyException();
        assertThatCode(() -> pricingService.getUserUsableGroups(null)).doesNotThrowAnyException();
        assertThatCode(() -> pricingService.getAutoGroups(null)).doesNotThrowAnyException();

        Map<String, Double> groupRatio = pricingService.getGroupRatio(null);
        Map<String, UsableGroupVo> usableGroups = pricingService.getUserUsableGroups(null);
        assertThat(groupRatio).containsEntry("default", 1.0);
        assertThat(usableGroups).containsKey("default");
        assertThat(pricingService.getAutoGroups(null)).containsExactly("default");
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
