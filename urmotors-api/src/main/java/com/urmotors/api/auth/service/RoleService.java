package com.urmotors.api.auth.service;

import com.urmotors.api.auth.dto.CreateRoleRequest;
import com.urmotors.api.auth.dto.RoleResponse;
import com.urmotors.api.auth.dto.UpdateRoleRequest;
import com.urmotors.api.auth.entity.Role;
import com.urmotors.api.auth.mapper.RoleMapper;
import com.urmotors.api.auth.repository.PermissionRepository;
import com.urmotors.api.auth.repository.RoleRepository;
import com.urmotors.api.common.exception.DuplicateResourceException;
import com.urmotors.api.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class RoleService {
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RoleMapper roleMapper;

    @PreAuthorize("hasAuthority('roles:read')")
    public Page<RoleResponse> findAll(String search, Pageable pageable) {
        Page<Role> roles;

        if (search == null || search.isBlank()) {
            roles = roleRepository.findAll(pageable);
        } else {
            roles = roleRepository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(
                    search,
                    search,
                    pageable
            );
        }

        return roles.map(roleMapper::toResponse);
    }

    @PreAuthorize("hasAuthority('roles:read')")
    public RoleResponse findById(Long id) {
        return roleRepository.findById(id)
                .map(roleMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado"));
    }

    @PreAuthorize("hasAuthority('roles:create')")
    @Transactional
    public RoleResponse create(CreateRoleRequest request) {
        if (roleRepository.existsByCodeIgnoreCase(request.code())) {
            throw new DuplicateResourceException("Ya existe un rol con ese código");
        }

        Role role = roleMapper.toEntity(request);

        addPermissions(role, request.permissionIds());

        return roleMapper.toResponse(roleRepository.save(role));
    }

    @PreAuthorize("hasAuthority('roles:update')")
    @Transactional
    public RoleResponse update(Long id, UpdateRoleRequest request) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado"));

        role.setName(request.name());
        role.setActive(request.active());

        role.getPermissions().clear();
        addPermissions(role, request.permissionIds());

        return roleMapper.toResponse(roleRepository.save(role));
    }

    @PreAuthorize("hasAuthority('roles:delete')")
    @Transactional
    public void delete(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado"));

        roleRepository.delete(role);
    }

    private void addPermissions(Role role, Set<Long> permissionIds) {
        permissionIds.forEach(permissionId ->
                role.addPermission(
                        permissionRepository.getReferenceById(permissionId)
                ));
    }
}
