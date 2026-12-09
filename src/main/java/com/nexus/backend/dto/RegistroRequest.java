package com.nexus.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos para crear una cuenta. El rol NO viene del cliente: todo registro público es CLIENTE. */
public record RegistroRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
        String nombre,

        @Size(max = 50, message = "El alias no puede superar los 50 caracteres")
        String alias,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 100, message = "El correo no puede superar los 100 caracteres")
        String email,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 4, max = 10, message = "La contraseña debe tener entre 4 y 10 caracteres")
        String password,

        @Size(max = 100, message = "La región no puede superar los 100 caracteres")
        String region,
        String run,
        String apellidos,
        java.time.LocalDate fechaNacimiento,
        String comuna,
        String direccion, com.nexus.backend.entity.Rol rol) {
}
