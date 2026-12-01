package com.demo.registration_service.controller;

import com.demo.registration_service.dto.BulkGreetingTriggerRequest;
import com.demo.registration_service.dto.RegisterRequest;
import com.demo.registration_service.dto.VerifyOtpRequest;
import com.demo.registration_service.service.RegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
        registrationService.initiateRegistration(request);
        return ResponseEntity.ok("OTP sent to " + request.email());
    }

    @PostMapping("/bulk-greeting")
    public ResponseEntity<String> sendBulkGreeting(@RequestBody BulkGreetingTriggerRequest request) {
        int count = registrationService.triggerBulkGreeting(request.subject(), request.messageBody());
        return ResponseEntity.accepted()
                .body("Greeting emails queued asynchronously for " + count + " registered users.");
    }

    @PostMapping(value = "/verify-otp", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> verifyOtp(@RequestBody VerifyOtpRequest request) {
        boolean isValid = registrationService.verifyOtp(request.email(), request.otp());
        if (isValid) {
            return ResponseEntity.ok("Registration Successful");
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }
}