package com.urmotors.api.auth.exception;

import com.urmotors.api.common.exception.DomainException;
import org.springframework.http.HttpStatus;

public class UnauthorizedException extends DomainException {
    public UnauthorizedException(String message) {
        super(message, HttpStatus.UNAUTHORIZED);
    }
}
