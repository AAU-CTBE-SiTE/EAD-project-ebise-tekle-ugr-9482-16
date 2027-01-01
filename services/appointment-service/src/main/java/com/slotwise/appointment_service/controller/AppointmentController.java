package com.slotwise.appointment_service.controller;

import com.slotwise.appointment_service.dto.*;
import com.slotwise.appointment_service.service.AppointmentBookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/appointment/businesses/{businessId}/appointments")
public class AppointmentController {
    private final AppointmentBookingService bookingService;

    public AppointmentController(AppointmentBookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse book(@PathVariable UUID businessId,
            @Valid @RequestBody BookingRequest request, Authentication authentication,
            @RequestHeader("Authorization") String token) {
        return bookingService.book(businessId, request, authentication.getName(), token);
    }

    @GetMapping("/my")
    public List<AppointmentResponse> myAppointments(@PathVariable UUID businessId,
            Authentication authentication, @RequestHeader("Authorization") String token) {
        return bookingService.myAppointments(businessId, authentication.getName(), token);
    }

    @GetMapping
    public List<AppointmentResponse> businessAppointments(@PathVariable UUID businessId,
            Authentication authentication, @RequestHeader("Authorization") String token) {
        return bookingService.businessAppointments(businessId, authentication.getName(), token);
    }

    @PatchMapping("/{appointmentId}/cancel")
    public AppointmentResponse cancel(@PathVariable UUID businessId, @PathVariable UUID appointmentId,
            Authentication authentication, @RequestHeader("Authorization") String token) {
        return bookingService.cancel(businessId, appointmentId, authentication.getName(), token);
    }

    @PatchMapping("/{appointmentId}/reschedule")
    public AppointmentResponse reschedule(@PathVariable UUID businessId, @PathVariable UUID appointmentId,
            @Valid @RequestBody RescheduleRequest request, Authentication authentication,
            @RequestHeader("Authorization") String token) {
        return bookingService.reschedule(businessId, appointmentId, request,
                authentication.getName(), token);
    }

    @PatchMapping("/{appointmentId}/status")
    public AppointmentResponse updateStatus(@PathVariable UUID businessId, @PathVariable UUID appointmentId,
            @Valid @RequestBody UpdateAppointmentStatusRequest request, Authentication authentication,
            @RequestHeader("Authorization") String token) {
        return bookingService.updateStatus(businessId, appointmentId, request.status(),
                authentication.getName(), token);
    }
}
