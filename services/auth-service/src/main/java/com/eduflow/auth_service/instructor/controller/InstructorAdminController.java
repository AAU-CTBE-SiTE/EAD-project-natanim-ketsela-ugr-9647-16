
package com.eduflow.auth_service.instructor.controller;

import com.eduflow.auth_service.instructor.dto.InstructorApplicationResponse;
import com.eduflow.auth_service.instructor.dto.InstructorRejectionRequest;
import com.eduflow.auth_service.instructor.service.InstructorApprovalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth/admin/instructors")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class InstructorAdminController {

    private final InstructorApprovalService instructorApprovalService;

    @GetMapping("/pending")
    public ResponseEntity<List<InstructorApplicationResponse>> getPendingApplications() {

        return ResponseEntity.ok(
                instructorApprovalService.getPendingApplications()
        );
    }

    @GetMapping("/{userId}")
    public ResponseEntity<InstructorApplicationResponse> getApplicationForReview(
            @PathVariable UUID userId) {

        return ResponseEntity.ok(
                instructorApprovalService.getApplicationForReview(userId)
        );
    }

    @PostMapping("/{userId}/approve")
    public ResponseEntity<Void> approveApplication(
            @PathVariable UUID userId,
            @AuthenticationPrincipal Jwt jwt) {

        UUID adminUserId = UUID.fromString(jwt.getSubject());

        instructorApprovalService.approveApplication(userId, adminUserId);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{userId}/reject")
    public ResponseEntity<Void> rejectApplication(
            @PathVariable UUID userId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody InstructorRejectionRequest request) {

        UUID adminUserId = UUID.fromString(jwt.getSubject());

        instructorApprovalService.rejectApplication(
                userId,
                adminUserId,
                request.reason()
        );

        return ResponseEntity.noContent().build();
    }
}
