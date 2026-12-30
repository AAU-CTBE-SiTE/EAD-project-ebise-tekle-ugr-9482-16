package com.slotwise.auth_user_service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/api/auth/health")
    public String health() {
        return "Auth User Service is running!";
    }
}
