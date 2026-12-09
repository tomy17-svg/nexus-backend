package com.nexus.backend.dto;

import com.nexus.backend.entity.Juego;

import java.math.BigDecimal;

public record JuegoResponse(
        Long id,
        String titulo,
        String tipoJuego,
        String categoria,
        BigDecimal precio,
        Integer descuento,
        BigDecimal precioFinal,
        Integer stock,
        String imagenUrl,
        String descripcion, String codigo, @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.ALWAYS) Integer stockCritico) {

    public static JuegoResponse from(Juego j) {
        return new JuegoResponse(j.getId(), j.getTitulo(), j.getTipoJuego(), j.getCategoria(),
                j.getPrecio(), j.getDescuento() == null ? 0 : j.getDescuento(), j.precioFinal(),
                j.getStock() == null ? 0 : j.getStock(), j.getImagenUrl(), j.getDescripcion(), j.getCodigo(), j.getStockCritico());
    }
}
