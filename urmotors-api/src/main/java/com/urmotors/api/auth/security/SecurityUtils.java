package com.urmotors.api.auth.security;

import com.urmotors.api.auth.exception.UnauthorizedException;
import com.urmotors.api.auth.mapper.CurrentUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SecurityUtils {
    private final CurrentUserMapper currentUserMapper;

    public CurrentUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Usuario no autenticado");
        }

        return currentUserMapper.from(authentication);
    }
}
