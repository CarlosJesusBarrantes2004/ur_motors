package com.urmotors.api.auth.security;

import java.util.Set;

public record CurrentUser(
        Long userId,
        Set<String> roles,
        Set<String> authorities
) {
}
