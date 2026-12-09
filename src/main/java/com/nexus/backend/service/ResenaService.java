package com.nexus.backend.service;

import com.nexus.backend.dto.ResenaRequest;
import com.nexus.backend.dto.ResenaResponse;
import com.nexus.backend.dto.ResenaResumenResponse;
import com.nexus.backend.entity.Juego;
import com.nexus.backend.entity.Resena;
import com.nexus.backend.entity.Usuario;
import com.nexus.backend.exception.ResourceNotFoundException;
import com.nexus.backend.repository.DetallePedidoRepository;
import com.nexus.backend.repository.JuegoRepository;
import com.nexus.backend.repository.ResenaRepository;
import com.nexus.backend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ResenaService {
    private final ResenaRepository resenas;
    private final JuegoRepository juegos;
    private final UsuarioRepository usuarios;
    private final DetallePedidoRepository detalles;

    public ResenaService(ResenaRepository resenas, JuegoRepository juegos, UsuarioRepository usuarios,
                         DetallePedidoRepository detalles) {
        this.resenas = resenas;
        this.juegos = juegos;
        this.usuarios = usuarios;
        this.detalles = detalles;
    }

    private Juego juego(Long id) {
        return juegos.findById(id).orElseThrow(() -> new ResourceNotFoundException("Juego no encontrado."));
    }

    private Usuario autor(String email) {
        return usuarios.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado."));
    }

    @Transactional(readOnly = true)
    public List<ResenaResponse> listar(Long juegoId) {
        juego(juegoId);
        return resenas.findByJuegoIdOrderByFechaActualizacionDesc(juegoId).stream()
                .map(r -> ResenaResponse.from(r,
                        detalles.existsCompraCompletada(juegoId, r.getUsuario().getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<Long, ResenaResumenResponse> resumen() {
        Map<Long, ResenaResumenResponse> resultado = new LinkedHashMap<>();
        for (Object[] fila : resenas.resumirPorJuego()) {
            long id = ((Number) fila[0]).longValue();
            long cantidad = ((Number) fila[1]).longValue();
            double promedio = Math.round(((Number) fila[2]).doubleValue() * 10.0) / 10.0;
            resultado.put(id, new ResenaResumenResponse(cantidad, promedio));
        }
        return resultado;
    }

    /** Crea o actualiza la propia reseña; nunca acepta el usuario desde el cuerpo JSON. */
    @Transactional
    public ResenaResponse guardarMia(Long juegoId, String email, ResenaRequest req) {
        Juego juego = juego(juegoId);
        Usuario autor = autor(email);
        Resena resena = resenas.findByJuegoIdAndUsuarioId(juegoId, autor.getId()).orElseGet(() -> {
            Resena nueva = new Resena();
            nueva.setJuego(juego);
            nueva.setUsuario(autor);
            return nueva;
        });
        resena.setPuntuacion(req.puntuacion());
        resena.setTitulo(req.titulo().trim());
        resena.setComentario(req.comentario().trim());
        Resena guardada = resenas.saveAndFlush(resena);
        return ResenaResponse.from(guardada, detalles.existsCompraCompletada(juegoId, autor.getId()));
    }

    @Transactional
    public void eliminarMia(Long juegoId, String email) {
        Usuario autor = autor(email);
        Resena r = resenas.findByJuegoIdAndUsuarioId(juegoId, autor.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No tienes una reseña para este juego."));
        resenas.delete(r);
    }
}
