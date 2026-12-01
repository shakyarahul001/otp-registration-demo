package com.demo.notification_service.dto;

public record BulkGreetingEmailRequest(String email, String name, String subject, String messageBody) {
}