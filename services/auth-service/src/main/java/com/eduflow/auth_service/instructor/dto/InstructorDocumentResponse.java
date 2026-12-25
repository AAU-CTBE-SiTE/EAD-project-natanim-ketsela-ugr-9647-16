
package com.eduflow.auth_service.instructor.dto;

import com.eduflow.auth_service.instructor.entity.DocumentType;

import java.time.OffsetDateTime;
import java.util.UUID;

public record InstructorDocumentResponse(
        UUID id,
        DocumentType documentType,
        String originalFilename,
        String contentType,
        long fileSize,
        OffsetDateTime uploadedAt
) {}
