
package com.eduflow.auth_service.instructor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InstructorProfileUpdateRequest(

        @Size(max = 2000)
        String bio,

        @NotBlank(message = "Areas of expertise cannot be empty.")
        @Size(max = 2000)
        String areasOfExpertise

) {}
