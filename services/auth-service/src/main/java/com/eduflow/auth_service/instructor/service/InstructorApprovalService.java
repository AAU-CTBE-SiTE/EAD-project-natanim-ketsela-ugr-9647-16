
package com.eduflow.auth_service.instructor.service;

import com.eduflow.auth_service.instructor.dto.InstructorApplicationResponse;
import com.eduflow.auth_service.instructor.dto.InstructorDocumentResponse;
import com.eduflow.auth_service.instructor.entity.ApprovalStatus;
import com.eduflow.auth_service.instructor.entity.InstructorProfile;
import com.eduflow.auth_service.instructor.repository.InstructorDocumentRepository;
import com.eduflow.auth_service.instructor.repository.InstructorProfileRepository;
import com.eduflow.auth_service.role.entity.Role;
import com.eduflow.auth_service.role.repository.RoleRepository;
import com.eduflow.auth_service.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InstructorApprovalService {

    private final InstructorProfileRepository instructorProfileRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final InstructorDocumentRepository instructorDocumentRepository;

    @Transactional
    public void approveApplication(UUID applicantUserId, UUID adminUserId) {

        InstructorProfile profile = instructorProfileRepository
                .findByUserId(applicantUserId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Instructor profile not found."));

        if (profile.getApprovalStatus() != ApprovalStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending applications can be approved.");
        }

        // Retrieve the INSTRUCTOR role.
        Role instructorRole = roleRepository.findByName("INSTRUCTOR")
                .orElseThrow(() ->
                        new IllegalStateException("INSTRUCTOR role not found."));

        // Grant the instructor role to the applicant.
        profile.getUser().getRoles().add(instructorRole);
        userRepository.save(profile.getUser());

        // Update the application review information.
        profile.setApprovalStatus(ApprovalStatus.APPROVED);
        profile.setReviewedAt(OffsetDateTime.now());
        profile.setReviewedBy(adminUserId);
        profile.setRejectionReason(null);

        instructorProfileRepository.save(profile);
    }

    @Transactional
    public void rejectApplication(
            UUID applicantUserId,
            UUID adminUserId,
            String reason) {

        InstructorProfile profile = instructorProfileRepository
                .findByUserId(applicantUserId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Instructor profile not found."));

        if (profile.getApprovalStatus() != ApprovalStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending applications can be rejected.");
        }

        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException(
                    "A rejection reason is required.");
        }

        // Update the application review information.
        profile.setApprovalStatus(ApprovalStatus.REJECTED);
        profile.setReviewedAt(OffsetDateTime.now());
        profile.setReviewedBy(adminUserId);
        profile.setRejectionReason(reason.trim());

        instructorProfileRepository.save(profile);
    }

    @Transactional(readOnly = true)
    public List<InstructorApplicationResponse> getPendingApplications() {

        return instructorProfileRepository
                .findByApprovalStatus(ApprovalStatus.PENDING)
                .stream()
                .map(this::toApplicationResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public InstructorApplicationResponse getApplicationForReview(
            UUID applicantUserId) {

        InstructorProfile profile = instructorProfileRepository
                .findByUserId(applicantUserId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Instructor profile not found."));

        if (profile.getApprovalStatus() != ApprovalStatus.PENDING) {
            throw new IllegalStateException(
                    "This application is not awaiting review.");
        }

        return toApplicationResponse(profile);
    }

    private InstructorApplicationResponse toApplicationResponse(
            InstructorProfile profile) {

        List<InstructorDocumentResponse> documents =
                instructorDocumentRepository
                        .findByInstructorProfileUserId(profile.getUserId())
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

        return new InstructorApplicationResponse(
                profile.getUserId(),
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
