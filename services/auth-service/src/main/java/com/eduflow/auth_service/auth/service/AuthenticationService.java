
package com.eduflow.auth_service.auth.service;

import com.eduflow.auth_service.auth.dto.AuthResponse;
import com.eduflow.auth_service.auth.dto.CurrentUserResponse;
import com.eduflow.auth_service.auth.dto.LoginRequest;
import com.eduflow.auth_service.role.entity.Role;
import com.eduflow.auth_service.security.service.JwtService;
import com.eduflow.auth_service.user.entity.User;
import com.eduflow.auth_service.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        // 1. Authenticate the email and password.
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        // 2. Retrieve the authenticated user.
        User user = userRepository.findByEmailIgnoreCase(
                        authentication.getName()
                )
                .orElseThrow(() ->
                        new IllegalStateException("Authenticated user not found.")
                );

        // 3. Generate the JWT.
        String token = jwtService.generateToken(user);

        // 4. Extract the user's role names.
        var roles = user.getRoles()
                .stream()
                .map(Role::getName)
                .collect(java.util.stream.Collectors.toSet());

        // 5. Return the authentication response.
        return new AuthResponse(
                token,
                "Bearer",
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                roles
        );
    }
    @Transactional(readOnly = true)
    public CurrentUserResponse getCurrentUser(UUID userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found."));

        Set<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return new CurrentUserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                roles,
                user.isEnabled()
        );
    }
}
