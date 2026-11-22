package com.urmotors.api.auth.controller;

import com.urmotors.api.auth.dto.UserAccountRequest;
import com.urmotors.api.auth.dto.UserAccountResponse;
import com.urmotors.api.auth.service.UserAccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
}
