package com.slotwise.appointment_service.dto;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
public record RescheduleRequest(@NotNull @FutureOrPresent LocalDate date,
        @NotNull LocalTime startsAt, UUID staffUserId) {}
