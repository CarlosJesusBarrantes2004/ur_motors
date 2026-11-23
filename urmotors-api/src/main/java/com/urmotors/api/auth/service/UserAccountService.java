package com.urmotors.api.auth.service;

import com.urmotors.api.auth.dto.ChangePasswordRequest;
import com.urmotors.api.auth.dto.UserAccountRequest;
import com.urmotors.api.auth.dto.UserAccountResponse;
import com.urmotors.api.auth.entity.UserAccount;
import com.urmotors.api.auth.exception.DuplicateUserEmailException;
import com.urmotors.api.auth.exception.InvalidCredentialsException;
import com.urmotors.api.auth.mapper.UserAccountMapper;
import com.urmotors.api.auth.repository.RoleRepository;
import com.urmotors.api.auth.repository.UserAccountRepository;
import com.urmotors.api.staff.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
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

    @PreAuthorize("hasAuthority('users:create')")
    @Transactional
    public UserAccountResponse create(UserAccountRequest request) {
        if (userAccountRepository.existsByEmail(request.email())) {
            throw new DuplicateUserEmailException("Ya existe un usuario con este email: " + request.email());
        }

        String temporaryPassword = generateTemporaryPassword();

        UserAccount userAccount = new UserAccount();
        userAccount.setEmployee(employeeRepository.getReferenceById(request.employeeId()));
        userAccount.setEmail(request.email());
        userAccount.setPasswordHash(temporaryPassword);
        userAccount.setActive(true);
        userAccount.setMustChangePassword(true);

        request.roleIds().forEach(roleId ->
                userAccount.addRole(roleRepository.getReferenceById(roleId))
        );

        UserAccount userSaved = userAccountRepository.save(userAccount);

        return userAccountMapper.toResponse(userAccount);
    }

    private String generateTemporaryPassword() {
        SecureRandom secureRandom = new SecureRandom();

        int TEMPORARY_PASSWORD_LENGTH = 24;
        byte[] bytes = new byte[TEMPORARY_PASSWORD_LENGTH];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding().encodeToString(bytes);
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
