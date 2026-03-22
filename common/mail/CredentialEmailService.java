package com.testingSecurity.beCareful.common.mail;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Slf4j
public class CredentialEmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from:no-reply@library.local}")
    private String fromEmail;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    public boolean sendLibrarianCredentials(String recipientEmail, String loginEmail, String temporaryPassword) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            String sender = resolveSenderEmail();
            if (StringUtils.hasText(sender)) {
                message.setFrom(sender);
            }
            message.setTo(recipientEmail);
            message.setSubject("Your Librarian Account Credentials");
            message.setText(buildBody(loginEmail, temporaryPassword));
            mailSender.send(message);
            return true;
        } catch (MailException ex) {
            log.error("Failed to send librarian credentials email to {}", recipientEmail, ex);
            return false;
        }
    }

    public boolean sendVerificationCode(String recipientEmail, String code) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            String sender = resolveSenderEmail();
            if (StringUtils.hasText(sender)) {
                message.setFrom(sender);
            }
            message.setTo(recipientEmail);
            message.setSubject("Verify your email");
            message.setText(String.join("\n",
                    "Welcome to our website.",
                    "",
                    "Your verification code is: " + code,
                    "This code expires in 10 minutes.",
                    "",
                    "Library Team"));
            mailSender.send(message);
            return true;
        } catch (MailException ex) {
            log.error("Failed to send verification email to {}", recipientEmail, ex);
            return false;
        }
    }

    public boolean sendWelcomeMessage(String recipientEmail, String firstName) {
        return sendWelcomeMessage(recipientEmail, firstName, null);
    }

    public boolean sendWelcomeMessage(String recipientEmail, String firstName, String activationLink) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            String sender = resolveSenderEmail();
            if (StringUtils.hasText(sender)) {
                message.setFrom(sender);
            }
            message.setTo(recipientEmail);
            message.setSubject("Welcome to our library");
            String body = String.join("\n",
                    "Hello " + firstName + ",",
                    "",
                    "Welcome to our website.",
                    "Your registration was successful.");

            if (StringUtils.hasText(activationLink)) {
                body = body + String.join("\n",
                        "",
                        "Please activate your email by clicking this link:",
                        activationLink);
            }

            body = body + String.join("\n",
                    "",
                    "Library Team");

            message.setText(body);
            mailSender.send(message);
            return true;
        } catch (MailException ex) {
            log.error("Failed to send welcome email to {}", recipientEmail, ex);
            return false;
        }
    }

    public boolean sendPasswordResetCode(String recipientEmail, String code) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            String sender = resolveSenderEmail();
            if (StringUtils.hasText(sender)) {
                message.setFrom(sender);
            }
            message.setTo(recipientEmail);
            message.setSubject("Password Reset Code");
            message.setText(String.join("\n",
                    "We received a request to reset your password.",
                    "Use this code to continue: " + code,
                    "Code expires in 10 minutes.",
                    "",
                    "If you did not request this, ignore this email.",
                    "",
                    "Library Team"));
            mailSender.send(message);
            return true;
        } catch (MailException ex) {
            log.error("Failed to send password reset code to {}", recipientEmail, ex);
            return false;
        }
    }

    private String resolveSenderEmail() {
        if (StringUtils.hasText(fromEmail)) {
            return fromEmail.trim();
        }
        if (StringUtils.hasText(mailUsername)) {
            return mailUsername.trim();
        }
        return "";
    }

    private String buildBody(String loginEmail, String temporaryPassword) {
        return String.join("\n",
                "Hello,",
                "",
                "Your application has been approved. Use these credentials to log in:",
                "Email: " + loginEmail,
                "Temporary Password: " + temporaryPassword,
                "",
                "Please log in and change your password immediately.",
                "",
                "Library Team");
    }
}
