package com.slotwise.appointment_service.dto;

import jakarta.validation.constraints.NotNull;
import java.time.DayOfWeek;
import java.time.LocalTime;

public record WorkingHoursRequest(@NotNull DayOfWeek dayOfWeek,
                                  @NotNull Boolean closed,
                                  LocalTime opensAt,
                                  LocalTime closesAt) { }
