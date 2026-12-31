package com.slotwise.auth_user_service.repository;

import com.slotwise.auth_user_service.entity.Invitation;
import com.slotwise.auth_user_service.entity.InvitationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvitationRepository extends JpaRepository<Invitation, UUID> {

    List<Invitation> findAllByBusiness_Id(UUID businessId);

    List<Invitation> findAllByEmailIgnoreCase(String email);

    Optional<Invitation> findByIdAndEmailIgnoreCase(UUID id, String email);

    boolean existsByBusiness_IdAndEmailIgnoreCaseAndStatus(
            UUID businessId,
            String email,
            InvitationStatus status
    );
}
