package com.nexus.backend.security;

import com.nexus.backend.entity.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

/**
 * Generación y verificación de tokens JWT firmados con HMAC-SHA256.
 * <ul>
 *   <li><b>Access token</b>: vida corta (15 min por defecto). Lleva el correo (subject), el rol y el id.</li>
 *   <li><b>Refresh token</b>: vida larga (7 días). Solo sirve para pedir un nuevo par de tokens.</li>
 * </ul>
 * Ambos llevan el claim "typ" para que un refresh token no pueda usarse como access token (ni al revés).
 */
@Service
public class JwtService {

    public static final String TIPO_ACCESS = "access";
    public static final String TIPO_REFRESH = "refresh";
    private static final String CLAIM_TIPO = "typ";
    private static final String CLAIM_ROL = "rol";
    private static final String CLAIM_UID = "uid";

    private final SecretKey key;
    private final String issuer;
    private final long accessMinutos;
    private final long refreshDias;

    public JwtService(@Value("${nexus.jwt.secret}") String secretBase64,
                      @Value("${nexus.jwt.issuer:nexus-store}") String issuer,
                      @Value("${nexus.jwt.access-expiration-minutes:15}") long accessMinutos,
                      @Value("${nexus.jwt.refresh-expiration-days:7}") long refreshDias) {
        byte[] bytes = Decoders.BASE64.decode(secretBase64);
        if (bytes.length < 32) {
            throw new IllegalStateException("nexus.jwt.secret debe tener al menos 256 bits (32 bytes) en Base64.");
        }
        this.key = Keys.hmacShaKeyFor(bytes);
        this.issuer = issuer;
        this.accessMinutos = accessMinutos;
        this.refreshDias = refreshDias;
    }

    public String generarAccessToken(Usuario usuario) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .issuer(issuer)
                .subject(usuario.getEmail())
                .id(UUID.randomUUID().toString())
                .claim(CLAIM_TIPO, TIPO_ACCESS)
                .claim(CLAIM_ROL, usuario.getRol().name())
                .claim(CLAIM_UID, usuario.getId())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(accessMinutos, ChronoUnit.MINUTES)))
                .signWith(key)
                .compact();
    }

    public String generarRefreshToken(Usuario usuario) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .issuer(issuer)
                .subject(usuario.getEmail())
                .id(UUID.randomUUID().toString())
                .claim(CLAIM_TIPO, TIPO_REFRESH)
                .claim(CLAIM_UID, usuario.getId())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(refreshDias, ChronoUnit.DAYS)))
                .signWith(key)
                .compact();
    }

    /**
     * Valida firma, emisor y expiración, y devuelve los claims.
     * @throws JwtException si el token está alterado, expirado o mal formado
     */
    public Claims parsear(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /** Devuelve los claims solo si es un token válido del tipo indicado; si no, lanza JwtException. */
    public Claims parsearDeTipo(String token, String tipoEsperado) {
        Claims claims = parsear(token);
        if (!tipoEsperado.equals(claims.get(CLAIM_TIPO, String.class))) {
            throw new JwtException("Tipo de token incorrecto");
        }
        return claims;
    }

    public long getAccessExpiracionSegundos() {
        return accessMinutos * 60;
    }

    public Instant getExpiracionRefresh(Claims claims) {
        return claims.getExpiration().toInstant();
    }
}
