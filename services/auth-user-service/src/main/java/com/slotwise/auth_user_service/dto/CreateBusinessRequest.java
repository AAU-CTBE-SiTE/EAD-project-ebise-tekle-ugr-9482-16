package com.slotwise.auth_user_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateBusinessRequest(

        @NotBlank(message = "Business name is required")
        @Size(max = 150)
        String name,

        @NotBlank(message = "Business category is required")
        @Size(max = 100)
        String category,

        @Size(max = 1000)
        String description
) {}
