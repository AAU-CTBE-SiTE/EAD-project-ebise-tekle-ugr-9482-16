package com.slotwise.appointment_service.service;

import com.slotwise.appointment_service.dto.*;
import com.slotwise.appointment_service.entity.*;
import com.slotwise.appointment_service.repository.AppointmentRepository;
import com.slotwise.appointment_service.repository.ServiceOfferingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;
import java.util.List;
import java.util.UUID;

@Service
public class AppointmentBookingService {
    private final AppointmentRepository appointmentRepository;
    private final ServiceOfferingRepository serviceRepository;
    private final AvailabilityService availabilityService;
    private final BusinessAuthorizationService authorizationService;

    public AppointmentBookingService(AppointmentRepository appointmentRepository,
            ServiceOfferingRepository serviceRepository, AvailabilityService availabilityService,
            BusinessAuthorizationService authorizationService) {
        this.appointmentRepository = appointmentRepository;
        this.serviceRepository = serviceRepository;
        this.availabilityService = availabilityService;
        this.authorizationService = authorizationService;
    }

    @Transactional
    public AppointmentResponse book(UUID businessId, BookingRequest request, String customerEmail, String token) {
        authorizationService.requireActiveAccount(customerEmail, token);
        if (request.date().isBefore(LocalDate.now())
                || (request.date().equals(LocalDate.now()) && !request.startsAt().isAfter(LocalTime.now()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Appointment date and time must be in the future");
        }
        ServiceOffering offering = getActiveService(businessId, request.serviceId());
        UUID staffId = availabilityService.reserveStaffForSlot(businessId, offering,
                request.date(), request.startsAt(), request.staffUserId(), null);
        Appointment appointment = createAppointment(businessId, offering, customerEmail,
                staffId, request.date(), request.startsAt());
        return toResponse(appointmentRepository.save(appointment));
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> myAppointments(UUID businessId, String email, String token) {
        authorizationService.requireActiveAccount(email, token);
        return appointmentRepository
                .findAllByBusinessIdAndCustomerEmailOrderByAppointmentDateDescStartsAtDesc(businessId, email)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> businessAppointments(UUID businessId, String email, String token) {
        AuthBusinessMemberResponse member = authorizationService.requireMember(businessId, email, token);
        if ("STAFF".equals(member.role())) {
            return appointmentRepository.findAllByBusinessIdAndStaffUserIdOrderByAppointmentDateAscStartsAtAsc(
                    businessId, member.userId()).stream().map(this::toResponse).toList();
        }
        if (!List.of("OWNER", "MANAGER").contains(member.role())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot view business appointments");
        }
        return appointmentRepository.findAllByBusinessIdOrderByAppointmentDateAscStartsAtAsc(businessId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public AppointmentResponse cancel(UUID businessId, UUID appointmentId, String email, String token) {
        Appointment appointment = findAppointmentForUpdate(businessId, appointmentId);
        authorizeCustomerOrManager(appointment, businessId, email, token);
        if (appointment.getStatus() != AppointmentStatus.PENDING
                && appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only pending or confirmed appointments can be cancelled");
        }
        appointment.changeStatus(AppointmentStatus.CANCELLED);
        return toResponse(appointmentRepository.save(appointment));
    }

    @Transactional
    public AppointmentResponse reschedule(UUID businessId, UUID appointmentId, RescheduleRequest request,
            String email, String token) {
        Appointment appointment = findAppointmentForUpdate(businessId, appointmentId);
        authorizeCustomerOrManager(appointment, businessId, email, token);
        if (appointment.getStatus() != AppointmentStatus.PENDING
                && appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only pending or confirmed appointments can be rescheduled");
        }
        if (request.date().isBefore(LocalDate.now())
                || (request.date().equals(LocalDate.now()) && !request.startsAt().isAfter(LocalTime.now()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Appointment date and time must be in the future");
        }
        ServiceOffering offering = getActiveService(businessId, appointment.getServiceId());
        UUID desiredStaff = request.staffUserId() == null ? appointment.getStaffUserId() : request.staffUserId();
        UUID selectedStaff = availabilityService.reserveStaffForSlot(businessId, offering,
                request.date(), request.startsAt(), desiredStaff, appointment.getId());
        LocalTime end = request.startsAt().plusMinutes(offering.getDurationMinutes());
        LocalDateTime blockedStart = LocalDateTime.of(request.date(),
                request.startsAt().minusMinutes(offering.getBufferBeforeMinutes()));
        LocalDateTime blockedEnd = LocalDateTime.of(request.date(),
                end.plusMinutes(offering.getBufferAfterMinutes()));
        appointment.reschedule(selectedStaff, request.date(), request.startsAt(), end, blockedStart, blockedEnd);
        return toResponse(appointmentRepository.save(appointment));
    }

    @Transactional
    public AppointmentResponse updateStatus(UUID businessId, UUID appointmentId,
            AppointmentStatus requestedStatus, String email, String token) {
        AuthBusinessMemberResponse actor = authorizationService.requireMember(businessId, email, token);
        Appointment appointment = findAppointmentForUpdate(businessId, appointmentId);
        boolean permittedManager = List.of("OWNER", "MANAGER").contains(actor.role());
        boolean permittedAssignedStaff = "STAFF".equals(actor.role())
                && actor.userId().equals(appointment.getStaffUserId());
        if (!permittedManager && !permittedAssignedStaff) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the owner, manager, or assigned staff member can update appointment status");
        }
        boolean allowed =
                (appointment.getStatus() == AppointmentStatus.PENDING && requestedStatus == AppointmentStatus.CONFIRMED)
                || (appointment.getStatus() == AppointmentStatus.CONFIRMED
                    && (requestedStatus == AppointmentStatus.COMPLETED || requestedStatus == AppointmentStatus.NO_SHOW));
        if (!allowed) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Invalid appointment status transition");
        }
        appointment.changeStatus(requestedStatus);
        return toResponse(appointmentRepository.save(appointment));
    }

    private void authorizeCustomerOrManager(Appointment appointment, UUID businessId,
            String email, String token) {
        authorizationService.requireActiveAccount(email, token);
        if (appointment.getCustomerEmail().equalsIgnoreCase(email)) return;
        authorizationService.requireRole(businessId, email, token, "OWNER", "MANAGER");
    }

    private Appointment findAppointment(UUID businessId, UUID appointmentId) {
        return appointmentRepository.findByIdAndBusinessId(appointmentId, businessId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
    }

    private Appointment findAppointmentForUpdate(UUID businessId, UUID appointmentId) {
        return appointmentRepository.findForUpdate(appointmentId, businessId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
    }

    private ServiceOffering getActiveService(UUID businessId, UUID serviceId) {
        return serviceRepository.findByIdAndBusinessId(serviceId, businessId)
                .filter(ServiceOffering::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Active service not found"));
    }

    private Appointment createAppointment(UUID businessId, ServiceOffering offering, String customerEmail,
            UUID staffId, LocalDate date, LocalTime start) {
        LocalTime end = start.plusMinutes(offering.getDurationMinutes());
        LocalDateTime blockedStart = LocalDateTime.of(date, start.minusMinutes(offering.getBufferBeforeMinutes()));
        LocalDateTime blockedEnd = LocalDateTime.of(date, end.plusMinutes(offering.getBufferAfterMinutes()));
        return new Appointment(businessId, offering.getId(), offering.getName(), customerEmail, staffId,
                date, start, end, blockedStart, blockedEnd, offering.getDurationMinutes(),
                offering.getBufferBeforeMinutes(), offering.getBufferAfterMinutes(), offering.getPrice());
    }

    private AppointmentResponse toResponse(Appointment a) {
        return new AppointmentResponse(a.getId(), a.getBusinessId(), a.getServiceId(), a.getServiceName(),
                a.getCustomerEmail(), a.getStaffUserId(), a.getAppointmentDate(), a.getStartsAt(),
                a.getEndsAt(), a.getDurationMinutes(), a.getPriceSnapshot(), a.getStatus(),
                a.getCreatedAt(), a.getUpdatedAt());
    }
}
