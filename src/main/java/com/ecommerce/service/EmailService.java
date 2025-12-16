package com.ecommerce.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String fromAddress;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public boolean sendPasswordResetEmail(String toEmail, String resetUrl) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setFrom(fromAddress == null || fromAddress.isBlank() ? toEmail : fromAddress);
        message.setSubject("Password Reset Request - Sparkera Store");
        message.setText(buildBody(resetUrl));
        try {
            mailSender.send(message);
            return true;
        } catch (MailException ex) {
            // Log and return false to let the controller show a friendly error instead of 500
            ex.printStackTrace();
            return false;
        }
    }

    private String buildBody(String resetUrl) {
        return "Hello,\n\n" +
                "We received a request to reset your password.\n" +
                "Please click the link below to set a new password (valid for 15 minutes):\n" +
                resetUrl + "\n\n" +
                "If you did not request this, you can ignore this email.\n\n" +
                "Thank you,\nSparkera Store";
    }
}