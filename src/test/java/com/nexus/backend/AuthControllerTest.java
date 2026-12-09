package com.nexus.backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.nexus.backend.entity.Rol;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerTest extends AbstractIntegrationTest {

    private String registroJson(String email, String password) throws Exception {
        return json(Map.of("nombre", "Ana Pérez", "email", email, "password", password, "run", "190110222", "apellidos", "Pérez", "region", "Región Metropolitana de Santiago", "comuna", "Cerrillos", "direccion", "Calle 123"));
    }

    @Test
    void registro_creaClienteYDevuelveTokens() throws Exception {
        mockMvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(registroJson("ana@gmail.com", "Clave12345")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken", notNullValue()))
                .andExpect(jsonPath("$.refreshToken", notNullValue()))
                .andExpect(jsonPath("$.usuario.rol").value("CLIENTE"))
                .andExpect(jsonPath("$.usuario", not(hasKey("password"))));
    }

    @Test
    void registro_ignoraElRolEnviadoPorElCliente() throws Exception {
        String body = json(Map.of("nombre", "Intruso", "email", "intruso@gmail.com",
                "password", "Clave12345", "rol", "ADMIN", "run", "190110222", "apellidos", "Pérez", "region", "Región Metropolitana de Santiago", "comuna", "Cerrillos", "direccion", "Calle 123"));
        mockMvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuario.rol").value("CLIENTE"));
    }

    @Test
    void registro_correoDuplicado_devuelve409() throws Exception {
        crearUsuario("repetido@gmail.com", Rol.CLIENTE);
        mockMvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(registroJson("repetido@gmail.com", "Clave12345")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Este correo ya está registrado."));
    }

    @Test
    void registro_passwordDebil_devuelve400ConDetalle() throws Exception {
        mockMvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(registroJson("debil@gmail.com", "abc")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.password", notNullValue()));
    }

    @Test
    void login_correcto_devuelveTokensYRol() throws Exception {
        crearUsuario("admin@gmail.com", Rol.ADMIN);
        JsonNode r = login("admin@gmail.com", CLAVE);
        org.assertj.core.api.Assertions.assertThat(r.get("usuario").get("rol").asText()).isEqualTo("ADMIN");
        org.assertj.core.api.Assertions.assertThat(r.get("tokenType").asText()).isEqualTo("Bearer");
    }

    @Test
    void login_claveIncorrecta_devuelve401() throws Exception {
        crearUsuario("cli@gmail.com", Rol.CLIENTE);
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", "cli@gmail.com", "password", "incorrecta"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void me_sinToken_devuelve401() throws Exception {
        mockMvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void me_conToken_devuelveElPerfil() throws Exception {
        crearUsuario("perfil@gmail.com", Rol.CLIENTE);
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + tokenDe("perfil@gmail.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("perfil@gmail.com"));
    }

    @Test
    void me_conTokenManipulado_devuelve401() throws Exception {
        crearUsuario("falso@gmail.com", Rol.CLIENTE);
        String token = tokenDe("falso@gmail.com");
        String manipulado = token.substring(0, token.lastIndexOf('.') + 1) + "A".repeat(43); // firma falsa
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + manipulado))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refresh_rotaLosTokens_yElReusoRevocaLaSesion() throws Exception {
        crearUsuario("rota@gmail.com", Rol.CLIENTE);
        String refresh1 = login("rota@gmail.com", CLAVE).get("refreshToken").asText();

        // 1) Primer uso: OK, devuelve un par nuevo
        String respuesta = mockMvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("refreshToken", refresh1))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken", notNullValue()))
                .andReturn().getResponse().getContentAsString();
        String refresh2 = objectMapper.readTree(respuesta).get("refreshToken").asText();

        // 2) Reutilizar el token viejo => 401 y se revocan todas las sesiones del usuario
        mockMvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("refreshToken", refresh1))))
                .andExpect(status().isUnauthorized());

        // 3) El token nuevo también quedó revocado por seguridad
        mockMvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("refreshToken", refresh2))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refresh_conUnAccessToken_devuelve401() throws Exception {
        crearUsuario("tipo@gmail.com", Rol.CLIENTE);
        String access = tokenDe("tipo@gmail.com");
        mockMvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("refreshToken", access))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logout_revocaElRefreshToken() throws Exception {
        crearUsuario("salir@gmail.com", Rol.CLIENTE);
        String refresh = login("salir@gmail.com", CLAVE).get("refreshToken").asText();

        mockMvc.perform(post("/api/auth/logout").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("refreshToken", refresh))))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("refreshToken", refresh))))
                .andExpect(status().isUnauthorized());
    }
}
