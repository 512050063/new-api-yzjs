
package com.newapi.yzjs.service.impl;

import com.newapi.exception.BusinessException;
import com.newapi.yzjs.config.Config;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * 邮件发送服务。
 *
 * <p>默认对接阿里云企业邮箱（免费版）：
 * <ul>
 *   <li>SMTP 服务器：smtp.qiye.aliyun.com</li>
 *   <li>端口：465（SSL）</li>
 *   <li>认证：使用完整邮箱账号 + 客户端授权密码（非登录密码）</li>
 *   <li>发件域名需已通过备案，建议配置 SPF / DKIM 避免进入垃圾箱</li>
 * </ul>
 *
 * <p>也可通过 {@code newapi.smtp.provider} 切换到其他服务商（qq / 163 / gmail / custom），
 * 对应走 STARTTLS / 自定义参数逻辑。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final Config config;

    /**
     * 根据配置构造 JavaMailSender。
     * 当 provider == "aliyun"（或为空）时启用 SSL + SSLSocketFactory；
     * 其他提供商走通用 STARTTLS 逻辑。
     */
    private JavaMailSenderImpl buildSender() {
        if (isBlank(config.getSmtpServer())) {
            throw new BusinessException("邮件服务暂不可用，请稍后重试");
        }
        if (isBlank(config.getSmtpAccount()) || isBlank(config.getSmtpToken())) {
            throw new BusinessException("邮件服务暂不可用，请稍后重试");
        }

        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(config.getSmtpServer());
        sender.setPort(config.getSmtpPort() != null ? config.getSmtpPort() : 465);
        sender.setUsername(config.getSmtpAccount());
        sender.setPassword(config.getSmtpToken());
        sender.setDefaultEncoding(StandardCharsets.UTF_8.name());

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "15000");
        props.put("mail.smtp.writetimeout", "10000");

        String provider = config.getSmtpProvider();
        if (provider == null || provider.isBlank() || "aliyun".equalsIgnoreCase(provider)) {
            // 阿里云企业邮箱（免费版）推荐：465 端口 + SSLSocketFactory
            props.put("mail.smtp.ssl.enable", "true");
            props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
            props.put("mail.smtp.socketFactory.port", String.valueOf(sender.getPort()));
            props.put("mail.smtp.socketFactory.fallback", "false");
        } else {
            // 其他服务商走 STARTTLS 逻辑
            props.put("mail.smtp.starttls.enable", "true");
            if (Boolean.TRUE.equals(config.getSmtpSslEnabled())) {
                props.put("mail.smtp.ssl.enable", "true");
                props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
                props.put("mail.smtp.socketFactory.port", String.valueOf(sender.getPort()));
            }
        }

        if (Boolean.TRUE.equals(config.getSmtpForceAuthLogin())) {
            props.put("mail.smtp.auth.login.disable", "false");
            props.put("mail.smtp.auth.mechanisms", "LOGIN PLAIN");
        }

        sender.setJavaMailProperties(props);
        return sender;
    }

    public void sendVerifyCode(String toEmail, String code, String scene) {
        if (toEmail == null || toEmail.isBlank()) {
            throw new BusinessException("邮箱不能为空");
        }
        JavaMailSenderImpl sender = buildSender();

        String from = isBlank(config.getSmtpFrom()) ? config.getSmtpAccount() : config.getSmtpFrom();
        String subject = "register".equalsIgnoreCase(scene)
                ? "【New API】注册验证码"
                : "【New API】密码重置验证码";
        String html = buildHtml(subject, code);

        String maskedEmail = maskEmail(toEmail);
        String provider = config.getSmtpProvider();
        log.info("Sending verify email via provider={}, to={}, scene={}", provider, maskedEmail, scene);

        int maxAttempts = 1 + Math.max(0, config.getSmtpRetries() == null ? 0 : config.getSmtpRetries());
        long delayMs = config.getSmtpRetryDelayMs() == null ? 1000L : Math.max(0, config.getSmtpRetryDelayMs());

        Exception lastErr = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                MimeMessage message = sender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
                helper.setFrom(new InternetAddress(from));
                helper.setTo(new InternetAddress(toEmail));
                helper.setSubject(subject);
                helper.setText(html, true);
                sender.send(message);
                log.info("Verify email sent via provider={}, to={}, scene={}, attempt={}",
                        provider, maskedEmail, scene, attempt);
                return;
            } catch (BusinessException e) {
                throw e;
            } catch (Exception e) {
                lastErr = e;
                String rootMsg = extractRootMessage(e);
                log.warn("Send verify email failed (attempt={}/{}, provider={}, to={}): {}",
                        attempt, maxAttempts, provider, maskedEmail, rootMsg);
                if (attempt < maxAttempts && delayMs > 0) {
                    try {
                        Thread.sleep(delayMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }

        String rootMsg = lastErr != null ? extractRootMessage(lastErr) : "未知错误";
        log.error("Send verify email finally failed after {} attempts (provider={}, to={}): {}",
                maxAttempts, provider, maskedEmail, rootMsg);
        throw new BusinessException("邮件发送失败，请稍后重试");
    }

    /**
     * 发送测试邮件（供管理员验证邮箱配置）。
     */
    public void sendTestEmail(String toEmail) {
        if (toEmail == null || toEmail.isBlank()) {
            throw new BusinessException("邮箱不能为空");
        }
        JavaMailSenderImpl sender = buildSender();
        String from = isBlank(config.getSmtpFrom()) ? config.getSmtpAccount() : config.getSmtpFrom();
        String subject = "【New API】邮件发送测试";
        String html = "<html><body style='font-family: -apple-system, BlinkMacSystemFont, \"Segoe UI\", sans-serif;'>"
                + "<div style='max-width:560px;margin:0 auto;border:1px solid #e5e7eb;border-radius:8px;padding:24px;background:#ffffff;'>"
                + "<h2 style='margin-top:0;color:#111827;'>" + subject + "</h2>"
                + "<p style='color:#374151;font-size:14px;line-height:1.6;'>"
                + "这是一封测试邮件。如果您收到此邮件，说明系统的 SMTP 配置工作正常。</p>"
                + "<hr style='border:none;border-top:1px solid #e5e7eb;margin:16px 0;'>"
                + "<p style='color:#9ca3af;font-size:12px;margin:0;'>New API 系统 · 请勿回复</p>"
                + "</div></body></html>";

        String maskedEmail = maskEmail(toEmail);
        String provider = config.getSmtpProvider();
        int maxAttempts = 1 + Math.max(0, config.getSmtpRetries() == null ? 0 : config.getSmtpRetries());
        long delayMs = config.getSmtpRetryDelayMs() == null ? 1000L : Math.max(0, config.getSmtpRetryDelayMs());

        Exception lastErr = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                MimeMessage message = sender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
                helper.setFrom(new InternetAddress(from));
                helper.setTo(new InternetAddress(toEmail));
                helper.setSubject(subject);
                helper.setText(html, true);
                sender.send(message);
                log.info("Test email sent via provider={}, to={}, attempt={}", provider, maskedEmail, attempt);
                return;
            } catch (BusinessException e) {
                throw e;
            } catch (Exception e) {
                lastErr = e;
                String rootMsg = extractRootMessage(e);
                log.warn("Send test email failed (attempt={}/{}, provider={}, to={}): {}",
                        attempt, maxAttempts, provider, maskedEmail, rootMsg);
                if (attempt < maxAttempts && delayMs > 0) {
                    try {
                        Thread.sleep(delayMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }
        String rootMsg = lastErr != null ? extractRootMessage(lastErr) : "未知错误";
        log.error("Send test email finally failed after {} attempts (provider={}, to={}): {}",
                maxAttempts, provider, maskedEmail, rootMsg);
        throw new BusinessException("测试邮件发送失败，请检查 SMTP 配置");
    }

    private String buildHtml(String subject, String code) {
        return "<html><body style='font-family: -apple-system, BlinkMacSystemFont, \"Segoe UI\", sans-serif;'>"
                + "<div style='max-width:560px;margin:0 auto;border:1px solid #e5e7eb;border-radius:8px;padding:24px;background:#ffffff;'>"
                + "<h2 style='margin-top:0;color:#111827;'>" + subject + "</h2>"
                + "<p style='color:#374151;font-size:14px;line-height:1.6;'>尊敬的用户：</p>"
                + "<p style='color:#374151;font-size:14px;line-height:1.6;'>您正在 New API 进行操作，本次验证码为：</p>"
                + "<div style='margin:16px 0;padding:12px 20px;background:#f3f4f6;border-radius:6px;font-size:22px;font-weight:600;letter-spacing:4px;color:#111827;text-align:center;'>"
                + code
                + "</div>"
                + "<p style='color:#6b7280;font-size:13px;line-height:1.6;'>"
                + "10 分钟内有效，请勿将验证码转发或告知他人。<br>"
                + "如非本人操作，请忽略本邮件。"
                + "</p>"
                + "<hr style='border:none;border-top:1px solid #e5e7eb;margin:16px 0;'>"
                + "<p style='color:#9ca3af;font-size:12px;margin:0;'>New API 系统 · 请勿回复</p>"
                + "</div></body></html>";
    }

    private String maskEmail(String email) {
        if (email == null) {
            return "";
        }
        int at = email.indexOf('@');
        if (at <= 1) {
            return email;
        }
        String user = email.substring(0, at);
        String domain = email.substring(at);
        int visible = Math.min(3, user.length());
        return user.substring(0, visible) + "***" + domain;
    }

    private String extractRootMessage(Throwable e) {
        Throwable root = e;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        String msg = root.getMessage();
        return msg == null ? root.getClass().getSimpleName() : msg;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
