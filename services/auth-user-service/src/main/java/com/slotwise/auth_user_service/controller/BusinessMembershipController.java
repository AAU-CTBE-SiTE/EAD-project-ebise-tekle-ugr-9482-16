package com.slotwise.auth_user_service.controller;

import com.slotwise.auth_user_service.dto.BusinessMemberResponse;
import com.slotwise.auth_user_service.dto.UpdateMembershipRoleRequest;
import com.slotwise.auth_user_service.service.BusinessMembershipService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/businesses/{businessId}/members")
public class BusinessMembershipController {

    private final BusinessMembershipService membershipService;

    public BusinessMembershipController(BusinessMembershipService membershipService) {
        this.membershipService = membershipService;
    }

    @GetMapping
    public List<BusinessMemberResponse> getMembers(
            @PathVariable UUID businessId, Authentication authentication) {
        return membershipService.getMembers(businessId, authentication.getName());
    }

    @PatchMapping("/{userId}/role")
    public BusinessMemberResponse changeRole(
            @PathVariable UUID businessId,
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateMembershipRoleRequest request,
            Authentication authentication) {
        return membershipService.changeRole(
                businessId, userId, request.role(), authentication.getName());
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMember(
            @PathVariable UUID businessId,
            @PathVariable UUID userId,
            Authentication authentication) {
        membershipService.deactivateMember(
                businessId, userId, authentication.getName());
    }
}
