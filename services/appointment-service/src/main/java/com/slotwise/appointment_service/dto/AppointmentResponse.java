package com.slotwise.appointment_service.dto;
import com.slotwise.appointment_service.entity.AppointmentStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
public record AppointmentResponse(UUID appointmentId, UUID businessId, UUID serviceId,
        String serviceName, String customerEmail, UUID staffUserId, LocalDate date,
        LocalTime startsAt, LocalTime endsAt, Integer durationMinutes, BigDecimal price,
        AppointmentStatus status, Instant createdAt, Instant updatedAt) {}
