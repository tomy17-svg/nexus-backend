package com.nexus.backend.dto;

import com.nexus.backend.entity.Resena;
import java.time.LocalDateTime;

public record ResenaResponse(
        Long id, Long usuarioId, String autor, Integer puntuacion,
        String titulo, String comentario, LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion, boolean compraVerificada) {

    public static ResenaResponse from(Resena r, boolean compraVerificada) {
        String alias = r.getUsuario().getAlias();
        String nombre = alias != null && !alias.isBlank() ? alias : r.getUsuario().getNombre();
        return new ResenaResponse(r.getId(), r.getUsuario().getId(), nombre, r.getPuntuacion(),
                r.getTitulo(), r.getComentario(), r.getFechaCreacion(), r.getFechaActualizacion(), compraVerificada);
    }
}
