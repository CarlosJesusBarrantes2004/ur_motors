package com.urmotors.api.common.exception;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final String TIMESTAMP = "timestamp";

    @ExceptionHandler(DomainException.class)
    public ProblemDetail handleDomainException(DomainException ex) {
        return buildProblemDetail(
                ex.getStatus(),
                ex.getMessage(),
                "Error de negocio"
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(
            MethodArgumentNotValidException ex
    ) {
        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.put(
                                error.getField(),
                                error.getDefaultMessage()
                        )
                );

        ProblemDetail problem = buildProblemDetail(
                HttpStatus.BAD_REQUEST,
                "La solicitud contiene datos inválidos",
                "Validación fallida"
        );

        problem.setProperty("errors", errors);

        return problem;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(
            ConstraintViolationException ex
    ) {
        Map<String, String> errors = new HashMap<>();

        ex.getConstraintViolations()
                .forEach(violation ->
                        errors.put(
                                violation.getPropertyPath().toString(),
                                violation.getMessage()
                        ));

        ProblemDetail problem = buildProblemDetail(
                HttpStatus.BAD_REQUEST,
                "La solicitud contiene parámetros inválidos",
                "Validación fallida"
        );

        problem.setProperty("errors", errors);

        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadableMessage(
            HttpMessageNotReadableException ex
    ) {
        return buildProblemDetail(
                HttpStatus.BAD_REQUEST,
                "El cuerpo de la solicitud no es válido",
                "Solicitud inválida"
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(
            MethodArgumentTypeMismatchException ex
    ) {
        return buildProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Uno de los parámetros de la ruta o consulta no es válido",
                "Solicitud inválida"
        );
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthentication(
            AuthenticationException ex
    ) {
        return buildProblemDetail(
                HttpStatus.UNAUTHORIZED,
                "No estás autenticado o tus credenciales no son válidas",
                "No autenticado"
        );
    }

    @ExceptionHandler(AuthenticationCredentialsNotFoundException.class)
    public ProblemDetail handleMissingCredentials(
            AuthenticationCredentialsNotFoundException ex
    ) {
        return buildProblemDetail(
                HttpStatus.UNAUTHORIZED,
                "Se requiere autenticación para acceder a este recurso",
                "No autenticado"
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(
            AccessDeniedException ex
    ) {
        return buildProblemDetail(
                HttpStatus.FORBIDDEN,
                "No tienes permisos para realizar esta acción",
                "Acceso denegado"
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(
            DataIntegrityViolationException ex
    ) {
        log.warn("Violación de integridad de datos", ex);

        return buildProblemDetail(
                HttpStatus.CONFLICT,
                "La operación viola una restricción de datos",
                "Conflicto de datos"
        );
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(
            Exception ex
    ) {
        log.error("Error inesperado", ex);

        return buildProblemDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrió un error inesperado. Intenta nuevamente más tarde",
                "Error interno"
        );
    }

    private ProblemDetail buildProblemDetail(
            HttpStatus status,
            String detail,
            String title
    ) {
        ProblemDetail problem = ProblemDetail
                .forStatusAndDetail(status, detail);

        problem.setTitle(title);
        problem.setType(URI.create("about:blank"));
        problem.setProperty(TIMESTAMP, Instant.now());

        return problem;
    }
}
