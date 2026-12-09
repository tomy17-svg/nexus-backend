package com.nexus.backend.dto;

/** Respuesta de login / registro / refresh: par de tokens y datos del usuario. */
public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UsuarioResponse usuario) {
}
