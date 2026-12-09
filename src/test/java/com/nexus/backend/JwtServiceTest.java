package com.nexus.backend;

import com.nexus.backend.entity.Rol;
import com.nexus.backend.entity.Usuario;
import com.nexus.backend.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Pruebas unitarias (sin Spring) de generación y verificación de JWT. */
class JwtServiceTest {

    private static final String SECRET = "dGVzdC1zZWNyZXQtdGVzdC1zZWNyZXQtdGVzdC1zZWNyZXQtdGVzdC1zZWNyZXQ=";

    private JwtService jwtService;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET, "nexus-test", 15, 7);
        usuario = new Usuario();
        usuario.setId(7L);
        usuario.setEmail("ana@gmail.com");
        usuario.setRol(Rol.ADMIN);
    }

    @Test
    void accessToken_contieneSubjectRolYTipo() {
        Claims c = jwtService.parsearDeTipo(jwtService.generarAccessToken(usuario), JwtService.TIPO_ACCESS);
        assertThat(c.getSubject()).isEqualTo("ana@gmail.com");
        assertThat(c.get("rol", String.class)).isEqualTo("ADMIN");
        assertThat(c.get("typ", String.class)).isEqualTo("access");
        assertThat(c.getExpiration()).isAfter(c.getIssuedAt());
    }

    @Test
    void refreshToken_noSirveComoAccessToken() {
        String refresh = jwtService.generarRefreshToken(usuario);
        assertThatThrownBy(() -> jwtService.parsearDeTipo(refresh, JwtService.TIPO_ACCESS))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void tokenAlterado_esRechazado() {
        String token = jwtService.generarAccessToken(usuario);
        String alterado = token.substring(0, token.lastIndexOf('.') + 1) + "A".repeat(43); // firma falsa
        assertThatThrownBy(() -> jwtService.parsear(alterado)).isInstanceOf(JwtException.class);
    }

    @Test
    void tokenExpirado_esRechazado() {
        JwtService expirado = new JwtService(SECRET, "nexus-test", -1, 7);
        String token = expirado.generarAccessToken(usuario);
        assertThatThrownBy(() -> jwtService.parsear(token)).isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void tokenDeOtroEmisor_esRechazado() {
        String ajeno = new JwtService(SECRET, "otro-emisor", 15, 7).generarAccessToken(usuario);
        assertThatThrownBy(() -> jwtService.parsear(ajeno)).isInstanceOf(JwtException.class);
    }

    @Test
    void secretoCorto_impideArrancar() {
        assertThatThrownBy(() -> new JwtService("c2VjcmV0by1jb3J0bw==", "x", 15, 7))
                .isInstanceOf(IllegalStateException.class);
    }
}
