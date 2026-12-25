package com.eduflow.auth_service.auth.controller;

import com.eduflow.auth_service.auth.dto.*;
import com.eduflow.auth_service.auth.service.AuthenticationService;
import com.eduflow.auth_service.auth.service.RegistrationService;
import com.eduflow.auth_service.user.entity.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final RegistrationService registrationService;
    private final AuthenticationService authenticationService;

    @PostMapping("/register/student")
    public ResponseEntity<Map<String, Object>> registerStudent(
            @Valid @RequestBody StudentRegistrationRequest request) {

        User user = registrationService.registerStudent(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                        "message", "Student registered successfully.",
                        "userId", user.getId()
                )
        );
    }

    @PostMapping("/register/instructor")
    public ResponseEntity<Map<String, Object>> registerInstructor(
            @Valid @RequestBody InstructorRegistrationRequest request) {

        User user = registrationService.registerInstructor(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                        "message", "Instructor account created. Complete your application to submit it for review.",
                        "userId", user.getId()
                )
        );
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(authenticationService.login(request));
    }
    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponse> getCurrentUser(
            @AuthenticationPrincipal Jwt jwt) {

        UUID userId = UUID.fromString(Objects.requireNonNull(jwt.getSubject()));

        return ResponseEntity.ok(
                authenticationService.getCurrentUser(userId)
        );
    }
}
