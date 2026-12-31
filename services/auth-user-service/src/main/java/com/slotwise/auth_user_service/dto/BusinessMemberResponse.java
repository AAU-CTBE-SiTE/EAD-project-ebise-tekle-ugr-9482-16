package com.slotwise.auth_user_service.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record BusinessMemberResponse(
        UUID userId,
        String fullName,
        String email,
        String role,
        String status,
        LocalDateTime joinedAt
) {}
