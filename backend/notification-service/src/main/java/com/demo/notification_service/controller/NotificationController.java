package com.demo.notification_service.controller;

import com.demo.notification_service.dto.BulkGreetingEmailRequest;
import com.demo.notification_service.dto.OtpEmailRequest;
import com.demo.notification_service.dto.WelcomeEmailRequest;
import com.demo.notification_service.service.EmailService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notify")
public class NotificationController {

    private final EmailService emailService;

    public NotificationController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/send-otp")
    public ResponseEntity<Void> sendOtpEmail(@RequestBody OtpEmailRequest request) {
        emailService.sendOtpEmail(request.email(), request.otp());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/send-welcome")
    public ResponseEntity<Void> sendWelcomeEmail(@RequestBody WelcomeEmailRequest request) {
        emailService.sendWelcomeEmail(request.email(), request.name());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/send-greeting")
    public ResponseEntity<Void> sendGreetingEmail(@RequestBody BulkGreetingEmailRequest request) {
        emailService.sendGreetingEmail(request.email(), request.name(), request.subject(), request.messageBody());
        return ResponseEntity.accepted().build();
    }
}