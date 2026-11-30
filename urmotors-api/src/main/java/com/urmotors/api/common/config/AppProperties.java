package com.urmotors.api.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        Security security,
        Mail mail
) {
    public record Security(
            Jwt jwt
    ) {
    }

    public record Jwt(
            String issuer,
            String audience,
            String secret,
            Duration accessTokenTtl,
            Duration refreshTokenTtl
    ) {
    }

    public record Mail(
            String from,
            String frontendBaseUrl
    ) {
    }
}
