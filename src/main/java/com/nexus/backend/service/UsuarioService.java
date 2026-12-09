package com.nexus.backend.service;

import com.nexus.backend.dto.UsuarioResponse;
import com.nexus.backend.dto.UsuarioUpdateRequest;
import com.nexus.backend.entity.Rol;
import com.nexus.backend.entity.Usuario;
import com.nexus.backend.exception.BusinessException;
import com.nexus.backend.exception.ResourceNotFoundException;
import com.nexus.backend.repository.PedidoRepository;
import com.nexus.backend.repository.RefreshTokenRepository;
import com.nexus.backend.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Administración de usuarios (solo ADMIN). */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder encoder;
    private final PedidoRepository pedidoRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PedidoRepository pedidoRepository,
                          RefreshTokenRepository refreshTokenRepository, org.springframework.security.crypto.password.PasswordEncoder encoder) {
        this.encoder = encoder;
        this.usuarioRepository = usuarioRepository;
        this.pedidoRepository = pedidoRepository;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Transactional
    public UsuarioResponse crear(com.nexus.backend.dto.RegistroRequest r) {
        String email=r.email().trim().toLowerCase();
        if(!PerfilRules.correo(email)) throw new BusinessException(HttpStatus.BAD_REQUEST,"Dominio de correo no permitido.");
        if(usuarioRepository.existsByEmail(email)) throw new BusinessException(HttpStatus.CONFLICT,"Correo ya registrado.");
        Usuario u=new Usuario();u.setNombre(r.nombre().trim());u.setAlias(r.alias());u.setEmail(email);u.setPassword(encoder.encode(r.password()));
        PerfilRules.aplicar(u,r.run(),r.apellidos(),r.fechaNacimiento(),r.region(),r.comuna(),r.direccion());
        u.setRol(r.rol()==null?Rol.CLIENTE:r.rol());u.setActivo(true);return UsuarioResponse.from(usuarioRepository.save(u));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(UsuarioResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.from(buscar(id));
    }

    /** Regla: siempre debe quedar al menos un ADMIN activo en el sistema. */
    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioUpdateRequest req) {
        Usuario u = buscar(id);

        boolean eraAdminActivo = u.getRol() == Rol.ADMIN && Boolean.TRUE.equals(u.getActivo());
        boolean cambioElRol = u.getRol() != req.rol();
        boolean seguiraAdminActivo = req.rol() == Rol.ADMIN && Boolean.TRUE.equals(req.activo());
        if (eraAdminActivo && !seguiraAdminActivo
                && usuarioRepository.countByRolAndActivoTrue(Rol.ADMIN) <= 1) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "No puedes quitar el rol ni desactivar al único administrador activo.");
        }

        u.setNombre(req.nombre().trim());
        u.setAlias(req.alias());
        PerfilRules.aplicar(u,req.run(),req.apellidos(),req.fechaNacimiento(),req.region(),req.comuna(),req.direccion());
        if (!PerfilRules.correo(req.email())) throw new BusinessException(HttpStatus.BAD_REQUEST,"Dominio de correo no permitido.");
        String email=req.email().trim().toLowerCase(java.util.Locale.ROOT);
        boolean cambioEmail = !u.getEmail().equalsIgnoreCase(email);
        if(cambioEmail){if(usuarioRepository.existsByEmail(email)) throw new BusinessException(HttpStatus.CONFLICT,"Correo ya registrado.");u.setEmail(email);}
        u.setRol(req.rol());
        u.setActivo(req.activo());
        Usuario guardado = usuarioRepository.save(u);

        // Si se desactiva la cuenta o cambia el rol, se cierran sus sesiones abiertas.
        if (cambioEmail || cambioElRol || !Boolean.TRUE.equals(req.activo())) {
            refreshTokenRepository.revocarTodosDelUsuario(guardado.getId());
        }
        return UsuarioResponse.from(guardado);
    }

    @Transactional
    public void eliminar(Long id, String emailSolicitante) {
        Usuario u = buscar(id);
        if (u.getEmail().equalsIgnoreCase(emailSolicitante)) {
            throw new BusinessException(HttpStatus.CONFLICT, "No puedes eliminar tu propia cuenta.");
        }
        if (u.getRol() == Rol.ADMIN && Boolean.TRUE.equals(u.getActivo())
                && usuarioRepository.countByRolAndActivoTrue(Rol.ADMIN) <= 1) {
            throw new BusinessException(HttpStatus.CONFLICT, "No puedes eliminar al único administrador activo.");
        }
        if (pedidoRepository.existsByUsuarioId(id)) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "El usuario tiene pedidos asociados. Desactívalo en lugar de eliminarlo.");
        }
        refreshTokenRepository.eliminarDelUsuario(id);
        try {
            usuarioRepository.delete(u);
            usuarioRepository.flush();
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "El usuario tiene registros asociados (sesiones, licencias). Desactívalo en lugar de eliminarlo.");
        }
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado (id " + id + ")."));
    }
}
