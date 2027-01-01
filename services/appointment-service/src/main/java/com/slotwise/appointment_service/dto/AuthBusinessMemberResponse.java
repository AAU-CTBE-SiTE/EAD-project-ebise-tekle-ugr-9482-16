package com.slotwise.appointment_service.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record AuthBusinessMemberResponse(
        UUID userId,
        String fullName,
        String email,
        String role,
        String status,
        LocalDateTime joinedAt
) {}