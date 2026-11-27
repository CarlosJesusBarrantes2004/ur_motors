package com.urmotors.api.auth.controller;

import com.urmotors.api.auth.dto.ChangePasswordRequest;
import com.urmotors.api.auth.dto.CreateUserAccountRequest;
import com.urmotors.api.auth.dto.UpdateUserRolesRequest;
import com.urmotors.api.auth.dto.UserAccountResponse;
import com.urmotors.api.auth.service.UserAccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserAccountController {
    private final UserAccountService userAccountService;

    @GetMapping
    public Page<UserAccountResponse> findAll(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "email") Pageable pageable
    ) {
        return userAccountService.findAll(search, pageable);
    }

    @GetMapping("/{id}")
    public UserAccountResponse findById(
            @PathVariable Long id
    ) {
        return userAccountService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserAccountResponse create(
            @Valid @RequestBody CreateUserAccountRequest request
    ) {
        return userAccountService.create(request);
    }

    @PatchMapping("/me/change-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication
    ) {
        userAccountService.changePassword(request, authentication);
    }

    @PostMapping("/{id}/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sendPasswordResetLink(@PathVariable Long id) {
        userAccountService.sendPasswordResetLink(id);
    }

    @PatchMapping("/{id}/roles")
    public UserAccountResponse updateRoles(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRolesRequest request
    ) {
        return userAccountService.updateRoles(id, request);
    }

    @PatchMapping("/{id}/activate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void activate(
            @PathVariable Long id
    ) {
        userAccountService.changeStatus(id, true);
    }

    @PatchMapping("/{id}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(
            @PathVariable Long id
    ) {
        userAccountService.changeStatus(id, false);
    }
}
