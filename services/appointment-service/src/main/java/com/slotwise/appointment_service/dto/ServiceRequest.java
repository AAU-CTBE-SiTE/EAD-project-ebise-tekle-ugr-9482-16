package com.slotwise.appointment_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ServiceRequest(
        @NotBlank @Size(max = 120) String name,
        @Size(max = 1000) String description,
        @Min(5) @NotNull Integer durationMinutes,
        @DecimalMin("0.00") @NotNull BigDecimal price,
        @Min(0) Integer bufferBeforeMinutes,
        @Min(0) Integer bufferAfterMinutes) { }
