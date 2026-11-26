package com.urmotors.api.auth.controller;

import com.urmotors.api.auth.dto.PermissionResponse;
import com.urmotors.api.auth.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
public class PermissionController {
    private final PermissionService permissionService;

    @GetMapping
    public Page<PermissionResponse> findAll(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 50, sort = "code") Pageable pageable
    ) {
        return permissionService.findAll(search, pageable);
    }

    @GetMapping("/{id}")
    public PermissionResponse findById(
            @PathVariable Long id
    ) {
        return permissionService.findById(id);
    }
}
