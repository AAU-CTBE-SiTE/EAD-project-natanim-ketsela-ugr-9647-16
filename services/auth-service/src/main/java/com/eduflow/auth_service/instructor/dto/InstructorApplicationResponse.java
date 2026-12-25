
package com.eduflow.auth_service.instructor.dto;

import com.eduflow.auth_service.instructor.entity.ApprovalStatus;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record InstructorApplicationResponse(
        UUID userId,
        String bio,
        String areasOfExpertise,
        ApprovalStatus approvalStatus,
        OffsetDateTime submittedAt,
        OffsetDateTime reviewedAt,
        String rejectionReason,
        List<InstructorDocumentResponse> documents
) {}
