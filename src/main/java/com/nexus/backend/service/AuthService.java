package com.nexus.backend.service;

import com.nexus.backend.dto.AuthResponse;
import com.nexus.backend.dto.LoginRequest;
import com.nexus.backend.dto.RegistroRequest;
import com.nexus.backend.dto.UsuarioResponse;
import com.nexus.backend.entity.RefreshToken;
import com.nexus.backend.entity.Rol;
import com.nexus.backend.entity.Usuario;
import com.nexus.backend.exception.BusinessException;
import com.nexus.backend.exception.InvalidTokenException;
import com.nexus.backend.exception.ResourceNotFoundException;
import com.nexus.backend.repository.RefreshTokenRepository;
import com.nexus.backend.repository.UsuarioRepository;
import com.nexus.backend.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Lógica de autenticación: registro, login, renovación (refresh con rotación) y cierre de sesión.
 */
@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    /** Crea una cuenta con rol CLIENTE (nunca ADMIN) y abre sesión de inmediato. */
    @Transactional
    public AuthResponse registrar(RegistroRequest req) {
        String email = req.email().trim().toLowerCase();
        if (!PerfilRules.correo(email)) throw new BusinessException(HttpStatus.BAD_REQUEST, "Dominio de correo no permitido.");
        if (usuarioRepository.existsByEmail(email)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Este correo ya está registrado.");
        }
        Usuario u = new Usuario();
        u.setNombre(req.nombre().trim());
        u.setAlias(req.alias() == null || req.alias().isBlank() ? null : req.alias().trim());
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(req.password()));
        PerfilRules.aplicar(u, req.run(), req.apellidos(), req.fechaNacimiento(), req.region(), req.comuna(), req.direccion());
        u.setRol(Rol.CLIENTE);
        u.setActivo(true);
        u = usuarioRepository.save(u);
        return emitirTokens(u);
    }

    /** Valida credenciales con Spring Security (BCrypt) y emite un par de tokens. */
    @Transactional
    public AuthResponse login(LoginRequest req) {
        String email = req.email().trim().toLowerCase();
        // Lanza AuthenticationException (BadCredentials / Disabled) -> HTTP 401 genérico
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, req.password()));
        Usuario u = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        return emitirTokens(u);
    }

    /**
     * Renueva la sesión. El refresh token es de UN SOLO USO (rotación): al usarlo se revoca y se entrega
     * uno nuevo. Si alguien presenta un refresh token ya usado, se asume robo y se revocan todos los
     * tokens del usuario.
     */
    @Transactional(noRollbackFor = InvalidTokenException.class)
    public AuthResponse refrescar(String refreshToken) {
        Claims claims;
        try {
            claims = jwtService.parsearDeTipo(refreshToken, JwtService.TIPO_REFRESH);
        } catch (JwtException | IllegalArgumentException e) {
            throw new InvalidTokenException("Refresh token inválido o expirado. Inicia sesión nuevamente.");
        }

        RefreshToken guardado = refreshTokenRepository.findByTokenHash(hash(refreshToken))
                .orElseThrow(() -> new InvalidTokenException("Refresh token desconocido. Inicia sesión nuevamente."));

        if (guardado.isRevocado()) {
            refreshTokenRepository.revocarTodosDelUsuario(guardado.getUsuario().getId());
            throw new InvalidTokenException("Refresh token ya utilizado. Por seguridad se cerraron tus sesiones.");
        }
        if (!claims.getSubject().equals(guardado.getUsuario().getEmail())
                || !Boolean.TRUE.equals(guardado.getUsuario().getActivo())) {
            throw new InvalidTokenException("Sesión no válida. Inicia sesión nuevamente.");
        }

        guardado.setRevocado(true);
        refreshTokenRepository.save(guardado);
        return emitirTokens(guardado.getUsuario());
    }

    /** Revoca el refresh token (cierre de sesión en el servidor). Es idempotente. */
    @Transactional
    public void logout(String refreshToken) {
        refreshTokenRepository.findByTokenHash(hash(refreshToken)).ifPresent(rt -> {
            rt.setRevocado(true);
            refreshTokenRepository.save(rt);
        });
    }

    @Transactional(readOnly = true)
    public UsuarioResponse perfil(String email) {
        return usuarioRepository.findByEmail(email)
                .map(UsuarioResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    // ---------- helpers ----------

    private AuthResponse emitirTokens(Usuario u) {
        String access = jwtService.generarAccessToken(u);
        String refresh = jwtService.generarRefreshToken(u);

        RefreshToken rt = new RefreshToken();
        rt.setTokenHash(hash(refresh));
        rt.setUsuario(u);
        rt.setExpiraEn(jwtService.getExpiracionRefresh(jwtService.parsear(refresh)));
        refreshTokenRepository.save(rt);

        return new AuthResponse(access, refresh, "Bearer", jwtService.getAccessExpiracionSegundos(),
                UsuarioResponse.from(u));
    }

    static String hash(String token) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}
