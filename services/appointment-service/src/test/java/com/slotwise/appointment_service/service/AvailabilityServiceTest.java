package com.slotwise.appointment_service.service;

import com.slotwise.appointment_service.dto.AvailabilityResponse;
import com.slotwise.appointment_service.entity.*;
import com.slotwise.appointment_service.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AvailabilityServiceTest {
    private ServiceOfferingRepository serviceRepository;
    private ServiceStaffAssignmentRepository assignmentRepository;
    private BusinessWorkingHoursRepository businessHoursRepository;
    private StaffWorkingHoursRepository staffHoursRepository;
    private AppointmentRepository appointmentRepository;
    private BusinessAuthorizationService authorizationService;
    private AvailabilityService availabilityService;

    private final UUID businessId = UUID.randomUUID();
    private final UUID serviceId = UUID.randomUUID();
    private final UUID staffId = UUID.randomUUID();
    private final LocalDate date = LocalDate.now().plusDays(7);
    private ServiceOffering offering;

    @BeforeEach
    void setUp() {
        serviceRepository = mock(ServiceOfferingRepository.class);
        assignmentRepository = mock(ServiceStaffAssignmentRepository.class);
        businessHoursRepository = mock(BusinessWorkingHoursRepository.class);
        staffHoursRepository = mock(StaffWorkingHoursRepository.class);
        appointmentRepository = mock(AppointmentRepository.class);
        authorizationService = mock(BusinessAuthorizationService.class);

        availabilityService = new AvailabilityService(serviceRepository, assignmentRepository,
                businessHoursRepository, staffHoursRepository, appointmentRepository, authorizationService);

        offering = new ServiceOffering(businessId, "Haircut", "Test service", 30,
                new BigDecimal("500.00"), 0, 10);

        when(serviceRepository.findByIdAndBusinessId(serviceId, businessId)).thenReturn(java.util.Optional.of(offering));
        when(assignmentRepository.findAllByBusinessIdAndServiceId(businessId, serviceId))
                .thenReturn(List.of(new ServiceStaffAssignment(businessId, serviceId, staffId)));
        when(businessHoursRepository.findByBusinessIdAndDayOfWeek(businessId, date.getDayOfWeek()))
                .thenReturn(java.util.Optional.of(new BusinessWorkingHours(businessId, date.getDayOfWeek(),
                        false, LocalTime.of(9, 0), LocalTime.of(17, 0))));
        when(staffHoursRepository.findByBusinessIdAndStaffUserIdAndDayOfWeek(businessId, staffId, date.getDayOfWeek()))
                .thenReturn(java.util.Optional.of(new StaffWorkingHours(businessId, staffId, date.getDayOfWeek(),
                        false, LocalTime.of(9, 0), LocalTime.of(17, 0))));
        when(appointmentRepository
                .existsByBusinessIdAndStaffUserIdAndAppointmentDateAndStatusInAndBlockedStartAtLessThanAndBlockedEndAtGreaterThan(
                        any(), any(), any(), anyCollection(), any(), any())).thenReturn(false);
    }

    @Test
    void returnsSlotsInsideBusinessAndStaffHours() {
        List<AvailabilityResponse> slots = availabilityService.findAvailableSlots(
                businessId, serviceId, date, null, "customer@example.com", "Bearer test");

        assertFalse(slots.isEmpty());
        assertEquals(LocalTime.of(9, 0), slots.get(0).startsAt());
        assertEquals(LocalTime.of(16, 15), slots.get(slots.size() - 1).startsAt());
        assertTrue(slots.stream().allMatch(s -> s.staffUserId().equals(staffId)));
    }

    @Test
    void returnsNoSlotsWhenBusinessIsClosed() {
        when(businessHoursRepository.findByBusinessIdAndDayOfWeek(businessId, date.getDayOfWeek()))
                .thenReturn(java.util.Optional.of(new BusinessWorkingHours(businessId, date.getDayOfWeek(),
                        true, null, null)));

        List<AvailabilityResponse> slots = availabilityService.findAvailableSlots(
                businessId, serviceId, date, null, "customer@example.com", "Bearer test");

        assertTrue(slots.isEmpty());
    }

    @Test
    void returnsNoSlotsWhenStaffIsOff() {
        when(staffHoursRepository.findByBusinessIdAndStaffUserIdAndDayOfWeek(businessId, staffId, date.getDayOfWeek()))
                .thenReturn(java.util.Optional.of(new StaffWorkingHours(businessId, staffId, date.getDayOfWeek(),
                        true, null, null)));

        List<AvailabilityResponse> slots = availabilityService.findAvailableSlots(
                businessId, serviceId, date, null, "customer@example.com", "Bearer test");

        assertTrue(slots.isEmpty());
    }

    @Test
    void hidesSlotsThatOverlapExistingAppointments() {
        when(appointmentRepository
                .existsByBusinessIdAndStaffUserIdAndAppointmentDateAndStatusInAndBlockedStartAtLessThanAndBlockedEndAtGreaterThan(
                        any(), any(), any(), anyCollection(), any(), any())).thenReturn(true);

        List<AvailabilityResponse> slots = availabilityService.findAvailableSlots(
                businessId, serviceId, date, null, "customer@example.com", "Bearer test");

        assertTrue(slots.isEmpty());
    }

    @Test
    void rejectsStaffNotAssignedToService() {
        UUID otherStaff = UUID.randomUUID();
        assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> availabilityService.findAvailableSlots(businessId, serviceId, date, otherStaff,
                        "customer@example.com", "Bearer test"));
    }
}
