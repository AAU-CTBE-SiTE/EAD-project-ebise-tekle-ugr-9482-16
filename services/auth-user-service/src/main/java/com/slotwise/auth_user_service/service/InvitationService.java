package com.slotwise.auth_user_service.service;

import com.slotwise.auth_user_service.dto.CreateInvitationRequest;
import com.slotwise.auth_user_service.dto.InvitationResponse;
import com.slotwise.auth_user_service.entity.*;
import com.slotwise.auth_user_service.repository.*;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.mail.MailException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class InvitationService {

    private static final Logger log =
            LoggerFactory.getLogger(InvitationService.class);

    private final InvitationRepository invitationRepository;
    private final BusinessRepository businessRepository;
    private final BusinessMembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final InvitationEmailService emailService;

    public InvitationService(
            InvitationRepository invitationRepository,
            BusinessRepository businessRepository,
            BusinessMembershipRepository membershipRepository,
            UserRepository userRepository,
            InvitationEmailService emailService) {

        this.invitationRepository = invitationRepository;
        this.businessRepository = businessRepository;
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    @Transactional
    public InvitationResponse createInvitation(
            UUID businessId,
            CreateInvitationRequest request,
            String authenticatedEmail) {

        User inviter = userRepository.findByEmail(
                authenticatedEmail.trim().toLowerCase()
        ).orElseThrow(() -> new IllegalArgumentException("User not found"));

        BusinessMembership inviterMembership =
                membershipRepository.findByBusiness_IdAndUser_Id(
                        businessId, inviter.getId()
                ).orElseThrow(() ->
                        new IllegalArgumentException("Business membership not found"));

        if (inviterMembership.getStatus() != MembershipStatus.ACTIVE ||
                (inviterMembership.getRole() != BusinessRole.OWNER &&
                        inviterMembership.getRole() != BusinessRole.MANAGER)) {
            throw new IllegalArgumentException("You cannot invite staff to this business");
        }

        if (request.role() == BusinessRole.OWNER) {
            throw new IllegalArgumentException("OWNER role cannot be assigned through invitations");
        }

        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new IllegalArgumentException("Business not found"));

        if (business.getStatus() != BusinessStatus.ACTIVE) {
            throw new IllegalArgumentException("Business is inactive");
        }

        String email = request.email().trim().toLowerCase();

        if (membershipRepository.findAllByBusiness_IdAndStatus(
                businessId, MembershipStatus.ACTIVE
        ).stream().anyMatch(m ->
                m.getUser().getEmail().equalsIgnoreCase(email))) {
            throw new IllegalArgumentException("This user is already a member");
        }

        if (invitationRepository.existsByBusiness_IdAndEmailIgnoreCaseAndStatus(
                businessId, email, InvitationStatus.PENDING)) {
            throw new IllegalArgumentException("A pending invitation already exists");
        }

        Invitation invitation = new Invitation();
        invitation.setBusiness(business);
        invitation.setEmail(email);
        invitation.setRole(request.role());
        invitation.setInvitedBy(inviter.getId());
        invitation.setExpiresAt(LocalDateTime.now().plusDays(7));

        invitation = invitationRepository.save(invitation);

        try {
            emailService.sendInvitation(
                    invitation.getEmail(),
                    invitation.getBusiness().getName(),
                    invitation.getRole().name(),
                    invitation.getExpiresAt()
            );
        } catch (MailException exception) {
            log.error(
                    "Invitation saved, but email delivery failed for {}",
                    invitation.getEmail(),
                    exception
            );
        }

        return toResponse(invitation);
    }

    @Transactional
    public InvitationResponse acceptInvitation(
            UUID invitationId, String authenticatedEmail) {

        String email = authenticatedEmail.trim().toLowerCase();

        Invitation invitation = invitationRepository
                .findByIdAndEmailIgnoreCase(invitationId, email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invitation not found"));
        validatePending(invitation);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        BusinessMembership membership =
                membershipRepository.findByBusiness_IdAndUser_Id(
                        invitation.getBusiness().getId(), user.getId()
                ).orElse(null);

        if (membership == null) {
            membership = new BusinessMembership();
            membership.setBusiness(invitation.getBusiness());
            membership.setUser(user);
        }

        membership.setRole(invitation.getRole());
        membership.setStatus(MembershipStatus.ACTIVE);
        membershipRepository.save(membership);

        invitation.setStatus(InvitationStatus.ACCEPTED);
        invitationRepository.save(invitation);

        return toResponse(invitation);
    }

    @Transactional
    public InvitationResponse rejectInvitation(
            UUID invitationId, String authenticatedEmail) {

        String email = authenticatedEmail.trim().toLowerCase();

        Invitation invitation = invitationRepository
                .findByIdAndEmailIgnoreCase(invitationId, email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invitation not found"));

        validatePending(invitation);

        invitation.setStatus(InvitationStatus.REJECTED);
        invitationRepository.save(invitation);

        return toResponse(invitation);
    }

    @Transactional
    public InvitationResponse resendInvitation(
            UUID invitationId, String authenticatedEmail) {

        Invitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invitation not found"));

        User inviter = userRepository.findByEmail(
                authenticatedEmail.trim().toLowerCase()
        ).orElseThrow(() -> new IllegalArgumentException("User not found"));

        BusinessMembership membership =
                membershipRepository.findByBusiness_IdAndUser_Id(
                        invitation.getBusiness().getId(), inviter.getId()
                ).orElseThrow(() ->
                        new IllegalArgumentException("Business membership not found"));

        if (membership.getStatus() != MembershipStatus.ACTIVE ||
                (membership.getRole() != BusinessRole.OWNER &&
                        membership.getRole() != BusinessRole.MANAGER)) {
            throw new IllegalArgumentException("You cannot resend invitations");
        }

        if (invitation.getStatus() != InvitationStatus.EXPIRED &&
                !(invitation.getStatus() == InvitationStatus.PENDING &&
                        invitation.getExpiresAt().isBefore(LocalDateTime.now()))) {
            throw new IllegalArgumentException("Only expired invitations can be resent");
        }

        invitation.setStatus(InvitationStatus.PENDING);
        invitation.setExpiresAt(LocalDateTime.now().plusDays(7));

        invitation = invitationRepository.save(invitation);

        try {
            emailService.sendInvitation(
                    invitation.getEmail(),
                    invitation.getBusiness().getName(),
                    invitation.getRole().name(),
                    invitation.getExpiresAt()
            );
        } catch (MailException exception) {
            log.error(
                    "Invitation resent, but email delivery failed for {}",
                    invitation.getEmail(),
                    exception
            );
        }

        return toResponse(invitation);
    }

    public List<InvitationResponse> getMyInvitations(String authenticatedEmail) {
        return invitationRepository.findAllByEmailIgnoreCase(
                authenticatedEmail.trim().toLowerCase()
        ).stream().map(this::toResponse).toList();
    }

    private void validatePending(Invitation invitation) {
        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new IllegalArgumentException("Invitation is not pending");
        }

        if (invitation.getExpiresAt().isBefore(LocalDateTime.now())) {
            invitation.setStatus(InvitationStatus.EXPIRED);
            invitationRepository.save(invitation);
            throw new IllegalArgumentException("Invitation has expired");
        }

        if (invitation.getBusiness().getStatus() != BusinessStatus.ACTIVE) {
            throw new IllegalArgumentException("Business is inactive");
        }
    }
 private InvitationResponse toResponse(Invitation invitation) {
        return new InvitationResponse(
                invitation.getId(),
                invitation.getBusiness().getId(),
                invitation.getBusiness().getName(),
                invitation.getEmail(),
                invitation.getRole().name(),
                invitation.getStatus().name(),
                invitation.getExpiresAt()
        );
    }
}
