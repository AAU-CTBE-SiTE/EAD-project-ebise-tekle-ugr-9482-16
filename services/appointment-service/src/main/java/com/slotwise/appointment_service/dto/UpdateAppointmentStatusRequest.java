package com.slotwise.appointment_service.dto;
import com.slotwise.appointment_service.entity.AppointmentStatus;
import jakarta.validation.constraints.NotNull;
public record UpdateAppointmentStatusRequest(@NotNull AppointmentStatus status) {}
