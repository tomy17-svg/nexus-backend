package com.nexus.backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.backend.entity.Juego;
import com.nexus.backend.entity.Rol;
import com.nexus.backend.entity.Usuario;
import com.nexus.backend.repository.JuegoRepository;
import com.nexus.backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Base de las pruebas de integración: contexto completo + H2 en memoria. Cada prueba hace rollback. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
abstract class AbstractIntegrationTest {

    @Autowired protected MockMvc mockMvc;
    @Autowired protected ObjectMapper objectMapper;
    @Autowired protected UsuarioRepository usuarioRepository;
    @Autowired protected JuegoRepository juegoRepository;
    @Autowired protected PasswordEncoder passwordEncoder;

    protected static final String CLAVE = "Clave12345";

    protected Usuario crearUsuario(String email, Rol rol) {
        Usuario u = new Usuario();
        u.setNombre("Usuario " + email);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(CLAVE));
        u.setRol(rol);
        u.setActivo(true);
        return usuarioRepository.save(u);
    }

    protected Juego crearJuego(String titulo, String categoria, String precio, int descuento, int stock) {
        Juego j = new Juego();
        j.setTitulo(titulo);
        j.setCategoria(categoria);
        j.setPrecio(new BigDecimal(precio));
        j.setDescuento(descuento);
        j.setStock(stock);
        return juegoRepository.save(j);
    }

    protected String json(Object o) throws Exception {
        return objectMapper.writeValueAsString(o);
    }

    /** Hace login por la API real y devuelve la respuesta completa (tokens + usuario). */
    protected JsonNode login(String email, String password) throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body);
    }

    protected String tokenDe(String email) throws Exception {
        return login(email, CLAVE).get("accessToken").asText();
    }
}
