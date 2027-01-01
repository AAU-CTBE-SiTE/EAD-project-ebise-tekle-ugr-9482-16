package com.slotwise.appointment_service.repository;
import com.slotwise.appointment_service.entity.ServiceOffering;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List; import java.util.Optional; import java.util.UUID;
public interface ServiceOfferingRepository extends JpaRepository<ServiceOffering, UUID> {
    List<ServiceOffering> findAllByBusinessIdAndActiveTrueOrderByNameAsc(UUID businessId);
    Optional<ServiceOffering> findByIdAndBusinessId(UUID id, UUID businessId);
    boolean existsByBusinessIdAndNameIgnoreCase(UUID businessId, String name);
}
