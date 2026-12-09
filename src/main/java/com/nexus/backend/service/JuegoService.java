package com.nexus.backend.service;

import com.nexus.backend.dto.JuegoRequest;
import com.nexus.backend.dto.JuegoResponse;
import com.nexus.backend.entity.Juego;
import com.nexus.backend.exception.BusinessException;
import com.nexus.backend.exception.ResourceNotFoundException;
import com.nexus.backend.repository.DetallePedidoRepository;
import com.nexus.backend.repository.JuegoRepository;
import com.nexus.backend.repository.ResenaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** CRUD del catálogo de juegos con sus reglas de negocio. */
@Service
public class JuegoService {

    private final JuegoRepository juegoRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final ResenaRepository resenaRepository;

    public JuegoService(JuegoRepository juegoRepository, DetallePedidoRepository detallePedidoRepository, ResenaRepository resenaRepository) {
        this.juegoRepository = juegoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.resenaRepository = resenaRepository;
    }

    /** Lista el catálogo; admite filtro por texto en el título (q) y/o categoría exacta. */
    @Transactional(readOnly = true)
    public List<JuegoResponse> listar(String q, String categoria) {
        boolean hayQ = q != null && !q.isBlank();
        boolean hayCat = categoria != null && !categoria.isBlank() && !categoria.equalsIgnoreCase("Todas");

        List<Juego> juegos;
        if (hayQ && hayCat) {
            juegos = juegoRepository.findByTituloContainingIgnoreCaseAndCategoriaIgnoreCase(q.trim(), categoria.trim());
        } else if (hayQ) {
            juegos = juegoRepository.findByTituloContainingIgnoreCase(q.trim());
        } else if (hayCat) {
            juegos = juegoRepository.findByCategoriaIgnoreCase(categoria.trim());
        } else {
            juegos = juegoRepository.findAll();
        }
        return juegos.stream().map(JuegoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public JuegoResponse obtener(Long id) {
        return JuegoResponse.from(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<String> categorias() {
        return juegoRepository.findCategorias();
    }

    @Transactional
    public JuegoResponse crear(JuegoRequest req) {
        Juego j = new Juego();
        aplicar(j, req);
        return JuegoResponse.from(juegoRepository.save(j));
    }

    @Transactional
    public JuegoResponse actualizar(Long id, JuegoRequest req) {
        Juego j = buscar(id);
        aplicar(j, req);
        return JuegoResponse.from(juegoRepository.save(j));
    }

    /** Regla de negocio: no se puede borrar un juego que ya fue vendido (se perdería el historial). */
    @Transactional
    public void eliminar(Long id) {
        Juego j = buscar(id);
        if (detallePedidoRepository.existsByJuegoId(id)) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "No se puede eliminar '" + j.getTitulo() + "' porque tiene pedidos asociados. "
                            + "Déjalo sin stock para retirarlo de la venta.");
        }
        resenaRepository.deleteByJuegoId(id);
        juegoRepository.delete(j);
    }

    private Juego buscar(Long id) {
        return juegoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Juego no encontrado (id " + id + ")."));
    }

    private void aplicar(Juego j, JuegoRequest r) {
        j.setTitulo(r.titulo().trim());
        j.setTipoJuego(r.tipoJuego());
        j.setCategoria(r.categoria().trim());
        j.setPrecio(r.precio());
        j.setDescuento(r.descuento() == null ? 0 : r.descuento());
        j.setStock(r.stock());
        j.setImagenUrl(r.imagenUrl());
        j.setDescripcion(r.descripcion());
        if(r.codigo().trim().length()<3) throw new BusinessException(HttpStatus.BAD_REQUEST,"El código debe tener al menos 3 caracteres útiles.");
        j.setCodigo(r.codigo().trim());
        j.setStockCritico(r.stockCritico());
    }
}
