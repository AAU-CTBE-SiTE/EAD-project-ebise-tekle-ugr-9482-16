package com.slotwise.appointment_service.repository;
import com.slotwise.appointment_service.entity.ServiceStaffAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List; import java.util.Optional; import java.util.UUID;
public interface ServiceStaffAssignmentRepository extends JpaRepository<ServiceStaffAssignment, UUID> {
    List<ServiceStaffAssignment> findAllByBusinessIdAndServiceId(UUID businessId, UUID serviceId);
    Optional<ServiceStaffAssignment> findByBusinessIdAndServiceIdAndStaffUserId(UUID businessId, UUID serviceId, UUID staffUserId);
}
