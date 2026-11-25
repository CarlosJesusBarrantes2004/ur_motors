package com.urmotors.api.auth.dto;

import java.util.Set;

public record RoleResponse(
        Long id,
        String code,
        String name,
        boolean active,
        Set<String> permissions
) {
}
