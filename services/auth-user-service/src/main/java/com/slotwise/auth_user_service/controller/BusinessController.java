package com.slotwise.auth_user_service.controller;

import com.slotwise.auth_user_service.dto.BusinessResponse;
import com.slotwise.auth_user_service.dto.CreateBusinessRequest;
import com.slotwise.auth_user_service.service.BusinessService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/businesses")
public class BusinessController {

    private final BusinessService businessService;

    public BusinessController(BusinessService businessService) {
        this.businessService = businessService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BusinessResponse createBusiness(
            @Valid @RequestBody CreateBusinessRequest request,
            Authentication authentication) {

        return businessService.createBusiness(
                request,
                authentication.getName()
        );
    }
}
