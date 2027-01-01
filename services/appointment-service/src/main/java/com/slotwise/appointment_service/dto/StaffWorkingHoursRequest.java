package com.slotwise.appointment_service.dto;

import jakarta.validation.constraints.NotNull;
import java.time.DayOfWeek;
import java.time.LocalTime;

public record StaffWorkingHoursRequest(@NotNull DayOfWeek dayOfWeek,
                                       @NotNull Boolean dayOff,
                                       LocalTime startsAt,
                                       LocalTime endsAt) { }
