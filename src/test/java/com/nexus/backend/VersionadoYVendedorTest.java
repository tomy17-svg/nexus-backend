package com.nexus.backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.nexus.backend.entity.Juego;
import com.nexus.backend.entity.Rol;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Regresión de versionado y permisos del rol VENDEDOR (Anexo 1). */
class VersionadoYVendedorTest extends AbstractIntegrationTest {

    private String vendedor;
    private String cliente;
    private String admin;
    private Juego juego;

    @BeforeEach
    void preparar() throws Exception {
        crearUsuario("vendedor-reg@gmail.com", Rol.VENDEDOR);
        crearUsuario("cliente-reg@gmail.com", Rol.CLIENTE);
        crearUsuario("admin-reg@gmail.com", Rol.ADMIN);
        vendedor = tokenDe("vendedor-reg@gmail.com");
        cliente = tokenDe("cliente-reg@gmail.com");
        admin = tokenDe("admin-reg@gmail.com");
        juego = crearJuego("Demo Vendedor", "Acción", "29.99", 0, 4);
    }

    @Test
    void lecturaCatalogoPublicaEnVersionUno_yRutaAntigua() throws Exception {
        mockMvc.perform(get("/api/v1/juegos")).andExpect(status().isOk());
        mockMvc.perform(get("/api/juegos")).andExpect(status().isOk());
    }

    @Test
    void vendedorPuedeListarProductosYPedidos() throws Exception {
        mockMvc.perform(get("/api/v1/juegos").header("Authorization", "Bearer " + vendedor))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/pedidos").header("Authorization", "Bearer " + vendedor))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void vendedorNoPuedeCrearNiAnularNiAdministrarUsuarios() throws Exception {
        mockMvc.perform(post("/api/v1/juegos").header("Authorization", "Bearer " + vendedor)
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/pedidos").header("Authorization", "Bearer " + vendedor)
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/pedidos/123").header("Authorization", "Bearer " + vendedor))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/usuarios").header("Authorization", "Bearer " + vendedor))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/licencias/mis-licencias").header("Authorization", "Bearer " + vendedor))
                .andExpect(status().isForbidden());
    }

    @Test
    void clienteNoPuedeListarPedidosAjeno_yAdminPuede() throws Exception {
        mockMvc.perform(get("/api/v1/pedidos").header("Authorization", "Bearer " + cliente))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/pedidos").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk());
    }

    @Test
    void vendedorVeDetallePedidoSinClavesDeActivacion() throws Exception {
        String cuerpo = json(Map.of(
            "nombreCliente", "Cliente Prueba",
            "metodoPago", "TARJETA",
            "tipoTarjeta", "CREDITO",
            "direccionEnvio", "Dirección de ensayo",
            "items", List.of(Map.of("juegoId", juego.getId(), "cantidad", 1))));
        String respuesta = mockMvc.perform(post("/api/v1/pedidos")
                .header("Authorization", "Bearer " + cliente)
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode creado = objectMapper.readTree(respuesta);
        long id = creado.get("id").asLong();
        mockMvc.perform(get("/api/v1/pedidos/" + id).header("Authorization", "Bearer " + vendedor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.licencias").isEmpty());
        mockMvc.perform(get("/api/v1/pedidos/" + id).header("Authorization", "Bearer " + cliente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.licencias", hasSize(1)));
    }

    @Test
    void logoutSinAccessTokenRevocaRefreshToken() throws Exception {
        String refresh = login("cliente-reg@gmail.com", CLAVE).get("refreshToken").asText();
        mockMvc.perform(post("/api/v1/auth/logout").contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("refreshToken", refresh))))
                .andExpect(status().isNoContent());
        mockMvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("refreshToken", refresh))))
                .andExpect(status().isUnauthorized());
    }
}
