package com.slotwise.auth_user_service.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record InvitationResponse(
        UUID invitationId,
        UUID businessId,
        String businessName,
        String email,
        String role,
        String status,
        LocalDateTime expiresAt
) {}
