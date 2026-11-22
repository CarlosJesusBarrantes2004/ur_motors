package com.urmotors.api.auth.service;

import com.urmotors.api.auth.dto.UserAccountRequest;
import com.urmotors.api.auth.dto.UserAccountResponse;
import com.urmotors.api.auth.entity.UserAccount;
import com.urmotors.api.auth.exception.DuplicateUserEmailException;
import com.urmotors.api.auth.mapper.UserAccountMapper;
import com.urmotors.api.auth.repository.RoleRepository;
import com.urmotors.api.auth.repository.UserAccountRepository;
import com.urmotors.api.auth.security.PasswordConfig;
import com.urmotors.api.staff.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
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
    private final PasswordConfig passwordConfig;
    private final UserAccountMapper userAccountMapper;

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
}
