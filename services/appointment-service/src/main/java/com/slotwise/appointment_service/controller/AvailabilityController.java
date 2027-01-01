package com.slotwise.appointment_service.controller;

import com.slotwise.appointment_service.dto.AvailabilityResponse;
import com.slotwise.appointment_service.service.AvailabilityService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/appointment/businesses/{businessId}/availability")
public class AvailabilityController {
    private final AvailabilityService availabilityService;

    public AvailabilityController(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @GetMapping
    public List<AvailabilityResponse> availableSlots(
            @PathVariable UUID businessId,
            @RequestParam UUID serviceId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) UUID staffUserId,
            Authentication authentication,
            @RequestHeader("Authorization") String token) {
        return availabilityService.findAvailableSlots(businessId, serviceId, date,
                staffUserId, authentication.getName(), token);
    }
}
