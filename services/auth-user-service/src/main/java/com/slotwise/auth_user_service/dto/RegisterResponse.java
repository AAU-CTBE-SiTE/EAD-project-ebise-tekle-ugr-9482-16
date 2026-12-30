package com.slotwise.auth_user_service.dto;

import java.util.UUID;

public record RegisterResponse(
        UUID id,
        String fullName,
        String email,
        String message
) {
}
