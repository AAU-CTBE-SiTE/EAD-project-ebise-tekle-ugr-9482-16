package com.slotwise.auth_user_service.controller;

import com.slotwise.auth_user_service.dto.CreateInvitationRequest;
import com.slotwise.auth_user_service.dto.InvitationResponse;
import com.slotwise.auth_user_service.service.InvitationService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
public class InvitationController {

    private final InvitationService invitationService;

    public InvitationController(InvitationService invitationService) {
        this.invitationService = invitationService;
    }

    @PostMapping("/api/businesses/{businessId}/invitations")
    @ResponseStatus(HttpStatus.CREATED)
    public InvitationResponse invite(
            @PathVariable UUID businessId,
            @Valid @RequestBody CreateInvitationRequest request,
            Authentication authentication) {

        return invitationService.createInvitation(
                businessId, request, authentication.getName());
    }

    @GetMapping("/api/invitations/my")
    public List<InvitationResponse> myInvitations(Authentication authentication) {
        return invitationService.getMyInvitations(authentication.getName());
    }

    @PostMapping("/api/invitations/{invitationId}/accept")
    public InvitationResponse accept(
            @PathVariable UUID invitationId,
            Authentication authentication) {

        return invitationService.acceptInvitation(
                invitationId, authentication.getName());
    }

    @PostMapping("/api/invitations/{invitationId}/reject")
    public InvitationResponse reject(
            @PathVariable UUID invitationId,
            Authentication authentication) {

        return invitationService.rejectInvitation(
                invitationId, authentication.getName());
    }

    @PostMapping("/api/invitations/{invitationId}/resend")
    public InvitationResponse resend(
            @PathVariable UUID invitationId,
            Authentication authentication) {

        return invitationService.resendInvitation(
                invitationId, authentication.getName());
    }
}
