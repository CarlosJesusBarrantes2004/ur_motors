package com.urmotors.api.auth.service;

import com.urmotors.api.auth.dto.PermissionResponse;
import com.urmotors.api.auth.entity.Permission;
import com.urmotors.api.auth.mapper.PermissionMapper;
import com.urmotors.api.auth.repository.PermissionRepository;
import com.urmotors.api.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PermissionService {
    private final PermissionRepository permissionRepository;
    private final PermissionMapper permissionMapper;

    @PreAuthorize("hasAuthority('permissions:read')")
    public Page<PermissionResponse> findAll(
            String search, Pageable pageable
    ) {
        Page<Permission> permissions;

        if (search == null || search.isBlank()) {
            permissions = permissionRepository.findAll(pageable);
        } else {
            permissions = permissionRepository
                    .findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(
                            search, search, pageable
                    );
        }

        return permissions.map(permissionMapper::toResponse);
    }

    @PreAuthorize("hasAuthority('permissions:read')")
    public PermissionResponse findById(Long id) {
        return permissionRepository.findById(id)
                .map(permissionMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Permiso no encontrado"));
    }
}
