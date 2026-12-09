package com.nexus.backend.dto;

import java.time.Instant;
import java.util.Map;

/** Formato único de error de la API. */
public record ApiError(
        String timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> details) {

    public static ApiError of(int status, String error, String message, String path, Map<String, String> details) {
        return new ApiError(Instant.now().toString(), status, error, message, path, details);
    }
}
