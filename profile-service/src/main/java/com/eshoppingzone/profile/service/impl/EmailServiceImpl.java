package com.eshoppingzone.profile.service.impl;

import com.eshoppingzone.profile.service.EmailService;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final JavaMailSender mailSender;

    @Value("${app.frontend-url:http://localhost:8080}")
    private String frontendUrl;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    @Override
    public void sendPasswordResetEmail(String recipientEmail, String recipientName, String resetToken) {
        String resetUrl = frontendUrl + "/reset-password?token=" + resetToken;

        log.info("================================================================================");
        log.info("📧 PASSWORD RESET EMAIL DISPATCHED FOR: {}", recipientEmail);
        log.info("👤 Recipient Name: {}", recipientName);
        log.info("🔑 Reset Token: {}", resetToken);
        log.info("🔗 Direct Reset URL: {}", resetUrl);
        log.info("================================================================================");

        if (mailUsername == null || mailUsername.isBlank() || mailPassword == null || mailPassword.isBlank()) {
            log.warn("⚠️ SMTP credentials not configured (MAIL_USERNAME / MAIL_PASSWORD is empty).");
            log.warn("👉 To receive real emails in your Gmail inbox, set your Gmail address and 16-character Google App Password in profile-service/src/main/resources/application.yml or via environment variables.");
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(mailUsername, "EShoppingZone Security");
            helper.setTo(recipientEmail);
            helper.setSubject("Reset Your EShoppingZone Account Password");

            String htmlContent = buildResetPasswordHtml(recipientName, resetUrl);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("✅ Password reset email successfully delivered via Gmail SMTP to {}", recipientEmail);
        } catch (Exception e) {
            log.error("❌ Failed to send email via Gmail SMTP to {}: {}", recipientEmail, e.getMessage(), e);
        }
    }

    private String buildResetPasswordHtml(String name, String resetUrl) {
        return "<!DOCTYPE html>"
                + "<html>"
                + "<head><meta charset='utf-8'></head>"
                + "<body style='font-family: Arial, sans-serif; background-color: #f8fafc; margin: 0; padding: 30px;'>"
                + "  <div style='max-width: 560px; margin: 0 auto; background: #ffffff; border-radius: 16px; border: 1px solid #e2e8f0; padding: 32px; box-shadow: 0 4px 12px rgba(0,0,0,0.05);'>"
                + "    <div style='text-align: center; margin-bottom: 24px;'>"
                + "      <div style='display: inline-block; background: #FF6A00; color: #ffffff; padding: 10px 18px; border-radius: 12px; font-weight: bold; font-size: 20px;'>🛍️ EShoppingZone</div>"
                + "    </div>"
                + "    <h2 style='color: #172033; font-size: 22px; margin-bottom: 12px; text-align: center;'>Password Reset Request</h2>"
                + "    <p style='color: #475569; font-size: 15px; line-height: 1.6;'>Hello <strong>" + (name != null ? name : "Valued Customer") + "</strong>,</p>"
                + "    <p style='color: #475569; font-size: 15px; line-height: 1.6;'>We received a request to reset your password for your EShoppingZone account. Click the button below to proceed with setting a new password:</p>"
                + "    <div style='text-align: center; margin: 30px 0;'>"
                + "      <a href='" + resetUrl + "' style='background-color: #FF6A00; color: #ffffff; padding: 14px 28px; text-decoration: none; border-radius: 10px; font-weight: bold; font-size: 16px; display: inline-block; box-shadow: 0 4px 12px rgba(255, 106, 0, 0.3);'>🔒 Reset My Password</a>"
                + "    </div>"
                + "    <p style='color: #64748b; font-size: 13px; line-height: 1.5;'>Or copy and paste this link into your browser:<br><a href='" + resetUrl + "' style='color: #FF6A00; word-break: break-all;'>" + resetUrl + "</a></p>"
                + "    <hr style='border: none; border-top: 1px solid #f1f5f9; margin: 24px 0;'>"
                + "    <p style='color: #94a3b8; font-size: 12px; text-align: center; margin: 0;'>This link is valid for 30 minutes. If you did not make this request, you can safely ignore this email.</p>"
                + "  </div>"
                + "</body>"
                + "</html>";
    }
}
