package com.urmotors.api.auth.service;

import com.urmotors.api.auth.dto.ForgotPasswordRequest;
import com.urmotors.api.auth.dto.LoginRequest;
import com.urmotors.api.auth.dto.RefreshTokenRequest;
import com.urmotors.api.auth.dto.TokenResponse;
import com.urmotors.api.auth.entity.RefreshToken;
import com.urmotors.api.auth.entity.UserAccount;
import com.urmotors.api.auth.exception.InvalidCredentialsException;
import com.urmotors.api.auth.exception.RefreshTokenReusedException;
import com.urmotors.api.auth.exception.UnauthorizedException;
import com.urmotors.api.auth.repository.RefreshTokenRepository;
import com.urmotors.api.auth.repository.UserAccountRepository;
import com.urmotors.api.auth.security.JwtService;
import com.urmotors.api.auth.security.SecurityUtils;
import com.urmotors.api.common.exception.ExpiredTokenException;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserAccountRepository userAccountRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final SecurityUtils securityUtils;
    private final PasswordResetTokenService passwordResetTokenService;

    public TokenResponse login(LoginRequest request) {
        UserAccount userAccount = userAccountRepository.findByEmail(request.email())
                .orElseThrow(InvalidCredentialsException::new);

        if (!userAccount.isActive() || userAccount.getPasswordHash() == null) {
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

    @Transactional
    public TokenResponse refresh(RefreshTokenRequest request) {
        String refreshToken = request.refreshToken();
        Claims claims = jwtService.validateRefreshToken(refreshToken);

        String jti = claims.getId();
        String tokenHash = securityUtils.hashToken(refreshToken);

        RefreshToken storedToken = refreshTokenRepository
                .findByJtiAndRevokedFalse(jti)
                .orElseThrow(RefreshTokenReusedException::new);

        if (!storedToken.getTokenHash().equals(tokenHash)) {
            revokeFamily(storedToken);
            throw new RefreshTokenReusedException();
        }

        if (storedToken.isExpired()) {
            throw new ExpiredTokenException("Refresh token expirado");
        }

        UserAccount userAccount = storedToken.getUserAccount();

        if (!userAccount.isActive()) {
            throw new UnauthorizedException("Usuario inactivo");
        }

        String newAccessToken = jwtService.generateAccessToken(userAccount);
        String newRefreskToken = jwtService.generateRefreshToken(userAccount);
        String newJti = extractJti(newRefreskToken);

        storedToken.revoke(newJti);

        return new TokenResponse(
                newAccessToken,
                newRefreskToken,
                "Bearer"
        );
    }

    @Transactional
    public void logout(RefreshTokenRequest refreshTokenRequest) {
        Claims claims = jwtService.validateRefreshToken(refreshTokenRequest.refreshToken());

        refreshTokenRepository.findByJtiAndRevokedFalse(claims.getId())
                .ifPresent(refreshToken -> refreshToken.revoke(null));
    }

    @Transactional
    public void requestPasswordReset(
            ForgotPasswordRequest request
    ) {
        userAccountRepository.findByEmail(request.email())
                .ifPresent(passwordResetTokenService::createAndSendResetLink);
    }

    @Transactional
    public void revokeAllSessions(Long userId) {
        refreshTokenRepository.findByUserAccountId(userId)
                .forEach(refreshToken -> {
                    if (!refreshToken.isRevoked()) {
                        refreshToken.revoke(null);
                    }
                });
    }

    private String extractJti(String newRefreskToken) {
        Claims claims = jwtService.validateRefreshToken(newRefreskToken);
        return claims.getId();
    }

    private void revokeFamily(RefreshToken reusedToken) {
        refreshTokenRepository.findByUserAccountId(reusedToken.getUserAccount().getId())
                .forEach(refreshToken -> {
                    if (!refreshToken.isRevoked()) {
                        refreshToken.revoke(null);
                    }
                });
    }
}
