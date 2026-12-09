package com.nexus.backend.repository;

import com.nexus.backend.entity.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {

    boolean existsByJuegoId(Long juegoId);

    @Query("select case when count(d) > 0 then true else false end from DetallePedido d " +
           "where d.juego.id = :juegoId and d.pedido.usuario.id = :usuarioId " +
           "and d.pedido.estado = 'COMPLETADO'")
    boolean existsCompraCompletada(@Param("juegoId") Long juegoId, @Param("usuarioId") Long usuarioId);
}
