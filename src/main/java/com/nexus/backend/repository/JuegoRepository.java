package com.nexus.backend.repository;

import com.nexus.backend.entity.Juego;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface JuegoRepository extends JpaRepository<Juego, Long> {

    boolean existsByTituloIgnoreCase(String titulo);

    List<Juego> findByTituloContainingIgnoreCase(String titulo);

    List<Juego> findByCategoriaIgnoreCase(String categoria);

    List<Juego> findByTituloContainingIgnoreCaseAndCategoriaIgnoreCase(String titulo, String categoria);

    /** Bloqueo pesimista: evita vender más unidades de las disponibles con compras simultáneas. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select j from Juego j where j.id = :id")
    Optional<Juego> findByIdForUpdate(@Param("id") Long id);

    @Query("select distinct j.categoria from Juego j where j.categoria is not null order by j.categoria")
    List<String> findCategorias();
}
