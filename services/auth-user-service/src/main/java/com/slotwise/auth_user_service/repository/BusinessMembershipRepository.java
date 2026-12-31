package com.slotwise.auth_user_service.repository;

import com.slotwise.auth_user_service.entity.BusinessMembership;
import com.slotwise.auth_user_service.entity.MembershipStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BusinessMembershipRepository
        extends JpaRepository<BusinessMembership, UUID> {

    List<BusinessMembership> findAllByUser_IdAndStatus(
            UUID userId, MembershipStatus status);

    List<BusinessMembership> findAllByBusiness_IdAndStatus(
            UUID businessId, MembershipStatus status);

    List<BusinessMembership> findAllByBusiness_IdOrderByCreatedAtAsc(UUID businessId);

    Optional<BusinessMembership> findByBusiness_IdAndUser_Id(
            UUID businessId, UUID userId);

    boolean existsByBusiness_IdAndUser_IdAndStatus(
            UUID businessId, UUID userId, MembershipStatus status);

    long countByBusiness_IdAndRoleAndStatus(
            UUID businessId,
            com.slotwise.auth_user_service.entity.BusinessRole role,
            MembershipStatus status);
}
