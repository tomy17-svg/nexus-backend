package com.nexus.backend.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record JuegoRequest(
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 100, message = "El título no puede superar los 100 caracteres")
        String titulo,

        @Size(max = 50, message = "El tipo de juego no puede superar los 50 caracteres")
        String tipoJuego,

        @NotBlank(message = "La categoría es obligatoria")
        @Size(max = 80, message = "La categoría no puede superar los 80 caracteres")
        String categoria,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.0", inclusive = true, message = "El precio no puede ser negativo")
        @Digits(integer = 36, fraction = 2, message = "El precio excede la precisión monetaria de Oracle (38 dígitos en total, 2 decimales)")
        BigDecimal precio,

        @Min(value = 0, message = "El descuento mínimo es 0")
        @Max(value = 100, message = "El descuento máximo es 100")
        Integer descuento,

        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo")
        Integer stock,

        @Size(max = 255, message = "La URL de la imagen no puede superar los 255 caracteres")
        String imagenUrl,

        @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
        String descripcion,
        @NotBlank @Size(min=3) String codigo,
        @Min(0) Integer stockCritico) {
}
