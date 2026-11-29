package com.urmotors.api.auth.exception;

import com.urmotors.api.common.exception.DomainException;
import org.springframework.http.HttpStatus;

public class RefreshTokenReusedException extends DomainException {
    public RefreshTokenReusedException() {
        super("El refresh token ya fue utilizado", HttpStatus.UNAUTHORIZED);
    }
}
