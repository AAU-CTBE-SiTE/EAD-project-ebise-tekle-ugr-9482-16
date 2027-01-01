package com.slotwise.appointment_service.repository;
import com.slotwise.appointment_service.entity.BusinessWorkingHours;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.DayOfWeek; import java.util.List; import java.util.Optional; import java.util.UUID;
public interface BusinessWorkingHoursRepository extends JpaRepository<BusinessWorkingHours, UUID> {
    List<BusinessWorkingHours> findAllByBusinessIdOrderByDayOfWeek(UUID businessId);
    Optional<BusinessWorkingHours> findByBusinessIdAndDayOfWeek(UUID businessId, DayOfWeek dayOfWeek);
}
