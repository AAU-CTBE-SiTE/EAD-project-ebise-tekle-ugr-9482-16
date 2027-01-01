package com.slotwise.appointment_service.service;

import com.slotwise.appointment_service.dto.*;
import com.slotwise.appointment_service.entity.BusinessWorkingHours;
import com.slotwise.appointment_service.entity.StaffWorkingHours;
import com.slotwise.appointment_service.repository.BusinessWorkingHoursRepository;
import com.slotwise.appointment_service.repository.StaffWorkingHoursRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List; import java.util.UUID;

@Service
public class WorkingHoursService {
    private final BusinessWorkingHoursRepository businessHoursRepository;
    private final StaffWorkingHoursRepository staffHoursRepository;
    private final BusinessAuthorizationService authorizationService;
    public WorkingHoursService(BusinessWorkingHoursRepository businessHoursRepository,
                               StaffWorkingHoursRepository staffHoursRepository,
                               BusinessAuthorizationService authorizationService) {
        this.businessHoursRepository = businessHoursRepository; this.staffHoursRepository = staffHoursRepository;
        this.authorizationService = authorizationService;
    }
    @Transactional(readOnly = true)
    public List<WorkingHoursResponse> getBusinessHours(UUID businessId, String email, String token) {
        authorizationService.requireMember(businessId, email, token);
        return businessHoursRepository.findAllByBusinessIdOrderByDayOfWeek(businessId).stream()
                .map(h -> new WorkingHoursResponse(h.getId(), h.getBusinessId(), h.getDayOfWeek(), h.isClosed(), h.getOpensAt(), h.getClosesAt())).toList();
    }
    @Transactional
    public WorkingHoursResponse saveBusinessHours(UUID businessId, WorkingHoursRequest request, String email, String token) {
        authorizationService.requireRole(businessId, email, token, "OWNER", "MANAGER");
        validateTimes(request.closed(), request.opensAt(), request.closesAt(), "Business opening and closing times");
        BusinessWorkingHours entity = businessHoursRepository.findByBusinessIdAndDayOfWeek(businessId, request.dayOfWeek())
                .orElseGet(() -> new BusinessWorkingHours(businessId, request.dayOfWeek(), request.closed(), request.opensAt(), request.closesAt()));
        entity.update(request.closed(), request.opensAt(), request.closesAt());
        BusinessWorkingHours saved = businessHoursRepository.save(entity);
        return new WorkingHoursResponse(saved.getId(), saved.getBusinessId(), saved.getDayOfWeek(), saved.isClosed(), saved.getOpensAt(), saved.getClosesAt());
    }
    @Transactional(readOnly = true)
    public List<StaffWorkingHoursResponse> getStaffHours(UUID businessId, UUID staffUserId, String email, String token) {
        AuthBusinessMemberResponse actor = authorizationService.requireMember(businessId, email, token);
        if (!actor.userId().equals(staffUserId) && !List.of("OWNER", "MANAGER").contains(actor.role()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only view your own schedule unless you are an owner or manager");
        return staffHoursRepository.findAllByBusinessIdAndStaffUserIdOrderByDayOfWeek(businessId, staffUserId).stream()
                .map(h -> new StaffWorkingHoursResponse(h.getId(), h.getBusinessId(), h.getStaffUserId(), h.getDayOfWeek(), h.isDayOff(), h.getStartsAt(), h.getEndsAt())).toList();
    }
    @Transactional
    public StaffWorkingHoursResponse saveStaffHours(UUID businessId, UUID staffUserId, StaffWorkingHoursRequest request, String email, String token) {
        AuthBusinessMemberResponse actor = authorizationService.requireMember(businessId, email, token);
        if (!actor.userId().equals(staffUserId) && !List.of("OWNER", "MANAGER").contains(actor.role()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only update your own schedule unless you are an owner or manager");
        AuthBusinessMemberResponse target = authorizationService.getMembersForAssignment(businessId, token).stream()
                .filter(m -> m.userId().equals(staffUserId)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Staff member not found"));
        if (!List.of("STAFF", "MANAGER", "OWNER").contains(target.role()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Target is not a business staff member");
        validateTimes(request.dayOff(), request.startsAt(), request.endsAt(), "Staff working hours");
        StaffWorkingHours entity = staffHoursRepository.findByBusinessIdAndStaffUserIdAndDayOfWeek(businessId, staffUserId, request.dayOfWeek())
                .orElseGet(() -> new StaffWorkingHours(businessId, staffUserId, request.dayOfWeek(), request.dayOff(), request.startsAt(), request.endsAt()));
        entity.update(request.dayOff(), request.startsAt(), request.endsAt());
        StaffWorkingHours saved = staffHoursRepository.save(entity);
        return new StaffWorkingHoursResponse(saved.getId(), saved.getBusinessId(), saved.getStaffUserId(), saved.getDayOfWeek(), saved.isDayOff(), saved.getStartsAt(), saved.getEndsAt());
    }
    private void validateTimes(boolean closed, java.time.LocalTime start, java.time.LocalTime end, String label) {
        if (closed) { if (start != null || end != null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + " must be empty on a closed day"); return; }
        if (start == null || end == null || !start.isBefore(end))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + " require a start time earlier than the end time");
    }
}
