
package com.eduflow.auth_service.instructor.controller;

import com.eduflow.auth_service.instructor.dto.InstructorApplicationResponse;
import com.eduflow.auth_service.instructor.dto.InstructorProfileUpdateRequest;
import com.eduflow.auth_service.instructor.service.InstructorApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import com.eduflow.auth_service.instructor.entity.DocumentType;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestPart;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth/instructor/application")
@RequiredArgsConstructor
public class InstructorApplicationController {

    private final InstructorApplicationService instructorApplicationService;

    @GetMapping
    public ResponseEntity<InstructorApplicationResponse> getApplication(
            @AuthenticationPrincipal Jwt jwt) {

        UUID userId = UUID.fromString(jwt.getSubject());

        return ResponseEntity.ok(
                instructorApplicationService.getApplication(userId)
        );
    }

    @PutMapping("/profile")
    public ResponseEntity<Void> updateProfile(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody InstructorProfileUpdateRequest request) {

        UUID userId = UUID.fromString(jwt.getSubject());

        instructorApplicationService.updateProfile(userId, request);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/submit")
    public ResponseEntity<Void> submitApplication(
            @AuthenticationPrincipal Jwt jwt) {

        UUID userId = UUID.fromString(jwt.getSubject());

        instructorApplicationService.submitApplication(userId);

        return ResponseEntity.noContent().build();
    }
    @PostMapping(
            value = "/documents",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<Void> uploadDocument(
            @AuthenticationPrincipal Jwt jwt,
            @RequestPart("documentType") DocumentType documentType,
            @RequestPart("file") MultipartFile file) {

        UUID userId = UUID.fromString(jwt.getSubject());

        instructorApplicationService.uploadDocument(
                userId,
                documentType,
                file
        );

        return ResponseEntity.noContent().build();
    }
}
