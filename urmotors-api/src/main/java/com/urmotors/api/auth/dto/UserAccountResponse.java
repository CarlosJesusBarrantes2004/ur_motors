package com.urmotors.api.auth.dto;

import java.time.Instant;
import java.util.Set;

public record UserAccountResponse(
        Long id,
        Long employeeId,
        String email,
        boolean active,
        boolean mustChangePassword,
        Set<String> roleIds,
        Instant createdAt
) {
}
