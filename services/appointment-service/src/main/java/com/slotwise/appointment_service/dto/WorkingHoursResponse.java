package com.slotwise.appointment_service.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

public record WorkingHoursResponse(UUID id, UUID businessId, DayOfWeek dayOfWeek,
                                   boolean closed, LocalTime opensAt, LocalTime closesAt) { }
