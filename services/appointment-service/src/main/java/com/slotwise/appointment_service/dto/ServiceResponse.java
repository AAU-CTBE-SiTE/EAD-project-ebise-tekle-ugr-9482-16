package com.slotwise.appointment_service.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ServiceResponse(UUID serviceId, UUID businessId, String name, String description,
                              Integer durationMinutes, BigDecimal price,
                              Integer bufferBeforeMinutes, Integer bufferAfterMinutes,
                              boolean active, Instant createdAt, Instant updatedAt) { }
