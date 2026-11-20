package com.urmotors.api.auth.mapper;

import com.urmotors.api.auth.security.CurrentUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserMapper {
    public CurrentUser from(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();

        return new CurrentUser(
                jwt.getSubject(),
                jwt.getClaimAsString("email"),

        );
    }
}
