package com.auth.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@auth.com}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Async
    public void sendOtpEmail(String to, String otp) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject("Your Authentication OTP Code");
            message.setText(buildOtpEmailBody(otp));

            mailSender.send(message);
            logger.info("OTP email sent successfully to: {}", to);
        } catch (Exception e) {
            logger.error("Failed to send OTP email to: {}", to, e);
            // In development, log the OTP if email fails
            logger.warn("DEV MODE - OTP for {}: {}", to, otp);
        }
    }

    private String buildOtpEmailBody(String otp) {
        return String.format("""
                Your One-Time Password (OTP) for authentication:

                %s

                This code will expire in 10 minutes.

                If you did not request this code, please ignore this email.

                Best regards,
                Auth System
                """, otp);
    }
}
