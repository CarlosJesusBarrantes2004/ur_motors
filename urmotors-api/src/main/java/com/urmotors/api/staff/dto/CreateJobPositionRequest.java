package com.urmotors.api.staff.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateJobPositionRequest(
        @NotBlank(message = "El nombre no puede estar vacío") @Size(max = 50) String name,
        @Size(max = 500) String description
) {
}
