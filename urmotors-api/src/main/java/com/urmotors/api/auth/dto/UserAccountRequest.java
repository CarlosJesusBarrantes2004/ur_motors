package com.urmotors.api.auth.dto;

import jakarta.validation.constraints.*;

import java.util.Set;

public record UserAccountRequest(
        @NotNull Long employeeId,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 12, max = 128) String temporaryPassword,
        @NotEmpty Set<Long> roleIds
) {
}
