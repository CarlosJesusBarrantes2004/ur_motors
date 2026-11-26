package com.urmotors.api.auth.mapper;

import com.urmotors.api.auth.dto.PermissionResponse;
import com.urmotors.api.auth.entity.Permission;
import org.springframework.stereotype.Component;

@Component
public class PermissionMapper {
    public PermissionResponse toResponse(Permission permission) {
        return new PermissionResponse(
                permission.getId(),
                permission.getCode(),
                permission.getName(),
                permission.getDescription(),
                permission.isActive()
        );
    }
}
