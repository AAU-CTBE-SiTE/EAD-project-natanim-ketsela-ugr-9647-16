
package com.eduflow.auth_service.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InstructorRegistrationRequest(

        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @NotBlank
        @Size(min = 8, max = 72)
        String password,

        @NotBlank
        @Size(max = 150)
        String fullName,

        @Size(max = 2000)
        String bio,

        @Size(max = 2000)
        String areasOfExpertise

) {}
