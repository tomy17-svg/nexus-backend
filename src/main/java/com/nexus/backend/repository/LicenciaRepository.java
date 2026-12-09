package com.nexus.backend.repository;

import com.nexus.backend.entity.Licencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LicenciaRepository extends JpaRepository<Licencia, Long> {

    List<Licencia> findByUsuarioIdOrderByFechaEmisionDesc(Long usuarioId);

    List<Licencia> findByPedidoId(Long pedidoId);

    List<Licencia> findAllByOrderByFechaEmisionDesc();

    boolean existsByClaveActivacion(String claveActivacion);

    void deleteByPedidoId(Long pedidoId);
}
