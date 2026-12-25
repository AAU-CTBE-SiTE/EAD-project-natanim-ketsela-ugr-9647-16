
package com.eduflow.auth_service.auth.dto;

import java.util.Set;
import java.util.UUID;

public record CurrentUserResponse(
        UUID userId,
        String fullName,
        String email,
        Set<String> roles,
        boolean enabled
) {}
