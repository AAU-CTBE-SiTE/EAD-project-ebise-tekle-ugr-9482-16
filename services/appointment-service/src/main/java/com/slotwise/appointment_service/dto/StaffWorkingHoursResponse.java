package com.slotwise.appointment_service.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

public record StaffWorkingHoursResponse(UUID id, UUID businessId, UUID staffUserId,
                                        DayOfWeek dayOfWeek, boolean dayOff,
                                        LocalTime startsAt, LocalTime endsAt) { }
