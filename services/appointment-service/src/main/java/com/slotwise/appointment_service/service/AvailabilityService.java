package com.slotwise.appointment_service.service;

import com.slotwise.appointment_service.dto.AvailabilityResponse;
import com.slotwise.appointment_service.entity.*;
import com.slotwise.appointment_service.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;
import java.util.*;

@Service
public class AvailabilityService {
    private static final int SLOT_INTERVAL_MINUTES = 15;
    private static final List<AppointmentStatus> BLOCKING_STATUSES =
            List.of(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED);

    private final ServiceOfferingRepository serviceRepository;
    private final ServiceStaffAssignmentRepository assignmentRepository;
    private final BusinessWorkingHoursRepository businessHoursRepository;
    private final StaffWorkingHoursRepository staffHoursRepository;
    private final AppointmentRepository appointmentRepository;
    private final BusinessAuthorizationService authorizationService;

    public AvailabilityService(ServiceOfferingRepository serviceRepository,
            ServiceStaffAssignmentRepository assignmentRepository,
            BusinessWorkingHoursRepository businessHoursRepository,
            StaffWorkingHoursRepository staffHoursRepository,
            AppointmentRepository appointmentRepository,
            BusinessAuthorizationService authorizationService) {
        this.serviceRepository = serviceRepository;
        this.assignmentRepository = assignmentRepository;
        this.businessHoursRepository = businessHoursRepository;
        this.staffHoursRepository = staffHoursRepository;
        this.appointmentRepository = appointmentRepository;
        this.authorizationService = authorizationService;
    }

    @Transactional(readOnly = true)
    public List<AvailabilityResponse> findAvailableSlots(UUID businessId, UUID serviceId,
            LocalDate date, UUID requestedStaffId, String email, String token) {
        authorizationService.requireActiveAccount(email, token);
        if (date.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Availability date cannot be in the past");
        }

        ServiceOffering offering = serviceRepository.findByIdAndBusinessId(serviceId, businessId)
                .filter(ServiceOffering::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Active service not found"));

        BusinessWorkingHours businessHours = businessHoursRepository
                .findByBusinessIdAndDayOfWeek(businessId, date.getDayOfWeek()).orElse(null);
        if (businessHours == null || businessHours.isClosed()) return List.of();

        List<UUID> staffIds = eligibleStaffIds(businessId, serviceId, requestedStaffId);
        List<AvailabilityResponse> slots = new ArrayList<>();

        for (UUID staffId : staffIds) {
            StaffWorkingHours staffHours = staffHoursRepository
                    .findByBusinessIdAndStaffUserIdAndDayOfWeek(businessId, staffId, date.getDayOfWeek())
                    .orElse(null);
            if (!scheduleAllows(businessHours, staffHours, offering)) continue;

            LocalTime earliest = later(businessHours.getOpensAt(), staffHours.getStartsAt())
                    .plusMinutes(offering.getBufferBeforeMinutes());
            LocalTime latestServiceEnd = earlier(businessHours.getClosesAt(), staffHours.getEndsAt())
                    .minusMinutes(offering.getBufferAfterMinutes());

            for (LocalTime start = earliest;
                 !start.plusMinutes(offering.getDurationMinutes()).isAfter(latestServiceEnd);
                 start = start.plusMinutes(SLOT_INTERVAL_MINUTES)) {
                if (date.equals(LocalDate.now()) && !start.isAfter(LocalTime.now())) continue;
                LocalTime end = start.plusMinutes(offering.getDurationMinutes());
                LocalDateTime blockedStart = LocalDateTime.of(date, start.minusMinutes(offering.getBufferBeforeMinutes()));
                LocalDateTime blockedEnd = LocalDateTime.of(date, end.plusMinutes(offering.getBufferAfterMinutes()));
                if (!hasConflict(businessId, staffId, date, blockedStart, blockedEnd, null)) {
                    slots.add(new AvailabilityResponse(businessId, serviceId, date, staffId, start, end));
                }
            }
        }
        slots.sort(Comparator.comparing(AvailabilityResponse::startsAt)
                .thenComparing(s -> s.staffUserId().toString()));
        return slots;
    }

    @Transactional
    public UUID reserveStaffForSlot(UUID businessId, ServiceOffering offering, LocalDate date,
            LocalTime start, UUID requestedStaffId, UUID excludedAppointmentId) {
        BusinessWorkingHours businessHours = businessHoursRepository
                .findByBusinessIdAndDayOfWeek(businessId, date.getDayOfWeek()).orElse(null);
        if (businessHours == null || businessHours.isClosed()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Business is closed on the requested date");
        }

        List<UUID> staffIds = eligibleStaffIds(businessId, offering.getId(), requestedStaffId);
        for (UUID staffId : staffIds) {
            StaffWorkingHours staffHours = staffHoursRepository
                    .findForUpdate(businessId, staffId, date.getDayOfWeek()).orElse(null);
            if (!scheduleAllows(businessHours, staffHours, offering)) continue;

            LocalTime end = start.plusMinutes(offering.getDurationMinutes());
            LocalTime earliestServiceStart = later(businessHours.getOpensAt(), staffHours.getStartsAt())
                    .plusMinutes(offering.getBufferBeforeMinutes());
            LocalTime latestServiceEnd = earlier(businessHours.getClosesAt(), staffHours.getEndsAt())
                    .minusMinutes(offering.getBufferAfterMinutes());

            if (start.isBefore(earliestServiceStart) || end.isAfter(latestServiceEnd)) continue;
            long minutesFromFirstSlot = Duration.between(earliestServiceStart, start).toMinutes();
            if (start.getSecond() != 0 || start.getNano() != 0
                    || minutesFromFirstSlot < 0 || minutesFromFirstSlot % SLOT_INTERVAL_MINUTES != 0) {
                continue;
            }

            LocalDateTime blockedStart = LocalDateTime.of(date, start.minusMinutes(offering.getBufferBeforeMinutes()));
            LocalDateTime blockedEnd = LocalDateTime.of(date, end.plusMinutes(offering.getBufferAfterMinutes()));
            if (!hasConflict(businessId, staffId, date, blockedStart, blockedEnd, excludedAppointmentId)) {
                return staffId;
            }
        }
        throw new ResponseStatusException(HttpStatus.CONFLICT,
                "The requested time is no longer available. Please choose another slot.");
    }

    private List<UUID> eligibleStaffIds(UUID businessId, UUID serviceId, UUID requestedStaffId) {
        List<UUID> assigned = assignmentRepository.findAllByBusinessIdAndServiceId(businessId, serviceId)
                .stream().map(a -> a.getStaffUserId()).distinct()
                .sorted(Comparator.comparing(UUID::toString)).toList();
        if (requestedStaffId != null) {
            if (!assigned.contains(requestedStaffId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Selected staff member is not assigned to this service");
            }
            return List.of(requestedStaffId);
        }
        return assigned;
    }

    private boolean scheduleAllows(BusinessWorkingHours business, StaffWorkingHours staff,
                                   ServiceOffering offering) {
        if (business == null || business.isClosed() || staff == null || staff.isDayOff()) return false;
        if (business.getOpensAt() == null || business.getClosesAt() == null
                || staff.getStartsAt() == null || staff.getEndsAt() == null) return false;
        LocalTime earliest = later(business.getOpensAt(), staff.getStartsAt())
                .plusMinutes(offering.getBufferBeforeMinutes());
        LocalTime latest = earlier(business.getClosesAt(), staff.getEndsAt())
                .minusMinutes(offering.getBufferAfterMinutes());
        return !earliest.plusMinutes(offering.getDurationMinutes()).isAfter(latest);
    }

    private boolean hasConflict(UUID businessId, UUID staffId, LocalDate date,
            LocalDateTime blockedStart, LocalDateTime blockedEnd, UUID excludedAppointmentId) {
        if (excludedAppointmentId == null) {
            return appointmentRepository
                    .existsByBusinessIdAndStaffUserIdAndAppointmentDateAndStatusInAndBlockedStartAtLessThanAndBlockedEndAtGreaterThan(
                            businessId, staffId, date, BLOCKING_STATUSES, blockedEnd, blockedStart);
        }
        return appointmentRepository
                .existsByBusinessIdAndStaffUserIdAndAppointmentDateAndStatusInAndIdNotAndBlockedStartAtLessThanAndBlockedEndAtGreaterThan(
                        businessId, staffId, date, BLOCKING_STATUSES, excludedAppointmentId, blockedEnd, blockedStart);
    }

    private LocalTime later(LocalTime a, LocalTime b) { return a.isAfter(b) ? a : b; }
    private LocalTime earlier(LocalTime a, LocalTime b) { return a.isBefore(b) ? a : b; }
}
