package com.newapi.yzjs.controller;

import com.newapi.yzjs.constant.Constants;
import com.newapi.yzjs.dto.dashboard.DashboardAdminQuery;
import com.newapi.yzjs.security.UserPrincipal;
import com.newapi.yzjs.service.DashboardAdminUsageService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DashboardAdminControllerTest {

    private final DashboardAdminUsageService service = mock(DashboardAdminUsageService.class);
    private final DashboardAdminController controller = new DashboardAdminController(service);

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void overviewReturns401WhenUserIsNotLoggedIn() {
        var result = controller.overview(null, null, "quota");

        assertThat(result.getSuccess()).isFalse();
        assertThat(result.getCode()).isEqualTo(401);
        verifyNoInteractions(service);
    }

    @Test
    void overviewReturns403WhenUserIsNormalAdminNotRoot() {
        loginAs(7L, "admin", Constants.ROLE_ADMIN_USER);

        var result = controller.overview(null, null, "quota");

        assertThat(result.getSuccess()).isFalse();
        assertThat(result.getCode()).isEqualTo(403);
        verifyNoInteractions(service);
    }

    @Test
    void overviewAllowsOnlyRootUser() {
        loginAs(1L, "root", Constants.ROLE_ROOT_USER);

        var result = controller.overview(null, null, "quota");

        assertThat(result.getSuccess()).isTrue();
        assertThat(result.getCode()).isEqualTo(200);
    }

    @Test
    void overviewAcceptsEpochMillisecondsForItsDateRange() throws Exception {
        loginAs(1L, "root", Constants.ROLE_ROOT_USER);
        when(service.getOverview(any(DashboardAdminQuery.class))).thenReturn(Map.of());
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        mockMvc.perform(get("/api/dashboard/admin/overview")
                        .param("startTime", "1784253744000")
                        .param("endTime", "1784858544000"))
                .andExpect(status().isOk());
    }

    private void loginAs(Long id, String username, Integer role) {
        var principal = new UserPrincipal(id, username, "pwd", role, Collections.emptyList());
        var authentication = new UsernamePasswordAuthenticationToken(principal, "pwd", principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
