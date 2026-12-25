
package com.eduflow.auth_service.instructor.service;

import com.eduflow.auth_service.instructor.dto.InstructorApplicationResponse;
import com.eduflow.auth_service.instructor.dto.InstructorDocumentResponse;
import com.eduflow.auth_service.instructor.dto.InstructorProfileUpdateRequest;
import com.eduflow.auth_service.instructor.entity.ApprovalStatus;
import com.eduflow.auth_service.instructor.entity.DocumentType;
import com.eduflow.auth_service.instructor.entity.InstructorDocument;
import com.eduflow.auth_service.instructor.entity.InstructorProfile;
import com.eduflow.auth_service.instructor.port.DocumentStoragePort;
import com.eduflow.auth_service.instructor.repository.InstructorDocumentRepository;
import com.eduflow.auth_service.instructor.repository.InstructorProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InstructorApplicationService {

    private final InstructorProfileRepository instructorProfileRepository;
    private final InstructorDocumentRepository instructorDocumentRepository;
    private final DocumentStoragePort documentStoragePort;
    private final DocumentValidator documentValidator;

    @Transactional
    public void submitApplication(UUID userId) {

        // Find the instructor's profile.
        InstructorProfile profile = instructorProfileRepository
                .findByUserId(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Instructor profile not found."));

        // Only DRAFT and REJECTED applications can be submitted.
        if (profile.getApprovalStatus() != ApprovalStatus.DRAFT
                && profile.getApprovalStatus() != ApprovalStatus.REJECTED) {
            throw new IllegalStateException(
                    "Only draft or rejected applications can be submitted.");
        }

        // Areas of expertise are required.
        if (profile.getAreasOfExpertise() == null
                || profile.getAreasOfExpertise().isBlank()) {
            throw new IllegalArgumentException(
                    "Areas of expertise must be provided before submission.");
        }

        // Retrieve all uploaded documents.
        Set<DocumentType> uploadedDocuments =
                instructorDocumentRepository
                        .findByInstructorProfileUserId(userId)
                        .stream()
                        .map(InstructorDocument::getDocumentType)
                        .collect(Collectors.toCollection(HashSet::new));

        // Determine which required documents are missing.
        Set<DocumentType> requiredDocuments = Set.of(
                DocumentType.ACADEMIC_TRANSCRIPT,
                DocumentType.CV,
                DocumentType.LETTER_OF_INTEREST
        );

        Set<DocumentType> missingDocuments = new HashSet<>(requiredDocuments);
        missingDocuments.removeAll(uploadedDocuments);

        if (!missingDocuments.isEmpty()) {
            throw new IllegalArgumentException(
                    "All three required documents must be uploaded before submission.");
        }

        // Submit the application.
        profile.setApprovalStatus(ApprovalStatus.PENDING);
        profile.setSubmittedAt(OffsetDateTime.now());

        // Clear information from any previous rejection.
        profile.setReviewedAt(null);
        profile.setReviewedBy(null);
        profile.setRejectionReason(null);

        instructorProfileRepository.save(profile);
    }

    @Transactional
    public void updateProfile(
            UUID userId,
            InstructorProfileUpdateRequest request) {

        InstructorProfile profile = instructorProfileRepository
                .findByUserId(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Instructor profile not found."));

        if (profile.getApprovalStatus() != ApprovalStatus.DRAFT
                && profile.getApprovalStatus() != ApprovalStatus.REJECTED) {
            throw new IllegalStateException(
                    "Profile can only be edited while the application is DRAFT or REJECTED.");
        }

        profile.setBio(request.bio());
        profile.setAreasOfExpertise(request.areasOfExpertise().trim());

        instructorProfileRepository.save(profile);
    }


    @Transactional
    public void uploadDocument(
            UUID userId,
            DocumentType documentType,
            MultipartFile file) {

        InstructorProfile profile = instructorProfileRepository
                .findByUserId(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Instructor profile not found."));

        if (profile.getApprovalStatus() != ApprovalStatus.DRAFT
                && profile.getApprovalStatus() != ApprovalStatus.REJECTED) {
            throw new IllegalStateException(
                    "Documents cannot be modified in the current application status.");
        }

        documentValidator.validate(file);

        InstructorDocument document = instructorDocumentRepository
                .findByInstructorProfileUserIdAndDocumentType(userId, documentType)
                .orElseGet(InstructorDocument::new);

        String previousObjectKey = document.getId() != null
                ? document.getObjectKey()
                : null;

        String objectKey = "instructor-documents/"
                + userId + "/"
                + documentType + "/"
                + UUID.randomUUID() + ".pdf";

        documentStoragePort.upload(objectKey, file);

        try {
            document.setInstructorProfile(profile);
            document.setDocumentType(documentType);
            document.setObjectKey(objectKey);
            document.setOriginalFilename(file.getOriginalFilename());
            document.setContentType("application/pdf");
            document.setFileSize(file.getSize());

            instructorDocumentRepository.save(document);

        } catch (RuntimeException exception) {
            documentStoragePort.delete(objectKey);
            throw exception;
        }

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCompletion(int status) {

                        if (status == STATUS_COMMITTED) {

                            if (previousObjectKey != null) {
                                documentStoragePort.delete(previousObjectKey);
                            }

                        } else {
                            documentStoragePort.delete(objectKey);
                        }
                    }
                });
    }

    @Transactional(readOnly = true)
    public InstructorApplicationResponse getApplication(UUID userId) {

        // Retrieve the instructor profile.
        InstructorProfile profile = instructorProfileRepository
                .findByUserId(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Instructor profile not found."));

        // Retrieve the applicant's uploaded documents.
        List<InstructorDocumentResponse> documents =
                instructorDocumentRepository
                        .findByInstructorProfileUserId(userId)
                        .stream()
                        .map(document -> new InstructorDocumentResponse(
                                document.getId(),
                                document.getDocumentType(),
                                document.getOriginalFilename(),
                                document.getContentType(),
                                document.getFileSize(),
                                document.getUploadedAt()
                        ))
                        .toList();

        // Construct the application response.
        return new InstructorApplicationResponse(
                userId,
                profile.getBio(),
                profile.getAreasOfExpertise(),
                profile.getApprovalStatus(),
                profile.getSubmittedAt(),
                profile.getReviewedAt(),
                profile.getRejectionReason(),
                documents
        );
    }

}
