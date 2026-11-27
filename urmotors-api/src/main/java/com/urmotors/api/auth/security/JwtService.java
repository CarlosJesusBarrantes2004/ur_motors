package com.urmotors.api.auth.security;

import com.urmotors.api.auth.entity.RefreshToken;
import com.urmotors.api.auth.entity.UserAccount;
import com.urmotors.api.auth.exception.InvalidJwtException;
import com.urmotors.api.auth.repository.RefreshTokenRepository;
import com.urmotors.api.common.config.AppProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtService {
    private final SecretKey signinKey;
    private final AppProperties appProperties;
    private final RefreshTokenRepository refreshTokenRepository;
    private final SecurityUtils securityUtils;

    public JwtService(AppProperties appProperties, RefreshTokenRepository refreshTokenRepository, SecurityUtils securityUtils) {
        this.appProperties = appProperties;
        this.signinKey = Keys.hmacShaKeyFor(
                appProperties.security().jwt().secret().getBytes(StandardCharsets.UTF_8)
        );
        this.refreshTokenRepository = refreshTokenRepository;
        this.securityUtils = securityUtils;
    }

    public String generateAccessToken(UserAccount userAccount) {
        String jti = UUID.randomUUID().toString();
        Instant now = Instant.now();

        return Jwts.builder()
                .issuer(appProperties.security().jwt().issuer())
                .audience()
                .add(appProperties.security().jwt().audience())
                .and()
                .subject(String.valueOf(userAccount.getId()))
                .claim("email", userAccount.getEmail())
                .claim("employee_id", userAccount.getEmployee().getId())
                .claim("roles", userAccount.getRolesCodes())
                .claim("permissions", userAccount.getPermissionCodes())
                .claim("token_type", "access")
                .claim("jti", jti)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(appProperties.security().jwt().accessTokenTtl())))
                .signWith(signinKey)
                .compact();
    }

    public String generateRefreshToken(UserAccount userAccount) {
        String jti = UUID.randomUUID().toString();
        Instant now = Instant.now();
        Instant expiresAt = now.plus(appProperties.security().jwt().refreshTokenTtl());

        String refreshToken = Jwts.builder()
                .issuer(appProperties.security().jwt().issuer())
                .audience()
                .add(appProperties.security().jwt().audience())
                .and()
                .subject(String.valueOf(userAccount.getId()))
                .claim("token_type", "refresh")
                .claim("jti", jti)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(signinKey)
                .compact();

        RefreshToken entity = new RefreshToken();
        entity.setUserAccount(userAccount);
        entity.setJti(jti);
        entity.setTokenHash(securityUtils.hashToken(refreshToken));
        entity.setExpiresAt(expiresAt);

        refreshTokenRepository.save(entity);

        return refreshToken;
    }

    public Claims validateAccessToken(String token) {
        Claims claims = parseAndValidate(token);

        requireTokenType(claims, "access");

        return claims;
    }

    public Claims validateRefreshToken(String token) {
        Claims claims = parseAndValidate(token);

        requireTokenType(claims, "refresh");

        return claims;
    }

    private Claims parseAndValidate(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(signinKey)
                    .requireIssuer(appProperties.security().jwt().issuer())
                    .requireAudience(appProperties.security().jwt().audience())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException exception) {
            throw new InvalidJwtException("JWT inválido, expirado o no confiable");
        }
    }

    private void requireTokenType(Claims claims, String expectedType) {
        String tokenType = claims.get("token_type", String.class);

        if (!expectedType.equals(tokenType)) {
            throw new InvalidJwtException("Tipo de token inválido");
        }
    }
}
