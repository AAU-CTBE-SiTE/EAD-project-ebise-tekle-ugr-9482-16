package com.slotwise.auth_user_service.service;

import com.slotwise.auth_user_service.entity.BusinessMembership;
import com.slotwise.auth_user_service.entity.BusinessRole;
import com.slotwise.auth_user_service.entity.MembershipStatus;
import com.slotwise.auth_user_service.repository.BusinessMembershipRepository;

import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.UUID;

@Service
public class BusinessAccessService {

    private final BusinessMembershipRepository membershipRepository;

    public BusinessAccessService(
            BusinessMembershipRepository membershipRepository) {
        this.membershipRepository = membershipRepository;
    }

    public BusinessMembership requireMembership(
            UUID businessId,
            UUID userId) {

        BusinessMembership membership =
                membershipRepository.findByBusiness_IdAndUser_Id(
                        businessId,
                        userId
                ).orElseThrow(() ->
                        new IllegalArgumentException(
                                "You do not belong to this business"
                        )
                );

        if (membership.getStatus() != MembershipStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Your membership is inactive"
            );
        }

        return membership;
    }

    public BusinessMembership requireRole(
            UUID businessId,
            UUID userId,
            BusinessRole... allowedRoles) {

        BusinessMembership membership =
                requireMembership(businessId, userId);

        boolean authorized = Arrays.asList(allowedRoles)
                .contains(membership.getRole());

        if (!authorized) {
            throw new IllegalArgumentException(
                    "You do not have permission to perform this action"
            );
        }

        return membership;
    }
}
