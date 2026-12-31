package com.slotwise.auth_user_service.service;

import com.slotwise.auth_user_service.entity.Business;
import com.slotwise.auth_user_service.entity.BusinessMembership;
import com.slotwise.auth_user_service.entity.BusinessRole;
import com.slotwise.auth_user_service.entity.BusinessStatus;
import com.slotwise.auth_user_service.entity.MembershipStatus;
import com.slotwise.auth_user_service.entity.User;
import com.slotwise.auth_user_service.repository.BusinessMembershipRepository;
import com.slotwise.auth_user_service.repository.BusinessRepository;
import com.slotwise.auth_user_service.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.UUID;

@Service
public class BusinessAccessService {

    private final BusinessMembershipRepository membershipRepository;
    private final BusinessRepository businessRepository;
    private final UserRepository userRepository;

    public BusinessAccessService(
            BusinessMembershipRepository membershipRepository,
            BusinessRepository businessRepository,
            UserRepository userRepository) {
        this.membershipRepository = membershipRepository;
        this.businessRepository = businessRepository;
        this.userRepository = userRepository;
    }

    public BusinessMembership requireMembership(UUID businessId, UUID userId) {
        requireActiveBusiness(businessId);

        BusinessMembership membership = membershipRepository
                .findByBusiness_IdAndUser_Id(businessId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "You do not belong to this business"));

        if (membership.getStatus() != MembershipStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Your business membership is inactive");
        }
        return membership;
    }

    public BusinessMembership requireMembership(UUID businessId, String email) {
        User user = findUser(email);
        return requireMembership(businessId, user.getId());
    }

    public BusinessMembership requireRole(
            UUID businessId, UUID userId, BusinessRole... allowedRoles) {
        BusinessMembership membership = requireMembership(businessId, userId);
        if (!Arrays.asList(allowedRoles).contains(membership.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You do not have permission to perform this action");
        }
        return membership;
    }

    public BusinessMembership requireRole(
            UUID businessId, String email, BusinessRole... allowedRoles) {
        User user = findUser(email);
        return requireRole(businessId, user.getId(), allowedRoles);
    }

    public User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Authenticated user was not found"));
    }

    public Business requireActiveBusiness(UUID businessId) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Business not found"));
        if (business.getStatus() != BusinessStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Business is inactive");
        }
        return business;
    }
}
