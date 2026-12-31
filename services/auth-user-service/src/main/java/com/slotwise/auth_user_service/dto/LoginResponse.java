package com.slotwise.auth_user_service.dto;

import java.util.UUID;

public record LoginResponse(
        String token,
        String tokenType,
        UUID userId,
        String fullName,
        String email
) {}
