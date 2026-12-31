package com.slotwise.auth_user_service.dto;

import java.util.UUID;

public record BusinessResponse(
        UUID businessId,
        String name,
        String category,
        String description,
        String status,
        String role
) {}
