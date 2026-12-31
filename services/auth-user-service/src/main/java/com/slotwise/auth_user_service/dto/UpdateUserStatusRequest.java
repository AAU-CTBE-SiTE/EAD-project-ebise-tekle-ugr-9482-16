package com.slotwise.auth_user_service.dto;

import com.slotwise.auth_user_service.entity.User.UserStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(
        @NotNull UserStatus status
) {}
