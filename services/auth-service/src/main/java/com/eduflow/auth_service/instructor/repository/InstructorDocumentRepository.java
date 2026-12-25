
package com.eduflow.auth_service.instructor.repository;

import com.eduflow.auth_service.instructor.entity.DocumentType;
import com.eduflow.auth_service.instructor.entity.InstructorDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InstructorDocumentRepository
        extends JpaRepository<InstructorDocument, UUID> {

    List<InstructorDocument> findByInstructorProfileUserId(UUID userId);

    Optional<InstructorDocument> findByInstructorProfileUserIdAndDocumentType(
            UUID userId,
            DocumentType documentType
    );

    boolean existsByInstructorProfileUserIdAndDocumentType(
            UUID userId,
            DocumentType documentType
    );
}
