# EAD-project-ebise-tekle-ugr-9482-16

SLOTWISE

Microservices-Based Appointment Management Platform

Overview

SLOTWISE is a microservices-based platform that helps businesses manage appointments and lets customers easily book available or cancelled slots.

Problem Statement

Appointment-based businesses often experience unused appointment slots due to cancellations, while other customers wait for availability. SLOTWISE aims to reduce unused slots by connecting cancelled appointments with waiting customers.

Main Users

- Admin: Manages platform users and registered businesses.
- Business: Manages services, staff, schedules and appointments.
- Customer: Books, cancels and reschedules appointments and joins waiting lists.

Core Functionalities

- User registration and authentication.
- Business and service management.
- Appointment scheduling and booking.
- Appointment cancellation and rescheduling.
- Waiting list management.
- Cancelled-slot offers and acceptance.
- Booking notifications.
- Appointment information assistant.

Microservices

- Auth & User Service
- Appointment Service
- Waiting List Service
- AI Service

Technology Stack

- Java and Spring Boot
- Spring Cloud
- Spring Data JPA and Hibernate
- MySQL
- Spring Security and JWT
- React, TypeScript and Vite
- Docker and Docker Compose
- Eureka Server
- Spring Cloud Gateway
- Spring Cloud Config Server
- Spring AI and Ollama
- OpenTelemetry and Jaeger
- GitHub Actions

Project Architecture

The platform follows a microservices architecture in which independently running services communicate through REST APIs and are accessed through a centralized API Gateway.

Project Status

Under development.