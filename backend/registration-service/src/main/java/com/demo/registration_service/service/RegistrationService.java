package com.demo.registration_service.service;

import com.demo.registration_service.dto.PendingUser;
import com.demo.registration_service.dto.RegisterRequest;
import com.demo.registration_service.entity.User;
import com.demo.registration_service.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class RegistrationService {

    private final List<PendingUser> pendingUsers = new ArrayList<>();
    private final UserRepository userRepository;
    private final NotificationClientService notificationClientService;
    private final SecureRandom random = new SecureRandom();

    public RegistrationService(
            UserRepository userRepository,
            NotificationClientService notificationClientService) {
        this.userRepository = userRepository;
        this.notificationClientService = notificationClientService;
    }

    public void initiateRegistration(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();

        // Check if user is already saved in PostgreSQL
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalStateException("Email is already registered");
        }

        // Remove any older unverified OTP entry for this email
        for (int i = 0; i < pendingUsers.size(); i++) {
            if (pendingUsers.get(i).getEmail().equals(normalizedEmail)) {
                pendingUsers.remove(i);
                break;
            }
        }

        // Generate 6-digit OTP and store temporarily for 5 minutes
        String otp = String.format("%06d", random.nextInt(1_000_000));
        PendingUser pending = new PendingUser();
        pending.setName(request.name());
        pending.setEmail(normalizedEmail);
        pending.setPassword(request.password());
        pending.setOtp(otp);
        pending.setExpiresAt(Instant.now().plusSeconds(300));
        pendingUsers.add(pending);

        // Asynchronously trigger notification-service to send Gmail OTP
        notificationClientService.sendOtpAsync(normalizedEmail, otp);
    }

    public boolean verifyOtp(String email, String otp) {
        String normalizedEmail = email.trim().toLowerCase();

        for (int i = 0; i < pendingUsers.size(); i++) {
            PendingUser pending = pendingUsers.get(i);

            if (pending.getEmail().equals(normalizedEmail)) {
                // Check expiration
                if (Instant.now().isAfter(pending.getExpiresAt())) {
                    pendingUsers.remove(i);
                    return false;
                }

                // Check OTP match, save to PostgreSQL, and send Welcome Email asynchronously
                if (pending.getOtp().equals(otp)) {
                    User verifiedUser = new User();
                    verifiedUser.setName(pending.getName());
                    verifiedUser.setEmail(pending.getEmail());
                    verifiedUser.setPassword(pending.getPassword());
                    userRepository.save(verifiedUser);
                    pendingUsers.remove(i);

                    notificationClientService.sendWelcomeAsync(verifiedUser.getEmail(), verifiedUser.getName());
                    return true;
                }

                return false;
            }
        }

        return false;
    }

    public int triggerBulkGreeting(String subject, String messageBody) {
        List<User> allRegisteredUsers = userRepository.findAll();
        notificationClientService.sendBulkGreetingsAsync(allRegisteredUsers, subject, messageBody);
        return allRegisteredUsers.size();
    }
}