package com.slotwise.auth_user_service.dto;

import com.slotwise.auth_user_service.entity.BusinessRole;
import jakarta.validation.constraints.NotNull;

public record UpdateMembershipRoleRequest(
        @NotNull BusinessRole role
) {}
