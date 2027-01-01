package com.slotwise.appointment_service.client;

import com.slotwise.appointment_service.dto.AuthBusinessMemberResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@FeignClient(name = "AUTH-USER-SERVICE")
public interface AuthMembershipClient {

    @GetMapping("/api/auth/me")
    Map<String, String> getCurrentUser(
            @RequestHeader("Authorization") String authorization);

    @GetMapping("/api/businesses/{businessId}/members")
    List<AuthBusinessMemberResponse> getBusinessMembers(
            @PathVariable("businessId") UUID businessId,
            @RequestHeader("Authorization") String authorization);
}
