package com.nexus.backend.repository;

import com.nexus.backend.entity.Pedido;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @EntityGraph(attributePaths = {"detalles", "usuario"})
    List<Pedido> findByUsuarioIdOrderByFechaPedidoDesc(Long usuarioId);

    @EntityGraph(attributePaths = {"detalles", "usuario"})
    List<Pedido> findAllByOrderByFechaPedidoDesc();

    @EntityGraph(attributePaths = {"detalles", "usuario"})
    Optional<Pedido> findWithDetallesById(Long id);

    boolean existsByUsuarioId(Long usuarioId);
}
