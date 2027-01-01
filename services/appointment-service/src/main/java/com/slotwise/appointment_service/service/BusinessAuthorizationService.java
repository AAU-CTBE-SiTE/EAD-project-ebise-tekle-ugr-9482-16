package com.slotwise.appointment_service.service;

import com.slotwise.appointment_service.client.AuthMembershipClient;
import com.slotwise.appointment_service.dto.AuthBusinessMemberResponse;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.Map;

@Service
public class BusinessAuthorizationService {
    private final AuthMembershipClient authClient;
    public BusinessAuthorizationService(AuthMembershipClient authClient) { this.authClient = authClient; }

    public void requireActiveAccount(String email, String authorization) {
        try {
            Map<String, String> currentUser =
                    authClient.getCurrentUser(authorization);

            String verifiedEmail = currentUser.get("email");

            if (verifiedEmail == null ||
                    !verifiedEmail.equalsIgnoreCase(email)) {
                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated account could not be verified");
            }
        } catch (FeignException.Unauthorized | FeignException.Forbidden ex) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Your account is not active or the token is invalid");
        } catch (FeignException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Could not verify account with Auth Service");
        }
    }

    public AuthBusinessMemberResponse requireRole(UUID businessId, String email, String authorization, String... roles) {
        AuthBusinessMemberResponse member = requireMember(businessId, email, authorization);
        if (!Arrays.asList(roles).contains(member.role())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission for this business operation");
        }
        return member;
    }

    public List<AuthBusinessMemberResponse> getMembersForAssignment(UUID businessId, String authorization) {
        try { return authClient.getBusinessMembers(businessId, authorization); }
        catch (FeignException.Forbidden | FeignException.Unauthorized ex) { throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Active business membership is required"); }
        catch (FeignException ex) { throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not verify business membership with Auth Service"); }
    }

    public AuthBusinessMemberResponse requireMember(UUID businessId, String email, String authorization) {
        List<AuthBusinessMemberResponse> members;
        try {
            members = authClient.getBusinessMembers(businessId, authorization);
        } catch (FeignException.Forbidden | FeignException.Unauthorized ex) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Active business membership is required");
        } catch (FeignException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not verify business membership with Auth Service");
        }
        return members.stream()
                .filter(m -> m.email() != null && m.email().equalsIgnoreCase(email))
                .filter(m -> "ACTIVE".equals(m.status()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Active business membership is required"));
    }
}
