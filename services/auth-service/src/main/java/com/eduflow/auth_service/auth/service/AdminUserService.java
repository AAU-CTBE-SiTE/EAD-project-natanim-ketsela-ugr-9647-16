
package com.eduflow.auth_service.auth.service;

import com.eduflow.auth_service.auth.dto.AdminUserResponse;
import com.eduflow.auth_service.role.entity.Role;
import com.eduflow.auth_service.user.entity.User;
import com.eduflow.auth_service.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<AdminUserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::toAdminUserResponse)
                .toList();
    }

    private AdminUserResponse toAdminUserResponse(User user) {

        var roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return new AdminUserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                roles,
                user.isEnabled(),
                user.getCreatedAt()
        );
    }
    @Transactional
    public void updateUserStatus(UUID userId, boolean enabled) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found."));

        user.setEnabled(enabled);

        userRepository.save(user);
    }
}
