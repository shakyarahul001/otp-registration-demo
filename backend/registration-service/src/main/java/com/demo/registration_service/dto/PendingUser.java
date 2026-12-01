package com.demo.registration_service.dto;

import java.time.Instant;

public class PendingUser {

    private String name;
    private String email;
    private String password;
    private String otp;
    private Instant expiresAt;

    public PendingUser() {
    }

    public PendingUser(String name, String email, String password, String otp, Instant expiresAt) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.otp = otp;
        this.expiresAt = expiresAt;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }
}