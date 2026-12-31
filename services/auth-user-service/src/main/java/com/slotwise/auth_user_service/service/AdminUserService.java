package com.slotwise.auth_user_service.service;

import com.slotwise.auth_user_service.dto.AdminUserResponse;
import com.slotwise.auth_user_service.entity.User;
import com.slotwise.auth_user_service.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class AdminUserService {

    private final UserRepository userRepository;

    public AdminUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<AdminUserResponse> getAllUsers() {
        return userRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public AdminUserResponse updateUserStatus(
            UUID userId, User.UserStatus newStatus, String adminEmail) {

        User admin = userRepository.findByEmailIgnoreCase(adminEmail.trim())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Admin account was not found"));
        if (admin.getId().equals(userId) && newStatus == User.UserStatus.DEACTIVATED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "You cannot deactivate your own admin account");
        }

        User target = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User account not found"));
        target.setStatus(newStatus);
        return toResponse(userRepository.save(target));
    }

    private AdminUserResponse toResponse(User user) {
        return new AdminUserResponse(
                user.getId(), user.getFullName(), user.getEmail(),
                user.getPlatformRole().name(), user.getStatus().name(), user.getCreatedAt());
    }
}
