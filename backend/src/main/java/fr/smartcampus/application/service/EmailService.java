package fr.smartcampus.application.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private static final int MAX_RETRIES = 3;
    private static final long RETRY_DELAY_MS = 1000;

    private final JavaMailSender mailSender;

    @Value("${app.email.max-retries:3}")
    private int maxRetries;

    @Async
    public void sendEmail(String to, String subject, String body) {
        retryIfNeeded(() -> {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("noreply@smartcampus.com");
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent to {} with subject: {}", to, subject);
        }, to, subject);
    }

    @Async
    public void sendHtmlEmail(String to, String subject, String htmlBody) {
        retryIfNeeded(() -> {
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
                helper.setFrom("noreply@smartcampus.com");
                helper.setTo(to);
                helper.setSubject(subject);
                helper.setText(htmlBody, true);
                mailSender.send(message);
                log.info("HTML email sent to {} with subject: {}", to, subject);
            } catch (MessagingException e) {
                log.error("Failed to send email to {}: {}", to, e.getMessage());
                throw new RuntimeException("Failed to send email", e);
            }
        }, to, subject);
    }

    @Async
    public void sendPasswordResetEmail(String to, String resetToken) {
        String subject = "SmartCampus - Password Reset Request";
        String htmlBody = """
                <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
                    <h2 style="color: #333;">Password Reset Request</h2>
                    <p>Hello,</p>
                    <p>You have requested to reset your password. Please use the following token:</p>
                    <div style="background-color: #f4f4f4; padding: 15px; border-radius: 5px; text-align: center; margin: 20px 0;">
                        <code style="font-size: 18px; color: #e74c3c; font-weight: bold;">%s</code>
                    </div>
                    <p>This token will expire in 30 minutes.</p>
                    <p>If you did not request a password reset, please ignore this email.</p>
                    <hr style="border: none; border-top: 1px solid #eee; margin: 20px 0;">
                    <p style="color: #999; font-size: 12px;">SmartCampus - University Management System</p>
                </div>
                """.formatted(resetToken);
        sendHtmlEmail(to, subject, htmlBody);
    }

    @Async
    public void sendWelcomeEmail(String to, String username) {
        String subject = "Welcome to SmartCampus!";
        String htmlBody = """
                <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
                    <h2 style="color: #333;">Welcome to SmartCampus!</h2>
                    <p>Hello %s,</p>
                    <p>Your account has been created successfully. You can now access the SmartCampus platform.</p>
                    <p>If you have any questions, please don't hesitate to reach out to our support team.</p>
                    <hr style="border: none; border-top: 1px solid #eee; margin: 20px 0;">
                    <p style="color: #999; font-size: 12px;">SmartCampus - University Management System</p>
                </div>
                """.formatted(username);
        sendHtmlEmail(to, subject, htmlBody);
    }

    private void retryIfNeeded(Runnable emailTask, String to, String subject) {
        Exception lastException = null;
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                emailTask.run();
                return;
            } catch (Exception e) {
                lastException = e;
                log.warn("Failed to send email to {} (attempt {}/{}): {}", to, attempt, maxRetries, e.getMessage());
                if (attempt < maxRetries) {
                    try {
                        Thread.sleep(RETRY_DELAY_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }
        log.error("Failed to send email to {} after {} attempts: {}", to, maxRetries, lastException != null ? lastException.getMessage() : "unknown");
    }
}
