package com.nexus.backend.exception;

/** Token JWT inválido, expirado, revocado o reutilizado. Se traduce a HTTP 401. */
public class InvalidTokenException extends RuntimeException {
    public InvalidTokenException(String message) {
        super(message);
    }
}
