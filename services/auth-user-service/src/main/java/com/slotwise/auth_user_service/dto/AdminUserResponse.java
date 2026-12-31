package com.slotwise.auth_user_service.dto;

import java.time.Instant;
import java.util.UUID;

public record AdminUserResponse(
        UUID userId,
        String fullName,
        String email,
        String platformRole,
        String status,
        Instant createdAt
) {}
