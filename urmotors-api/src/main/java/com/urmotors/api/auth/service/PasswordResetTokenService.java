package com.urmotors.api.auth.service;

import com.urmotors.api.auth.entity.PasswordResetToken;
import com.urmotors.api.auth.entity.UserAccount;
import com.urmotors.api.auth.repository.PasswordResetTokenRepository;
import com.urmotors.api.auth.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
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

    @Transactional
    public void createAndSendResetLink(UserAccount userAccount) {
        String token = genearteSecureToken();
        String tokenHash = securityUtils.hashToken(token);

        PasswordResetToken entity = new PasswordResetToken();
        entity.setUserAccount(userAccount);
        entity.setTokenHash(tokenHash);
        entity.setExpiresAt(Instant.now().plus(TOKEN_TTL));

        passwordResetTokenRepository.save(entity);

        String resetUrl = "https://urmotors.app/reset-password?token=" + token;

        emailService.sendPasswordSetupEmail(
                userAccount.getEmail(), resetUrl
        );
    }

    private String genearteSecureToken() {
        SecureRandom secureRandom = new SecureRandom();

        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding().encodeToString(bytes);
    }
}
