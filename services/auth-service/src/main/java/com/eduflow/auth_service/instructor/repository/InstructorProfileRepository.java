
package com.eduflow.auth_service.instructor.repository;

import com.eduflow.auth_service.instructor.entity.ApprovalStatus;
import com.eduflow.auth_service.instructor.entity.InstructorProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InstructorProfileRepository
        extends JpaRepository<InstructorProfile, UUID> {

    Optional<InstructorProfile> findByUserId(UUID userId);

    List<InstructorProfile> findByApprovalStatus(ApprovalStatus approvalStatus);
}
