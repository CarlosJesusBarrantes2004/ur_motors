package com.urmotors.api.auth.service;

import com.urmotors.api.auth.dto.CompletePasswordResetRequest;
import com.urmotors.api.auth.entity.PasswordResetToken;
import com.urmotors.api.auth.entity.UserAccount;
import com.urmotors.api.auth.exception.InvalidResetTokenException;
import com.urmotors.api.auth.repository.PasswordResetTokenRepository;
import com.urmotors.api.auth.repository.UserAccountRepository;
import com.urmotors.api.auth.security.SecurityUtils;
import com.urmotors.api.common.config.AppProperties;
import com.urmotors.api.common.exception.ExpiredTokenException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class PasswordResetTokenService {
    private static final Duration TOKEN_TTL = Duration.ofMinutes(30);

    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;
    private final SecurityUtils securityUtils;
    private final AppProperties appProperties;
    private final PasswordEncoder passwordEncoder;
    private final UserAccountRepository userAccountRepository;
    private final AuthService authService;

    @Transactional
    public void createAndSendResetLink(UserAccount userAccount) {
        invalidatePreviousTokens(userAccount);

        String token = generateSecureToken();
        String tokenHash = securityUtils.hashToken(token);

        PasswordResetToken entity = new PasswordResetToken();
        entity.setUserAccount(userAccount);
        entity.setTokenHash(tokenHash);
        entity.setExpiresAt(Instant.now().plus(TOKEN_TTL));

        passwordResetTokenRepository.save(entity);

        String resetUrl = buildResetUrl(token);

        emailService.sendPasswordResetEmail(
                userAccount.getEmail(),
                resetUrl
        );
    }

    @Transactional
    public void completePasswordReset(CompletePasswordResetRequest request) {
        String tokenHash = securityUtils.hashToken(request.token());

        PasswordResetToken resetToken = passwordResetTokenRepository
                .findByTokenHashAndUsedFalse(tokenHash)
                .orElseThrow(InvalidResetTokenException::new);

        if (resetToken.getExpiresAt().isBefore(Instant.now())) {
            throw new ExpiredTokenException("Password Reset Token ha expirado");
        }

        UserAccount userAccount = resetToken.getUserAccount();

        userAccount.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userAccount.setMustChangePassword(false);

        resetToken.setUsed(true);

        userAccountRepository.save(userAccount);
        passwordResetTokenRepository.save(resetToken);

        authService.revokeAllSessions(userAccount.getId());
    }

    private void invalidatePreviousTokens(UserAccount userAccount) {
        passwordResetTokenRepository.invalidateActiveTokens(
                userAccount.getId(),
                Instant.now()
        );
    }

    private String generateSecureToken() {
        SecureRandom secureRandom = new SecureRandom();

        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding().encodeToString(bytes);
    }

    private String buildResetUrl(String token) {
        return appProperties.mail().frontendBaseUrl()
                + "/reset-password?token="
                + token;
    }
}
