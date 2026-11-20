package com.urmotors.api.auth.security;

import com.urmotors.api.auth.entity.UserAccount;
import com.urmotors.api.auth.exception.InvalidJwtException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtService {
    private final SecretKey signinKey;
    private final Duration accessTokenTtl;
    private final Duration refreshTokentl;

    public JwtService(
            @Value("${app.security.jwt.secret}") String secret,
            @Value("${app.security.jwt.access-token-ttl}") Duration accessTokenTtl,
            @Value("${app.security.jwt.refresh-token-ttl}") Duration refreshTokenTtl
    ) {
        this.signinKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenTtl = accessTokenTtl;
        this.refreshTokentl = refreshTokenTtl;
    }

    public String generateAccessToken(UserAccount userAccount) {
        Instant now = Instant.now();

        return Jwts.builder()
                .subject(String.valueOf(userAccount.getId()))
                .claim("email", userAccount.getEmail())
                .claim("employee_id", userAccount.getEmployee().getId())
                .claim("roles", userAccount.getRolesCodes())
                .claim("permissions", userAccount.getPermissionCodes())
                .claim("token_type", "access")
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(accessTokenTtl)))
                .signWith(signinKey)
                .compact();
    }

    public String generateRefreshToken(UserAccount userAccount) {
        Instant now = Instant.now();

        return Jwts.builder()
                .subject(String.valueOf(userAccount.getId()))
                .claim("token_type", "refresh")
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(refreshTokentl)))
                .signWith(signinKey)
                .compact();
    }

    public Claims validateAccessToken(String token) {
        Claims claims = parse(token);

        if (!"access".equals(claims.get("token_type", String.class))) {
            throw new InvalidJwtException("Token no es un access token");
        }

        return claims;
    }

    public Claims validateRefreshToken(String token) {
        Claims claims = parse(token);

        if (!"refresh".equals(claims.get("token_type", String.class))) {
            throw new InvalidJwtException("Token no es un refresh token");
        }

        return claims;
    }

    private Claims parse(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(signinKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException exception) {
            throw new InvalidJwtException("JWT inválido o expirado");
        }
    }
}
