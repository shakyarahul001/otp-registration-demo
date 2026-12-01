package com.demo.registration_service.service;

import com.demo.registration_service.dto.BulkGreetingEmailRequest;
import com.demo.registration_service.dto.OtpEmailRequest;
import com.demo.registration_service.dto.WelcomeEmailRequest;
import com.demo.registration_service.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class NotificationClientService {

    private final RestClient restClient;

    public NotificationClientService(
            RestClient.Builder restClientBuilder,
            @Value("${notification.service.url}") String notificationServiceUrl) {
        this.restClient = restClientBuilder.baseUrl(notificationServiceUrl).build();
    }

    @Async
    public void sendOtpAsync(String email, String otp) {
        restClient.post()
                .uri("/api/notify/send-otp")
                .body(new OtpEmailRequest(email, otp))
                .retrieve()
                .toBodilessEntity();
    }

    @Async
    public void sendWelcomeAsync(String email, String name) {
        restClient.post()
                .uri("/api/notify/send-welcome")
                .body(new WelcomeEmailRequest(email, name))
                .retrieve()
                .toBodilessEntity();
    }

    @Async
    public void sendBulkGreetingsAsync(List<User> users, String subject, String messageBody) {
        for (User user : users) {
            restClient.post()
                    .uri("/api/notify/send-greeting")
                    .body(new BulkGreetingEmailRequest(
                            user.getEmail(),
                            user.getName(),
                            subject,
                            messageBody
                    ))
                    .retrieve()
                    .toBodilessEntity();
        }
    }
}