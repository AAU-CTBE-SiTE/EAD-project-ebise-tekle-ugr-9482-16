package com.slotwise.appointment_service.controller;

import com.slotwise.appointment_service.dto.ServiceRequest;
import com.slotwise.appointment_service.dto.ServiceResponse;
import com.slotwise.appointment_service.dto.StaffAssignmentResponse;
import com.slotwise.appointment_service.service.ServiceCatalogueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List; import java.util.UUID;

@RestController
@RequestMapping("/api/appointment/businesses/{businessId}/services")
public class ServiceCatalogueController {
    private final ServiceCatalogueService service;
    public ServiceCatalogueController(ServiceCatalogueService service) { this.service = service; }
    @GetMapping public List<ServiceResponse> list(@PathVariable UUID businessId, Authentication auth, @RequestHeader("Authorization") String token) {
        return service.list(businessId, auth.getName(), token);
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ServiceResponse create(@PathVariable UUID businessId, @Valid @RequestBody ServiceRequest request, Authentication auth, @RequestHeader("Authorization") String token) {
        return service.create(businessId, request, auth.getName(), token);
    }
    @PutMapping("/{serviceId}")
    public ServiceResponse update(@PathVariable UUID businessId, @PathVariable UUID serviceId, @Valid @RequestBody ServiceRequest request, Authentication auth, @RequestHeader("Authorization") String token) {
        return service.update(businessId, serviceId, request, auth.getName(), token);
    }
    @DeleteMapping("/{serviceId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID businessId, @PathVariable UUID serviceId, Authentication auth, @RequestHeader("Authorization") String token) {
        service.deactivate(businessId, serviceId, auth.getName(), token);
    }
    @GetMapping("/{serviceId}/staff")
    public List<StaffAssignmentResponse> listStaff(@PathVariable UUID businessId, @PathVariable UUID serviceId, Authentication auth, @RequestHeader("Authorization") String token) {
        return service.listAssignments(businessId, serviceId, auth.getName(), token);
    }
    @PutMapping("/{serviceId}/staff/{staffUserId}") @ResponseStatus(HttpStatus.CREATED)
    public StaffAssignmentResponse assign(@PathVariable UUID businessId, @PathVariable UUID serviceId, @PathVariable UUID staffUserId, Authentication auth, @RequestHeader("Authorization") String token) {
        return service.assignStaff(businessId, serviceId, staffUserId, auth.getName(), token);
    }
    @DeleteMapping("/{serviceId}/staff/{staffUserId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unassign(@PathVariable UUID businessId, @PathVariable UUID serviceId, @PathVariable UUID staffUserId, Authentication auth, @RequestHeader("Authorization") String token) {
        service.removeAssignment(businessId, serviceId, staffUserId, auth.getName(), token);
    }
}
