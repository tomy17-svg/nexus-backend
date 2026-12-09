package com.nexus.backend.repository;

import com.nexus.backend.entity.Resena;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface ResenaRepository extends JpaRepository<Resena, Long> {
    List<Resena> findByJuegoIdOrderByFechaActualizacionDesc(Long juegoId);
    Optional<Resena> findByJuegoIdAndUsuarioId(Long juegoId, Long usuarioId);
    @Query("select r.juego.id, count(r.id), avg(r.puntuacion) from Resena r group by r.juego.id")
    List<Object[]> resumirPorJuego();
    void deleteByJuegoId(Long juegoId);
}
