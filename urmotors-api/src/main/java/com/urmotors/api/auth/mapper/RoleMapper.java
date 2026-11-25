package com.urmotors.api.auth.mapper;

import com.urmotors.api.auth.dto.CreateRoleRequest;
import com.urmotors.api.auth.dto.RoleResponse;
import com.urmotors.api.auth.entity.Permission;
import com.urmotors.api.auth.entity.Role;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RoleMapper {
    public Role toEntity(CreateRoleRequest request) {
        Role role = new Role();
        role.setCode(request.code().toUpperCase());
        role.setActive(true);
        role.setName(request.name());
        return role;
    }

    public RoleResponse toResponse(Role role) {
        Set<String> permissions = role.getPermissions().stream()
                .map(Permission::getCode)
                .collect(Collectors.toSet());

        return new RoleResponse(
                role.getId(),
                role.getCode(),
                role.getName(),
                role.isActive(),
                permissions
        );
    }
}
