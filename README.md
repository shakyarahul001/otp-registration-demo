# OTP Registration & Asynchronous Notification Microservices

A full-stack user registration and email verification system built with a **Spring Boot microservices architecture**, **React (Vite)** frontend, **PostgreSQL**, and **Docker Compose**.

## Architecture Overview

- **`registration-service` (Port `8081`)**: Handles user registration requests, generates time-bound 6-digit OTPs (5-minute expiry), verifies OTP codes, persists verified users to PostgreSQL via Spring Data JPA, and triggers asynchronous bulk greeting campaigns.
- **`notification-service` (Port `8082`)**: Dedicated email delivery microservice powered by Spring Boot Mail (`JavaMailSender` + Gmail SMTP) and `@Async` background execution for non-blocking OTP, welcome, and bulk greeting emails.
- **`frontend` (Port `3000`)**: React SPA built with Vite and served via Nginx, guiding users through registration, 6-digit OTP verification, and account activation.
- **`postgres-db` (Port `5433` $\rightarrow$ `5432`)**: PostgreSQL 17 database storing verified user accounts.

## Tech Stack

- **Backend**: Java 25, Spring Boot 4.2, Gradle, Spring WebMVC, Spring Data JPA, Spring RestClient, Spring Mail (`@Async`)
- **Frontend**: React, Vite, Nginx
- **Database**: PostgreSQL 17
- **DevOps**: Docker, Multi-stage Dockerfiles, Docker Compose

## Quick Start

1. **Configure Environment Variables**:
   ```bash
   cp .env.example .env