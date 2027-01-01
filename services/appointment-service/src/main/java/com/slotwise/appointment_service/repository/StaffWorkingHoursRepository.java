package com.slotwise.appointment_service.repository;
import com.slotwise.appointment_service.entity.StaffWorkingHours;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.DayOfWeek; import java.util.List; import java.util.Optional; import java.util.UUID;
public interface StaffWorkingHoursRepository extends JpaRepository<StaffWorkingHours, UUID> {
    List<StaffWorkingHours> findAllByBusinessIdAndStaffUserIdOrderByDayOfWeek(UUID businessId, UUID staffUserId);
    Optional<StaffWorkingHours> findByBusinessIdAndStaffUserIdAndDayOfWeek(UUID businessId, UUID staffUserId, DayOfWeek dayOfWeek);
}
