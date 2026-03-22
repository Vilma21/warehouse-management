package com.warehouse.warehouse_management.service.serviceImpl;

import com.warehouse.warehouse_management.exception.EmailSendingException;
import com.warehouse.warehouse_management.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Log4j2
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    public void sendPasswordResetEmail(String to, String token) {
        log.info("Sending password reset email to={}", to);
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject("Password reset request");
        message.setText("""
                We received a request to reset your password.

                Use this reset token:
                %s

                If you did not request a password reset, please ignore this email.
                """.formatted(token));

        try {
            log.info("Password reset email sent successfully to={}", to);
            mailSender.send(message);
        } catch (MailException ex) {
            log.error("Failed to send password reset email to={}", to, ex);
            throw new EmailSendingException("Failed to send password reset email");
        }
    }
}
