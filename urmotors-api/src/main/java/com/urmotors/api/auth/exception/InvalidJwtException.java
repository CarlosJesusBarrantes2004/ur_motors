package com.urmotors.api.auth.exception;

import com.urmotors.api.common.exception.DomainException;
import org.springframework.http.HttpStatus;

public class InvalidJwtException extends DomainException {
    public InvalidJwtException() {
        super("Token inválido o expirado", HttpStatus.UNAUTHORIZED);
    }
}
