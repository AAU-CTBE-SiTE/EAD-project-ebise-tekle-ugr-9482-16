package com.slotwise.auth_user_service.dto;

import com.slotwise.auth_user_service.entity.BusinessRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateInvitationRequest(

        @NotBlank
        @Email
        String email,

        @NotNull
        BusinessRole role

) {}
