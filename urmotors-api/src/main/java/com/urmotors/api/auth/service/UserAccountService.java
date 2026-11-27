package com.urmotors.api.auth.service;

import com.urmotors.api.auth.dto.ChangePasswordRequest;
import com.urmotors.api.auth.dto.CreateUserAccountRequest;
import com.urmotors.api.auth.dto.UpdateUserRolesRequest;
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
    public Page<UserAccountResponse> findAll(
            String search,
            Pageable pageable
    ) {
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
            throw new DuplicateUserEmailException(
                    "Ya existe un usuario con este email: " + request.email()
            );
        }

        UserAccount userAccount = new UserAccount();
        userAccount.setEmployee(
                employeeRepository.getReferenceById(request.employeeId())
        );
        userAccount.setEmail(request.email());
        userAccount.setPasswordHash(null);
        userAccount.setActive(true);
        userAccount.setMustChangePassword(true);

        request.roleIds().forEach(roleId ->
                userAccount.addRole(roleRepository.getReferenceById(roleId))
        );

        UserAccount saved = userAccountRepository.save(userAccount);

        passwordResetTokenService.createAndSendResetLink(saved);

        return userAccountMapper.toResponse(saved);
    }

    @PreAuthorize("hasAuthority('users:update')")
    @Transactional
    public UserAccountResponse updateRoles(
            Long id, UpdateUserRolesRequest request
    ) {
        UserAccount userAccount = userAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        userAccount.getRoles().clear();

        request.roleIds().forEach(roleId ->
                userAccount.addRole(roleRepository.getReferenceById(roleId))
        );

        return userAccountMapper.toResponse(userAccountRepository.save(userAccount));
    }

    @PreAuthorize("hasAuthority('users:update')")
    @Transactional
    public void changeStatus(Long id, boolean active) {
        UserAccount userAccount = userAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        userAccount.setActive(active);

        userAccountRepository.save(userAccount);
    }

    @Transactional
    public void changePassword(
            ChangePasswordRequest request,
            Authentication authentication
    ) {
        Long userId = Long.valueOf((String) authentication.getPrincipal());

        UserAccount userAccount = userAccountRepository.findById(userId)
                .orElseThrow(InvalidCredentialsException::new);

        if (userAccount.getPasswordHash() == null) {
            throw new InvalidCredentialsException();
        }

        boolean currentPasswordMatches = passwordEncoder.matches(
                request.currentPassword(),
                request.newPassword()
        );

        if (!currentPasswordMatches) {
            throw new InvalidCredentialsException();
        }

        userAccount.setPasswordHash(
                passwordEncoder.encode(request.newPassword())
        );
        userAccount.setMustChangePassword(false);

        userAccountRepository.save(userAccount);

        authService.revokeAllSessions(userId);
    }

    @PreAuthorize("hasAuthority('users:reset-password')")
    @Transactional
    public void sendPasswordResetLink(Long id) {
        UserAccount userAccount = userAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        userAccount.setMustChangePassword(true);

        passwordResetTokenService.createAndSendResetLink(userAccount);
    }
}
