package com.urmotors.api.auth.security;

import com.urmotors.api.auth.entity.UserAccount;
import com.urmotors.api.auth.exception.InvalidJwtException;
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
    private final JwtProperties properties;

    public JwtService(JwtProperties properties) {
        this.properties = properties;
        this.signinKey = Keys.hmacShaKeyFor(
                properties.secret().getBytes(StandardCharsets.UTF_8)
        );
    }

    public String generateAccessToken(UserAccount userAccount) {
        Instant now = Instant.now();

        return Jwts.builder()
                .issuer(properties.issuer())
                .audience()
                .add(properties.audience())
                .and()
                .subject(String.valueOf(userAccount.getId()))
                .claim("email", userAccount.getEmail())
                .claim("employee_id", userAccount.getEmployee().getId())
                .claim("roles", userAccount.getRolesCodes())
                .claim("permissions", userAccount.getPermissionCodes())
                .claim("token_type", "access")
                .claim("jti", UUID.randomUUID().toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(properties.accessTokenTtl())))
                .signWith(signinKey)
                .compact();
    }

    public String generateRefreshToken(UserAccount userAccount) {
        Instant now = Instant.now();

        return Jwts.builder()
                .issuer(properties.issuer())
                .audience()
                .add(properties.audience())
                .and()
                .subject(String.valueOf(userAccount.getId()))
                .claim("token_type", "refresh")
                .claim("jti", UUID.randomUUID().toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(properties.refreshTokenTtl())))
                .signWith(signinKey)
                .compact();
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
                    .requireIssuer(properties.issuer())
                    .requireAudience(properties.audience())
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
