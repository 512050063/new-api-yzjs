package com.newapi.yzjs.service.impl;

import com.newapi.yzjs.config.Config;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class EmailServiceTest {

    private final EmailService emailService = new EmailService(mock(Config.class));

    @Test
    void resolveVerifyCodeSubjectUsesBindEmailSubjectForEmailBindingScene() {
        assertThat(emailService.resolveVerifyCodeSubject("bind_email"))
                .isEqualTo("【New API】绑定邮箱验证码");
    }

    @Test
    void resolveVerifyCodeSubjectKeepsRegisterAndPasswordResetSubjects() {
        assertThat(emailService.resolveVerifyCodeSubject("register"))
                .isEqualTo("【New API】注册验证码");
        assertThat(emailService.resolveVerifyCodeSubject("reset_password"))
                .isEqualTo("【New API】密码重置验证码");
    }

    @Test
    void resolveVerifyCodeSubjectFallsBackToGenericEmailCodeSubject() {
        assertThat(emailService.resolveVerifyCodeSubject("unknown"))
                .isEqualTo("【New API】邮箱验证码");
    }
}
