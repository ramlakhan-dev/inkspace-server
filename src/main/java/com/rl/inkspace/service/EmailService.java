package com.rl.inkspace.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender javaMailSender;

    public void sendVerificationEmail(
        String to,
        String verificationLink
    ) {
        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(to);
        message.setSubject("InkSpace: Verify your Email");
        message.setText(
                "Click the link below to verify your email:\n\n" + verificationLink
        );

        javaMailSender.send(message);
    }

    public void sendResetPasswordEmail(
            String to,
            String resetLink
    ) {
        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(to);
        message.setSubject("InkSpace: Reset your password");
        message.setText(
                "Click the link below to reset your password:\n\n" + resetLink
        );

        javaMailSender.send(message);
    }
}
