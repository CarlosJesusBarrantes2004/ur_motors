package com.urmotors.api.auth.exception;

public class RefreshTokenReusedException extends RuntimeException {
    public RefreshTokenReusedException() {
        super();
    }

    public RefreshTokenReusedException(String message) {
        super(message);
    }
}
