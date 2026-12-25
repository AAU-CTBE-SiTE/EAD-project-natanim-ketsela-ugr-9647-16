
package com.eduflow.auth_service.instructor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InstructorRejectionRequest(

        @NotBlank(message = "A rejection reason is required.")
        @Size(max = 2000, message = "Rejection reason cannot exceed 2000 characters.")
        String reason

) {}
