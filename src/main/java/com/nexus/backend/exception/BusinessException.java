package com.nexus.backend.exception;

import org.springframework.http.HttpStatus;

/** Violación de una regla de negocio (stock insuficiente, correo duplicado, etc.). */
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    public BusinessException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
