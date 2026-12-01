package com.demo.notification_service.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Async
    public void sendOtpEmail(String userEmail, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderEmail);
        message.setTo(userEmail);
        message.setSubject("Your OTP Code");
        message.setText("Your OTP code is: " + otp);
        mailSender.send(message);
    }

    @Async
    public void sendWelcomeEmail(String userEmail, String name) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderEmail);
        message.setTo(userEmail);
        message.setSubject("Welcome to Our Platform!");
        message.setText("Hi " + name + ",\n\nThank you for registering with us. Your account is now active!");
        mailSender.send(message);
    }

    @Async
    public void sendGreetingEmail(String userEmail, String name, String subject, String messageBody) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderEmail);
        message.setTo(userEmail);
        message.setSubject(subject);
        // Soft-coded dynamic message with user's name
        message.setText("Hi " + name + ",\n\n" + messageBody);
        mailSender.send(message);
    }
}