package com.urmotors.api.auth.service;

import com.urmotors.api.auth.dto.LoginRequest;
import com.urmotors.api.auth.dto.TokenResponse;
import com.urmotors.api.auth.entity.UserAccount;
import com.urmotors.api.auth.exception.InvalidCredentialsException;
import com.urmotors.api.auth.repository.UserAccountRepository;
import com.urmotors.api.auth.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public TokenResponse login(LoginRequest request) {
        UserAccount userAccount = userAccountRepository.findByEmail(request.email())
                .orElseThrow(InvalidCredentialsException::new);

        if (!userAccount.isActive()) {
            throw new InvalidCredentialsException();
        }

        if (!passwordEncoder.matches(request.password(), userAccount.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        return new TokenResponse(
                jwtService.generateAccessToken(userAccount),
                jwtService.generateRefreshToken(userAccount),
                "Bearer"
        );
    }
}
