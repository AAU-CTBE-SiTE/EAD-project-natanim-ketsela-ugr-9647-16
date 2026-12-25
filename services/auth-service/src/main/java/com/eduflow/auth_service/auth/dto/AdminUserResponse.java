package com.eduflow.auth_service.auth.dto;

import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;

public record AdminUserResponse(
        UUID userId,
        String fullName,
        String email,
        Set<String> roles,
        boolean enabled,
        OffsetDateTime createdAt
) {}