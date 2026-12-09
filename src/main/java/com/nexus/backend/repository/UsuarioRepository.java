package com.nexus.backend.repository;

import com.nexus.backend.entity.Rol;
import com.nexus.backend.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRolAndActivoTrue(Rol rol);
}
