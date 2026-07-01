package com.newapi.yzjs.service;

import com.newapi.exception.BusinessException;
import com.newapi.yzjs.config.Config;
import com.newapi.yzjs.constant.Constants;
import com.newapi.yzjs.entity.User;
import com.newapi.yzjs.entity.dto.UserDto;
import com.newapi.yzjs.mapper.UserMapper;
import com.newapi.yzjs.security.JwtTokenProvider;
import com.newapi.yzjs.security.UserPrincipal;
import com.newapi.yzjs.service.impl.CaptchaService;
import com.newapi.yzjs.service.impl.EmailVerificationService;
import com.newapi.yzjs.service.impl.UserServiceImpl;
import com.newapi.util.CryptoUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Map;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceManagementTest {

    private final UserMapper userMapper = mock(UserMapper.class);
    private final IUserRoleService userRoleService = mock(IUserRoleService.class);
    private final UserServiceImpl userService = new UserServiceImpl(
            mock(JwtTokenProvider.class),
            mock(Config.class),
            mock(CaptchaService.class),
            mock(EmailVerificationService.class),
            userRoleService
    );

    UserServiceManagementTest() {
        ReflectionTestUtils.setField(userService, "baseMapper", userMapper);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void adminCreateUserCreatesEnabledUserWithoutCaptchaVerification() {
        loginAs(1L, "root", Constants.ROLE_ROOT_USER);
        when(userMapper.selectCount(any())).thenReturn(0L);
        when(userMapper.insert(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(98L);
            return 1;
        });
        when(userRoleService.assignRolesToUser(98L, List.of(2L))).thenReturn(true);

        UserDto dto = new UserDto();
        dto.setUsername("new-user");
        dto.setPassword("password123");
        dto.setDisplayName("New User");
        dto.setEmail("new-user@example.com");
        dto.setQuota(new BigDecimal("25.50"));
        dto.setRemark("created by admin");

        boolean created = userService.adminCreateUser(dto);

        assertThat(created).isTrue();
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(userCaptor.capture());
        User saved = userCaptor.getValue();
        assertThat(saved.getUsername()).isEqualTo("new-user");
        assertThat(saved.getDisplayName()).isEqualTo("New User");
        assertThat(saved.getRole()).isEqualTo(Constants.ROLE_COMMON_USER);
        assertThat(saved.getStatus()).isEqualTo(Constants.USER_STATUS_ENABLED);
        assertThat(saved.getGroup()).isEqualTo("default");
        assertThat(saved.getQuota()).isEqualByComparingTo("25.50");
        assertThat(saved.getUsedQuota()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(saved.getRequestCount()).isZero();
        assertThat(saved.getTwoFaEnabled()).isFalse();
        assertThat(saved.getPassword()).isNotBlank();
        assertThat(saved.getPassword()).isNotEqualTo("password123");
    }

    @Test
    void adminCreateUserAssignsDefaultMenuRoleForCommonUser() {
        loginAs(1L, "root", Constants.ROLE_ROOT_USER);
        when(userMapper.selectCount(any())).thenReturn(0L);
        when(userMapper.insert(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(99L);
            return 1;
        });
        when(userRoleService.assignRolesToUser(99L, List.of(2L))).thenReturn(true);

        UserDto dto = new UserDto();
        dto.setUsername("menu-user");
        dto.setPassword("password123");
        dto.setRole(Constants.ROLE_COMMON_USER);

        boolean created = userService.adminCreateUser(dto);

        assertThat(created).isTrue();
        verify(userRoleService).assignRolesToUser(99L, List.of(2L));
    }

    @Test
    void adminCreateUserRejectsWhenDefaultMenuRoleAssignmentFails() {
        loginAs(1L, "root", Constants.ROLE_ROOT_USER);
        when(userMapper.selectCount(any())).thenReturn(0L);
        when(userMapper.insert(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(100L);
            return 1;
        });
        when(userRoleService.assignRolesToUser(100L, List.of(2L))).thenReturn(false);

        UserDto dto = new UserDto();
        dto.setUsername("menu-role-fail-user");
        dto.setPassword("password123");
        dto.setRole(Constants.ROLE_COMMON_USER);

        assertThatThrownBy(() -> userService.adminCreateUser(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("默认菜单角色分配失败");
    }

    @Test
    void adminCreateUserRejectsPasswordOutsideRegistrationLength() {
        loginAs(1L, "root", Constants.ROLE_ROOT_USER);

        UserDto dto = new UserDto();
        dto.setUsername("short-password-user");
        dto.setPassword("short");

        assertThatThrownBy(() -> userService.adminCreateUser(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("密码长度需在 8-20 位之间");

        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    void adminCreateUserRejectsPeerOrHigherRoleForNonRootAdmin() {
        loginAs(10L, "admin", Constants.ROLE_ADMIN_USER);

        UserDto dto = new UserDto();
        dto.setUsername("peer-admin");
        dto.setPassword("password123");
        dto.setRole(Constants.ROLE_ADMIN_USER);

        assertThatThrownBy(() -> userService.adminCreateUser(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("无权限设置该角色");

        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    void normalUserCannotAdminCreateUser() {
        loginAs(2L, "normal", Constants.ROLE_COMMON_USER);

        UserDto dto = new UserDto();
        dto.setUsername("created-by-normal");
        dto.setPassword("password123");

        assertThatThrownBy(() -> userService.adminCreateUser(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("无权限");

        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    void normalUserCannotGenerateAccessTokenForAnotherUser() {
        loginAs(2L, "normal", Constants.ROLE_COMMON_USER);

        assertThatThrownBy(() -> userService.generateAccessToken(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("无权限");

        verify(userMapper, never()).selectById(1L);
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void adminCannotGenerateAccessTokenForRootUser() {
        loginAs(10L, "admin", Constants.ROLE_ADMIN_USER);
        User root = new User();
        root.setId(1L);
        root.setUsername("root");
        root.setRole(Constants.ROLE_ROOT_USER);
        when(userMapper.selectById(1L)).thenReturn(root);

        assertThatThrownBy(() -> userService.generateAccessToken(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("无权限");

        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void adminCannotUpdateRootUser() {
        loginAs(10L, "admin", Constants.ROLE_ADMIN_USER);
        User root = new User();
        root.setId(1L);
        root.setUsername("root");
        root.setRole(Constants.ROLE_ROOT_USER);
        when(userMapper.selectById(1L)).thenReturn(root);

        UserDto dto = new UserDto();
        dto.setId(1L);
        dto.setDisplayName("changed root");

        assertThatThrownBy(() -> userService.updateUser(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("无权限");

        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void adminCannotDisableRootUser() {
        loginAs(10L, "admin", Constants.ROLE_ADMIN_USER);
        User root = new User();
        root.setId(1L);
        root.setUsername("root");
        root.setRole(Constants.ROLE_ROOT_USER);
        when(userMapper.selectById(1L)).thenReturn(root);

        assertThatThrownBy(() -> userService.updateUserStatus(1L, Constants.USER_STATUS_DISABLED))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("无权限");

        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void adminCannotAdjustRootQuota() {
        loginAs(10L, "admin", Constants.ROLE_ADMIN_USER);
        User root = new User();
        root.setId(1L);
        root.setUsername("root");
        root.setRole(Constants.ROLE_ROOT_USER);
        root.setQuota(BigDecimal.TEN);
        when(userMapper.selectById(1L)).thenReturn(root);

        assertThatThrownBy(() -> userService.adjustQuota(1L, 10))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("无权限");

        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void adminCannotDeletePeerAdminUser() {
        loginAs(10L, "admin", Constants.ROLE_ADMIN_USER);
        User peerAdmin = new User();
        peerAdmin.setId(11L);
        peerAdmin.setUsername("peer-admin");
        peerAdmin.setRole(Constants.ROLE_ADMIN_USER);
        when(userMapper.selectById(11L)).thenReturn(peerAdmin);

        assertThatThrownBy(() -> userService.deleteUser(11L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("无权限");

        verify(userMapper, never()).deleteById(11L);
    }

    @Test
    void getUserByIdMapsQuotaAndRequestCountFieldsForProfilePage() {
        User user = new User();
        user.setId(3L);
        user.setUsername("profile-user");
        user.setDisplayName("Profile User");
        user.setRole(Constants.ROLE_COMMON_USER);
        user.setStatus(Constants.USER_STATUS_ENABLED);
        user.setQuota(new BigDecimal("123.00"));
        user.setUsedQuota(new BigDecimal("45.00"));
        user.setRequestCount(67);
        when(userMapper.selectById(3L)).thenReturn(user);

        var vo = userService.getUserById(3L);

        assertThat(vo.getDisplayName()).isEqualTo("Profile User");
        assertThat(vo.getQuota()).isEqualByComparingTo("123.00");
        assertThat(vo.getUsedQuota()).isEqualByComparingTo("45.00");
        assertThat(vo.getRequestCount()).isEqualTo(67);
    }

    @Test
    void currentUserCanUpdateSettingsJsonWithoutChangingProfileFields() {
        loginAs(3L, "profile-user", Constants.ROLE_COMMON_USER);
        User user = new User();
        user.setId(3L);
        user.setUsername("profile-user");
        user.setRole(Constants.ROLE_COMMON_USER);
        user.setEmail("old@example.com");
        user.setDisplayName("Profile User");
        user.setSettingJson("{\"language\":\"zh\",\"notify_type\":\"email\"}");
        when(userMapper.selectById(3L)).thenReturn(user);
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        Map<String, Object> saved = userService.updateCurrentUserSettings(Map.of(
                "language", "en",
                "notify_type", "webhook",
                "quota_warning_threshold", 1000,
                "webhook_url", "https://example.com/hook"
        ));

        assertThat(saved)
                .containsEntry("language", "en")
                .containsEntry("notify_type", "webhook")
                .containsEntry("quota_warning_threshold", 1000)
                .containsEntry("webhook_url", "https://example.com/hook");
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(userCaptor.capture());
        User updated = userCaptor.getValue();
        assertThat(updated.getId()).isEqualTo(3L);
        assertThat(updated.getEmail()).isEqualTo("old@example.com");
        assertThat(updated.getDisplayName()).isEqualTo("Profile User");
        assertThat(updated.getSettingJson()).contains("\"language\":\"en\"");
        assertThat(updated.getSettingJson()).contains("\"notify_type\":\"webhook\"");
    }

    @Test
    void currentUserCanBindUniqueEmailWithVerificationCode() {
        loginAs(3L, "profile-user", Constants.ROLE_COMMON_USER);
        User user = new User();
        user.setId(3L);
        user.setUsername("profile-user");
        user.setRole(Constants.ROLE_COMMON_USER);
        when(userMapper.selectById(3L)).thenReturn(user);
        when(userMapper.selectCount(any())).thenReturn(0L);
        when(userMapper.updateById(any(User.class))).thenReturn(1);
        when(userServiceEmailVerification().verify("new@example.com", "bind_email", "123456")).thenReturn(true);

        boolean bound = userService.bindCurrentUserEmail("new@example.com", "123456");

        assertThat(bound).isTrue();
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(userCaptor.capture());
        assertThat(userCaptor.getValue().getEmail()).isEqualTo("new@example.com");
    }

    @Test
    void bindEmailRejectsUsedEmailBeforeConsumingVerificationCode() {
        loginAs(3L, "profile-user", Constants.ROLE_COMMON_USER);
        User user = new User();
        user.setId(3L);
        user.setUsername("profile-user");
        user.setRole(Constants.ROLE_COMMON_USER);
        when(userMapper.selectById(3L)).thenReturn(user);
        when(userMapper.selectCount(any())).thenReturn(1L);

        assertThatThrownBy(() -> userService.bindCurrentUserEmail("used@example.com", "123456"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("邮箱已被使用");

        verify(userServiceEmailVerification(), never()).verify(any(), any(), any());
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void currentUserCanUnbindEmail() {
        loginAs(3L, "profile-user", Constants.ROLE_COMMON_USER);
        User user = new User();
        user.setId(3L);
        user.setUsername("profile-user");
        user.setRole(Constants.ROLE_COMMON_USER);
        user.setEmail("old@example.com");
        when(userMapper.selectById(3L)).thenReturn(user);
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        boolean unbound = userService.unbindCurrentUserEmail();

        assertThat(unbound).isTrue();
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(userCaptor.capture());
        assertThat(userCaptor.getValue().getEmail()).isNull();
    }

    @Test
    void currentCommonUserCanDeleteOwnAccountWithCurrentPassword() {
        loginAs(3L, "profile-user", Constants.ROLE_COMMON_USER);
        User user = new User();
        user.setId(3L);
        user.setUsername("profile-user");
        user.setRole(Constants.ROLE_COMMON_USER);
        user.setPassword(CryptoUtil.passwordHash("current-password"));
        when(userMapper.selectById(3L)).thenReturn(user);
        when(userMapper.deleteById(3L)).thenReturn(1);

        boolean deleted = userService.deleteCurrentUserAccount("current-password");

        assertThat(deleted).isTrue();
        verify(userMapper).deleteById(3L);
    }

    @Test
    void currentUserCannotDeleteOwnAccountWithWrongPassword() {
        loginAs(3L, "profile-user", Constants.ROLE_COMMON_USER);
        User user = new User();
        user.setId(3L);
        user.setUsername("profile-user");
        user.setRole(Constants.ROLE_COMMON_USER);
        user.setPassword(CryptoUtil.passwordHash("current-password"));
        when(userMapper.selectById(3L)).thenReturn(user);

        assertThatThrownBy(() -> userService.deleteCurrentUserAccount("wrong-password"))
                .isInstanceOf(BusinessException.class);

        verify(userMapper, never()).deleteById(3L);
    }

    @Test
    void rootUserCannotDeleteOwnAccount() {
        loginAs(1L, "root", Constants.ROLE_ROOT_USER);
        User user = new User();
        user.setId(1L);
        user.setUsername("root");
        user.setRole(Constants.ROLE_ROOT_USER);
        user.setPassword(CryptoUtil.passwordHash("current-password"));
        when(userMapper.selectById(1L)).thenReturn(user);

        assertThatThrownBy(() -> userService.deleteCurrentUserAccount("current-password"))
                .isInstanceOf(BusinessException.class);

        verify(userMapper, never()).deleteById(1L);
    }

    private void loginAs(Long id, String username, Integer role) {
        var principal = new UserPrincipal(id, username, "pwd", role, Collections.emptyList());
        var authentication = new UsernamePasswordAuthenticationToken(principal, "pwd", principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    private EmailVerificationService userServiceEmailVerification() {
        return (EmailVerificationService) ReflectionTestUtils.getField(userService, "emailVerificationService");
    }
}
