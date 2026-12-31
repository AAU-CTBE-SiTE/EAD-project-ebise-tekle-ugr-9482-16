package com.slotwise.auth_user_service.service;

import com.slotwise.auth_user_service.dto.BusinessMemberResponse;
import com.slotwise.auth_user_service.entity.BusinessMembership;
import com.slotwise.auth_user_service.entity.BusinessRole;
import com.slotwise.auth_user_service.entity.MembershipStatus;
import com.slotwise.auth_user_service.repository.BusinessMembershipRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class BusinessMembershipService {

    private final BusinessAccessService accessService;
    private final BusinessMembershipRepository membershipRepository;

    public BusinessMembershipService(
            BusinessAccessService accessService,
            BusinessMembershipRepository membershipRepository) {
        this.accessService = accessService;
        this.membershipRepository = membershipRepository;
    }

    @Transactional
    public List<BusinessMemberResponse> getMembers(UUID businessId, String email) {
        accessService.requireMembership(businessId, email);
        return membershipRepository
                .findAllByBusiness_IdAndStatus(businessId, MembershipStatus.ACTIVE)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public BusinessMemberResponse changeRole(
            UUID businessId, UUID targetUserId,
            BusinessRole newRole, String actorEmail) {

        if (newRole == BusinessRole.OWNER) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "OWNER cannot be assigned through role changes; use an ownership transfer process");
        }

        BusinessMembership actor = accessService.requireRole(
                businessId, actorEmail, BusinessRole.OWNER);

        BusinessMembership target = findTargetMembership(businessId, targetUserId);
        if (target.getRole() == BusinessRole.OWNER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "The owner role cannot be changed here");
        }
        target.setRole(newRole);
        return toResponse(membershipRepository.save(target));
    }

    @Transactional
    public void deactivateMember(
            UUID businessId, UUID targetUserId, String actorEmail) {

        BusinessMembership actor = accessService.requireRole(
                businessId, actorEmail, BusinessRole.OWNER, BusinessRole.MANAGER);
        BusinessMembership target = findTargetMembership(businessId, targetUserId);

        if (target.getRole() == BusinessRole.OWNER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "An owner cannot be removed through membership management");
        }
        if (actor.getRole() == BusinessRole.MANAGER &&
                target.getRole() != BusinessRole.STAFF) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Managers can only remove staff members");
        }
        target.setStatus(MembershipStatus.INACTIVE);
        membershipRepository.save(target);
    }

    private BusinessMembership findTargetMembership(UUID businessId, UUID targetUserId) {
        BusinessMembership target = membershipRepository
                .findByBusiness_IdAndUser_Id(businessId, targetUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Business member not found"));
        if (target.getStatus() != MembershipStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Active business member not found");
        }
        return target;
    }

    private BusinessMemberResponse toResponse(BusinessMembership membership) {
        return new BusinessMemberResponse(
                membership.getUser().getId(),
                membership.getUser().getFullName(),
                membership.getUser().getEmail(),
                membership.getRole().name(),
                membership.getStatus().name(),
                membership.getCreatedAt());
    }
}
