package com.nexus.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        @jakarta.validation.constraints.Size(max=100)
        @jakarta.validation.constraints.Pattern(regexp="(?i)[^\\s@]+@(?:duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)", message="Dominio de correo no permitido")
        String email,

        @NotBlank(message = "La contraseña es obligatoria")
        @jakarta.validation.constraints.Size(min=4,max=10)
        String password) {
}
