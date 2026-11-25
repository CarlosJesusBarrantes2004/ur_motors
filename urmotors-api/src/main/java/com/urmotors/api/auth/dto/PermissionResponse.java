package com.urmotors.api.auth.dto;

public record PermissionResponse(
        Long id,
        String code,
        String name,
        boolean active
) {
}
