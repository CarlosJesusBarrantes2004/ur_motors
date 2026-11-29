package com.urmotors.api.auth.exception;

import com.urmotors.api.common.exception.DomainException;
import org.springframework.http.HttpStatus;

public class InvalidResetTokenException extends DomainException {
    public InvalidResetTokenException() {
        super("El enlace de restablecimiento de contraseña no es válido", HttpStatus.BAD_REQUEST);
    }
}
