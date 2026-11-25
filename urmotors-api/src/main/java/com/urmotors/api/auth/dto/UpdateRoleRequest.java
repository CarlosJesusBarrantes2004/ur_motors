package com.urmotors.api.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record UpdateRoleRequest(
        @NotBlank @Size(max = 100) String name,
        boolean active,
        Set<Long> permissionIds
) {
}
