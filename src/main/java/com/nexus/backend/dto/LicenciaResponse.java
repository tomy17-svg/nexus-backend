package com.nexus.backend.dto;

import com.nexus.backend.entity.Licencia;

import java.time.LocalDateTime;

public record LicenciaResponse(
        Long id,
        String juegoTitulo,
        String claveActivacion,
        String cliente,
        Long pedidoId,
        LocalDateTime fechaEmision) {

    /** Debe llamarse dentro de una transacción (accede a la relación perezosa del pedido). */
    public static LicenciaResponse from(Licencia l) {
        Long pedidoId = l.getPedido() == null ? null : l.getPedido().getId();
        return new LicenciaResponse(l.getId(), l.getJuegoTitulo(), l.getClaveActivacion(),
                l.getCliente(), pedidoId, l.getFechaEmision());
    }
}
