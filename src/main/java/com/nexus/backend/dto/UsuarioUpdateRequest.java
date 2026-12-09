package com.nexus.backend.dto;

import com.nexus.backend.entity.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Actualización de un usuario por parte de un administrador. */
public record UsuarioUpdateRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
        String nombre,

        @Size(max = 50, message = "El alias no puede superar los 50 caracteres")
        String alias,

        @Size(max = 100, message = "La región no puede superar los 100 caracteres")
        String region,

        @NotNull(message = "El rol es obligatorio")
        Rol rol,

        @NotNull(message = "El estado (activo) es obligatorio")
        Boolean activo,
        String run,
        String apellidos,
        java.time.LocalDate fechaNacimiento,
        String comuna,
        String direccion,
        @NotBlank(message="El correo es obligatorio") @jakarta.validation.constraints.Email @Size(max=100) String email) {
}
