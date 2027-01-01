package com.slotwise.appointment_service.service;

import com.slotwise.appointment_service.dto.*;
import com.slotwise.appointment_service.entity.ServiceOffering;
import com.slotwise.appointment_service.entity.ServiceStaffAssignment;
import com.slotwise.appointment_service.repository.ServiceOfferingRepository;
import com.slotwise.appointment_service.repository.ServiceStaffAssignmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List; import java.util.UUID;

@Service
public class ServiceCatalogueService {
    private final ServiceOfferingRepository serviceRepository;
    private final ServiceStaffAssignmentRepository assignmentRepository;
    private final BusinessAuthorizationService authorizationService;
    public ServiceCatalogueService(ServiceOfferingRepository serviceRepository,
                                   ServiceStaffAssignmentRepository assignmentRepository,
                                   BusinessAuthorizationService authorizationService) {
        this.serviceRepository = serviceRepository; this.assignmentRepository = assignmentRepository;
        this.authorizationService = authorizationService;
    }

    @Transactional(readOnly = true)
    public List<ServiceResponse> list(UUID businessId, String email, String token) {
        authorizationService.requireActiveAccount(email, token);
        // Service catalogue is visible to any authenticated customer; management remains role-protected.
        return serviceRepository.findAllByBusinessIdAndActiveTrueOrderByNameAsc(businessId).stream().map(this::toResponse).toList();
    }
    @Transactional
    public ServiceResponse create(UUID businessId, ServiceRequest request, String email, String token) {
        authorizationService.requireRole(businessId, email, token, "OWNER", "MANAGER");
        if (serviceRepository.existsByBusinessIdAndNameIgnoreCase(businessId, request.name().trim()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A service with this name already exists");
        ServiceOffering entity = new ServiceOffering(businessId, request.name().trim(), request.description(),
                request.durationMinutes(), request.price(), request.bufferBeforeMinutes(), request.bufferAfterMinutes());
        return toResponse(serviceRepository.save(entity));
    }
    @Transactional
    public ServiceResponse update(UUID businessId, UUID serviceId, ServiceRequest request, String email, String token) {
        authorizationService.requireRole(businessId, email, token, "OWNER", "MANAGER");
        ServiceOffering entity = findService(businessId, serviceId);
        entity.update(request.name().trim(), request.description(), request.durationMinutes(), request.price(),
                request.bufferBeforeMinutes(), request.bufferAfterMinutes());
        return toResponse(serviceRepository.save(entity));
    }
    @Transactional
    public void deactivate(UUID businessId, UUID serviceId, String email, String token) {
        authorizationService.requireRole(businessId, email, token, "OWNER", "MANAGER");
        findService(businessId, serviceId).deactivate();
    }
    @Transactional
    public StaffAssignmentResponse assignStaff(UUID businessId, UUID serviceId, UUID staffUserId, String email, String token) {
        authorizationService.requireRole(businessId, email, token, "OWNER", "MANAGER");
        findService(businessId, serviceId);
        List<AuthBusinessMemberResponse> members = membershipList(businessId, token);
        AuthBusinessMemberResponse staff = members.stream().filter(m -> m.userId().equals(staffUserId)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Staff member not found in this business"));
        if (!List.of("STAFF", "MANAGER", "OWNER").contains(staff.role()) || !"ACTIVE".equals(staff.status()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected user is not an active business member");
        if (assignmentRepository.findByBusinessIdAndServiceIdAndStaffUserId(businessId, serviceId, staffUserId).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Staff member is already assigned to this service");
        ServiceStaffAssignment saved = assignmentRepository.save(new ServiceStaffAssignment(businessId, serviceId, staffUserId));
        return new StaffAssignmentResponse(saved.getId(), businessId, serviceId, staffUserId);
    }
    @Transactional(readOnly = true)
    public List<StaffAssignmentResponse> listAssignments(UUID businessId, UUID serviceId, String email, String token) {
        authorizationService.requireMember(businessId, email, token); findService(businessId, serviceId);
        return assignmentRepository.findAllByBusinessIdAndServiceId(businessId, serviceId).stream()
                .map(a -> new StaffAssignmentResponse(a.getId(), a.getBusinessId(), a.getServiceId(), a.getStaffUserId())).toList();
    }
    @Transactional
    public void removeAssignment(UUID businessId, UUID serviceId, UUID staffUserId, String email, String token) {
        authorizationService.requireRole(businessId, email, token, "OWNER", "MANAGER");
        ServiceStaffAssignment a = assignmentRepository.findByBusinessIdAndServiceIdAndStaffUserId(businessId, serviceId, staffUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Staff assignment not found"));
        assignmentRepository.delete(a);
    }
    private List<AuthBusinessMemberResponse> membershipList(UUID businessId, String token) {
        // Reuse Auth Service's authenticated member listing to verify the target staff UUID.
        return authClientMembers(businessId, token);
    }
    private List<AuthBusinessMemberResponse> authClientMembers(UUID businessId, String token) {
        return authorizationServiceMembers(businessId, token);
    }
    private List<AuthBusinessMemberResponse> authorizationServiceMembers(UUID businessId, String token) {
        // The target's membership is verified by the shared authorization service.
        return authorizationService.getMembersForAssignment(businessId, token);
    }
    private ServiceOffering findService(UUID businessId, UUID serviceId) {
        return serviceRepository.findByIdAndBusinessId(serviceId, businessId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found for this business"));
    }
    private ServiceResponse toResponse(ServiceOffering s) {
        return new ServiceResponse(s.getId(), s.getBusinessId(), s.getName(), s.getDescription(), s.getDurationMinutes(),
                s.getPrice(), s.getBufferBeforeMinutes(), s.getBufferAfterMinutes(), s.isActive(), s.getCreatedAt(), s.getUpdatedAt());
    }
}
