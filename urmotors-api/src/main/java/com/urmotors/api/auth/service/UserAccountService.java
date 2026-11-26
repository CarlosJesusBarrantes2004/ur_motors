package com.urmotors.api.auth.service;

import com.urmotors.api.auth.dto.ChangePasswordRequest;
import com.urmotors.api.auth.dto.CreateUserAccountRequest;
import com.urmotors.api.auth.dto.UserAccountResponse;
import com.urmotors.api.auth.entity.UserAccount;
import com.urmotors.api.auth.exception.DuplicateUserEmailException;
import com.urmotors.api.auth.exception.InvalidCredentialsException;
import com.urmotors.api.auth.mapper.UserAccountMapper;
import com.urmotors.api.auth.repository.RoleRepository;
import com.urmotors.api.auth.repository.UserAccountRepository;
import com.urmotors.api.common.exception.ResourceNotFoundException;
import com.urmotors.api.staff.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class UserAccountService {
    private final UserAccountRepository userAccountRepository;
    private final EmployeeRepository employeeRepository;
    private final RoleRepository roleRepository;
    private final UserAccountMapper userAccountMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;
    private final PasswordResetTokenService passwordResetTokenService;

    @PreAuthorize("hasAuthority('users:read')")
    public Page<UserAccountResponse> findAll(String search, Pageable pageable) {
        Page<UserAccount> userAccounts;

        if (search == null || search.isBlank()) {
            userAccounts = userAccountRepository.findAll(pageable);
        } else {
            userAccounts = userAccountRepository
                    .findByEmailContainingIgnoreCase(search, pageable);
        }

        return userAccounts.map(userAccountMapper::toResponse);
    }

    @PreAuthorize("hasAuthority('users:read')")
    public UserAccountResponse findById(Long id) {
        return userAccountRepository.findById(id)
                .map(userAccountMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    @PreAuthorize("hasAuthority('users:create')")
    @Transactional
    public UserAccountResponse create(CreateUserAccountRequest request) {
        if (userAccountRepository.existsByEmail(request.email())) {
            throw new DuplicateUserEmailException("Ya existe un usuario con este email: " + request.email());
        }

        String temporaryPassword = generateTemporaryPassword();
        String passwordHashed = passwordEncoder.encode(temporaryPassword);

        UserAccount userAccount = new UserAccount();
        userAccount.setEmployee(
                employeeRepository.getReferenceById(request.employeeId())
        );
        userAccount.setEmail(request.email());
        userAccount.setPasswordHash(passwordHashed);
        userAccount.setActive(true);
        userAccount.setMustChangePassword(true);

        request.roleIds().forEach(roleId ->
                userAccount.addRole(roleRepository.getReferenceById(roleId))
        );

        UserAccount saved = userAccountRepository.save(userAccount);

        passwordResetTokenService

        return userAccountMapper.toResponse(
                userAccountRepository.save(userAccount)
        );
    }

    private String generateTemporaryPassword() {
        SecureRandom secureRandom = new SecureRandom();

        int TEMPORARY_PASSWORD_LENGTH = 24;
        byte[] bytes = new byte[TEMPORARY_PASSWORD_LENGTH];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    @Transactional
    public void changePassword(
            ChangePasswordRequest request,
            Authentication authentication) {
        Long userId = Long.valueOf((String) authentication.getPrincipal());
        UserAccount userAccount = userAccountRepository.findById(userId)
                .orElseThrow(InvalidCredentialsException::new);

        if (passwordEncoder.matches(
                request.currentPassword(),
                userAccount.getPasswordHash()
        )) {
            throw new InvalidCredentialsException();
        }

        userAccount.setPasswordHash(
                passwordEncoder.encode(request.newPassword())
        );
        userAccount.setMustChangePassword(false);

        userAccountRepository.save(userAccount);

        authService.revokeAllSessions(userId);
    }
}
