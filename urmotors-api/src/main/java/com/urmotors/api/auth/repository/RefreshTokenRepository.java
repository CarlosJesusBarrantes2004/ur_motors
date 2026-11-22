package com.urmotors.api.auth.repository;

import com.urmotors.api.auth.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    List<RefreshToken> findByUserAccountId(Long userAccountId);

    Optional<RefreshToken> findByJtiAndRevokedFalse(String jti);

    Optional<RefreshToken> findByTokenHashAndRevokedFalse(String tokenHash);

    void deleteByUserAccountId(Long userAccountId);
}
