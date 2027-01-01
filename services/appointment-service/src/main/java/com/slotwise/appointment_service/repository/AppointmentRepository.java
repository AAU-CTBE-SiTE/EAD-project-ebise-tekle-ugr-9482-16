package com.slotwise.appointment_service.repository;
import com.slotwise.appointment_service.entity.Appointment;
import com.slotwise.appointment_service.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
    Optional<Appointment> findByIdAndBusinessId(UUID id, UUID businessId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Appointment a where a.id=:appointmentId and a.businessId=:businessId")
    Optional<Appointment> findForUpdate(@Param("appointmentId") UUID appointmentId,
                                        @Param("businessId") UUID businessId);
    List<Appointment> findAllByBusinessIdAndCustomerEmailOrderByAppointmentDateDescStartsAtDesc(UUID businessId, String customerEmail);
    List<Appointment> findAllByBusinessIdOrderByAppointmentDateAscStartsAtAsc(UUID businessId);
    List<Appointment> findAllByBusinessIdAndStaffUserIdOrderByAppointmentDateAscStartsAtAsc(UUID businessId, UUID staffUserId);
    boolean existsByBusinessIdAndStaffUserIdAndAppointmentDateAndStatusInAndBlockedStartAtLessThanAndBlockedEndAtGreaterThan(
        UUID businessId, UUID staffUserId, LocalDate appointmentDate, Collection<AppointmentStatus> statuses,
        LocalDateTime requestedBlockedEnd, LocalDateTime requestedBlockedStart);
    boolean existsByBusinessIdAndStaffUserIdAndAppointmentDateAndStatusInAndIdNotAndBlockedStartAtLessThanAndBlockedEndAtGreaterThan(
        UUID businessId, UUID staffUserId, LocalDate appointmentDate, Collection<AppointmentStatus> statuses,
        UUID excludedAppointmentId, LocalDateTime requestedBlockedEnd, LocalDateTime requestedBlockedStart);
}
