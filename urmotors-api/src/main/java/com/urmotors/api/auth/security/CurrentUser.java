package com.urmotors.api.auth.security;

import java.util.Set;

public record CurrentUser(
        Long userId,
        String email,
        Long employeeId,
        Set<String> roles,
        Set<String> authorities
) {
}
