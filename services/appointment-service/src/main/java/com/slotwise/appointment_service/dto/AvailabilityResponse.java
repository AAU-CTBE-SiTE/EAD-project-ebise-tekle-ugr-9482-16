package com.slotwise.appointment_service.dto;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
public record AvailabilityResponse(UUID businessId, UUID serviceId, LocalDate date,
        UUID staffUserId, LocalTime startsAt, LocalTime endsAt) {}
