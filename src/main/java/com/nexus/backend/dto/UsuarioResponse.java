package com.nexus.backend.dto;

import com.nexus.backend.entity.Rol;
import com.nexus.backend.entity.Usuario;

/** Vista pública de un usuario. Nunca incluye la contraseña ni su hash. */
public record UsuarioResponse(
        Long id,
        String nombre,
        String alias,
        String email,
        String region,
        Rol rol,
        Boolean activo,
        String run,
        String apellidos,
        java.time.LocalDate fechaNacimiento,
        String comuna,
        String direccion) {

    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getAlias(), u.getEmail(),
                u.getRegion(), u.getRol(), u.getActivo(), u.getRun(), u.getApellidos(), u.getFechaNacimiento(), u.getComuna(), u.getDireccion());
    }
}
