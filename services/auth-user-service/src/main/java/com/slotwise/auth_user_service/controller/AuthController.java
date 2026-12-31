package com.slotwise.auth_user_service.controller;

import com.slotwise.auth_user_service.dto.RegisterRequest;
import com.slotwise.auth_user_service.dto.RegisterResponse;
import com.slotwise.auth_user_service.dto.LoginRequest;
import com.slotwise.auth_user_service.dto.LoginResponse;
import com.slotwise.auth_user_service.service.AuthService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(
            @Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public Map<String, String> getCurrentUser(
            Authentication authentication) {
        return Map.of("email", authentication.getName());
    }
}
