package com.urmotors.api.staff.dto;

public record JobPositionResponse(
        Long id,
        String name,
        String description,
        boolean active
) {
}
