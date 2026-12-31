package com.slotwise.auth_user_service.service;

import com.slotwise.auth_user_service.dto.BusinessResponse;
import com.slotwise.auth_user_service.dto.CreateBusinessRequest;
import com.slotwise.auth_user_service.entity.Business;
import com.slotwise.auth_user_service.entity.BusinessMembership;
import com.slotwise.auth_user_service.entity.BusinessRole;
import com.slotwise.auth_user_service.entity.User;
import com.slotwise.auth_user_service.repository.BusinessMembershipRepository;
import com.slotwise.auth_user_service.repository.BusinessRepository;
import com.slotwise.auth_user_service.repository.UserRepository;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class BusinessService {

    private final BusinessRepository businessRepository;
    private final BusinessMembershipRepository membershipRepository;
    private final UserRepository userRepository;

    public BusinessService(
            BusinessRepository businessRepository,
            BusinessMembershipRepository membershipRepository,
            UserRepository userRepository) {

        this.businessRepository = businessRepository;
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public BusinessResponse createBusiness(
            CreateBusinessRequest request,
            String authenticatedEmail) {

        User user = userRepository.findByEmail(
                authenticatedEmail.trim().toLowerCase()
        ).orElseThrow(() ->
                new IllegalArgumentException("Authenticated user not found")
        );

        Business business = new Business(
                request.name().trim(),
                request.category().trim(),
                request.description()
        );

        Business savedBusiness = businessRepository.save(business);

        BusinessMembership membership = new BusinessMembership(
                savedBusiness,
                user,
                BusinessRole.OWNER
        );

        membershipRepository.save(membership);

        return new BusinessResponse(
                savedBusiness.getId(),
                savedBusiness.getName(),
                savedBusiness.getCategory(),
                savedBusiness.getDescription(),
                savedBusiness.getStatus().name(),
                membership.getRole().name()
        );
    }
}
