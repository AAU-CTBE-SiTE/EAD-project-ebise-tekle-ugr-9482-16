package com.slotwise.appointment_service.controller;

import com.slotwise.appointment_service.dto.*;
import com.slotwise.appointment_service.service.WorkingHoursService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List; import java.util.UUID;

@RestController
@RequestMapping("/api/appointment/businesses/{businessId}")
public class WorkingHoursController {
    private final WorkingHoursService service;
    public WorkingHoursController(WorkingHoursService service) { this.service = service; }
    @GetMapping("/working-hours")
    public List<WorkingHoursResponse> getBusinessHours(@PathVariable UUID businessId, Authentication auth, @RequestHeader("Authorization") String token) {
        return service.getBusinessHours(businessId, auth.getName(), token);
    }
    @PutMapping("/working-hours")
    public WorkingHoursResponse saveBusinessHours(@PathVariable UUID businessId, @Valid @RequestBody WorkingHoursRequest request, Authentication auth, @RequestHeader("Authorization") String token) {
        return service.saveBusinessHours(businessId, request, auth.getName(), token);
    }
    @GetMapping("/staff/{staffUserId}/working-hours")
    public List<StaffWorkingHoursResponse> getStaffHours(@PathVariable UUID businessId, @PathVariable UUID staffUserId, Authentication auth, @RequestHeader("Authorization") String token) {
        return service.getStaffHours(businessId, staffUserId, auth.getName(), token);
    }
    @PutMapping("/staff/{staffUserId}/working-hours")
    public StaffWorkingHoursResponse saveStaffHours(@PathVariable UUID businessId, @PathVariable UUID staffUserId, @Valid @RequestBody StaffWorkingHoursRequest request, Authentication auth, @RequestHeader("Authorization") String token) {
        return service.saveStaffHours(businessId, staffUserId, request, auth.getName(), token);
    }
}
