package com.slotwise.appointment_service.repository;
import com.slotwise.appointment_service.entity.StaffWorkingHours;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StaffWorkingHoursRepository extends JpaRepository<StaffWorkingHours, UUID> {
    List<StaffWorkingHours> findAllByBusinessIdAndStaffUserIdOrderByDayOfWeek(UUID businessId, UUID staffUserId);
    Optional<StaffWorkingHours> findByBusinessIdAndStaffUserIdAndDayOfWeek(UUID businessId, UUID staffUserId, DayOfWeek dayOfWeek);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select h from StaffWorkingHours h where h.businessId=:businessId and h.staffUserId=:staffUserId and h.dayOfWeek=:dayOfWeek")
    Optional<StaffWorkingHours> findForUpdate(@Param("businessId") UUID businessId,
        @Param("staffUserId") UUID staffUserId, @Param("dayOfWeek") DayOfWeek dayOfWeek);
}
