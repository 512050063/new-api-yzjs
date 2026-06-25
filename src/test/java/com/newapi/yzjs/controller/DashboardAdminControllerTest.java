package com.newapi.yzjs.controller;

import com.newapi.yzjs.constant.Constants;
import com.newapi.yzjs.security.UserPrincipal;
import com.newapi.yzjs.service.DashboardAdminUsageService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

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

    private void loginAs(Long id, String username, Integer role) {
        var principal = new UserPrincipal(id, username, "pwd", role, Collections.emptyList());
        var authentication = new UsernamePasswordAuthenticationToken(principal, "pwd", principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
