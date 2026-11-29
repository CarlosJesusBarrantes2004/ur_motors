package com.urmotors.api.common.exception;

import org.springframework.http.HttpStatus;

public class ExpiredTokenException extends DomainException {
    
    public ExpiredTokenException(String message) {
        super(message, HttpStatus.UNAUTHORIZED);
    }
}
