package com.urmotors.api.auth.exception;

public class InvalidResetTokenException extends RuntimeException {
    public InvalidResetTokenException() {
        super();
    }

    public InvalidResetTokenException(String message) {
        super(message);
    }
}
