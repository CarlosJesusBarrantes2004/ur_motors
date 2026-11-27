package com.urmotors.api.auth.repository;

import com.urmotors.api.auth.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    @Modifying
    @Query("""
            UPDATE PasswordResetToken t
            SET t.used = true
            WHERE t.userAccount.id = :userAccountId
            AND t.used = false
            AND t.expiresAt > :now
            """)
    void invalidateActiveTokens(
            @Param("userAccountId") Long userAccountId,
            @Param("now") Instant now
    );

    Optional<PasswordResetToken> findByTokenHashAndUsedFalse(String tokenHash);
}
