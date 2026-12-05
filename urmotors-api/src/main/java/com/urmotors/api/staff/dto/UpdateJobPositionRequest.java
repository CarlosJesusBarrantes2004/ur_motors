package com.urmotors.api.staff.dto;

import jakarta.validation.constraints.Size;

public record UpdateJobPositionRequest(
        @Size(max = 50) String name,
        @Size(max = 500) String description
) {
}
