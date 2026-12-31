package com.slotwise.auth_user_service.repository;

import com.slotwise.auth_user_service.entity.Business;
import com.slotwise.auth_user_service.entity.BusinessStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BusinessRepository
        extends JpaRepository<Business, UUID> {

    List<Business> findAllByStatus(BusinessStatus status);
}
