package com.nexus.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Solicitud de compra. El cliente envía solo QUÉ quiere comprar (juegoId y cantidad):
 * los precios y el total los calcula el servidor, nunca se confía en valores del navegador.
 */
public record PedidoRequest(
        @NotBlank(message = "El nombre del cliente es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String nombreCliente,

        @NotBlank(message = "El método de pago es obligatorio")
        String metodoPago,

        String tipoTarjeta,

        @Size(max = 400, message = "La dirección no puede superar los 400 caracteres")
        String direccionEnvio,

        @NotEmpty(message = "El pedido debe tener al menos un producto")
        @Valid
        List<ItemPedido> items) {

    public record ItemPedido(
            @NotNull(message = "El id del juego es obligatorio")
            Long juegoId,

            @NotNull(message = "La cantidad es obligatoria")
            @Min(value = 1, message = "La cantidad mínima es 1")
            @Max(value = 10, message = "La cantidad máxima por juego es 10")
            Integer cantidad) {
    }
}
