package com.urmotors.api.common.exception;

import org.springframework.http.HttpStatus;

public class DuplicateResourceException extends DomainException {
    public DuplicateResourceException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
