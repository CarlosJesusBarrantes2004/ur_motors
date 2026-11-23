package com.urmotors.api.auth.controller;

import com.urmotors.api.auth.dto.ChangePasswordRequest;
import com.urmotors.api.auth.dto.UserAccountRequest;
import com.urmotors.api.auth.dto.UserAccountResponse;
import com.urmotors.api.auth.service.UserAccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserAccountController {
    private final UserAccountService userAccountService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserAccountResponse create(
            @Valid @RequestBody UserAccountRequest request
    ) {
        return userAccountService.create(request);
    }

    @PostMapping("/change-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication
    ) {
        userAccountService.changePassword(request, authentication);
    }
}
