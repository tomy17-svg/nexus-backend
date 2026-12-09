package com.nexus.backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.nexus.backend.entity.Juego;
import com.nexus.backend.entity.Rol;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PedidoControllerTest extends AbstractIntegrationTest {

    private String tokenAdmin;
    private String tokenAna;
    private String tokenLuis;
    private Juego juego; // precio 50.00 con 20% => 40.00 c/u, stock 5

    @BeforeEach
    void preparar() throws Exception {
        crearUsuario("admin@gmail.com", Rol.ADMIN);
        crearUsuario("ana@gmail.com", Rol.CLIENTE);
        crearUsuario("luis@gmail.com", Rol.CLIENTE);
        tokenAdmin = tokenDe("admin@gmail.com");
        tokenAna = tokenDe("ana@gmail.com");
        tokenLuis = tokenDe("luis@gmail.com");
        juego = crearJuego("Juego Pedido", "Aventura", "50.00", 20, 5);
    }

    private String pedidoJson(int cantidad) throws Exception {
        return json(Map.of(
                "nombreCliente", "Ana Pérez",
                "metodoPago", "TARJETA",
                "tipoTarjeta", "CREDITO",
                "direccionEnvio", "Av. Siempre Viva 123",
                "items", List.of(Map.of("juegoId", juego.getId(), "cantidad", cantidad))));
    }

    private JsonNode crearPedidoComoAna(int cantidad) throws Exception {
        String body = mockMvc.perform(post("/api/pedidos").header("Authorization", "Bearer " + tokenAna)
                        .contentType(MediaType.APPLICATION_JSON).content(pedidoJson(cantidad)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body);
    }

    @Test
    void crear_calculaTotalEnElServidor_descuentaStock_yEmiteLicencias() throws Exception {
        mockMvc.perform(post("/api/pedidos").header("Authorization", "Bearer " + tokenAna)
                        .contentType(MediaType.APPLICATION_JSON).content(pedidoJson(2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total", closeTo(80.0, 0.001)))     // 2 x 40.00
                .andExpect(jsonPath("$.neto", closeTo(67.23, 0.001)))      // 80 / 1.19
                .andExpect(jsonPath("$.iva", closeTo(12.77, 0.001)))
                .andExpect(jsonPath("$.detalles", hasSize(1)))
                .andExpect(jsonPath("$.licencias", hasSize(2)))
                .andExpect(jsonPath("$.emailCliente").value("ana@gmail.com"));

        assertThat(juegoRepository.findById(juego.getId()).orElseThrow().getStock()).isEqualTo(3);
    }

    @Test
    void crear_sinToken_devuelve401() throws Exception {
        mockMvc.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON).content(pedidoJson(1)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void crear_conStockInsuficiente_devuelve409_yNoCambiaElStock() throws Exception {
        mockMvc.perform(post("/api/pedidos").header("Authorization", "Bearer " + tokenAna)
                        .contentType(MediaType.APPLICATION_JSON).content(pedidoJson(6)))
                .andExpect(status().isConflict());
        assertThat(juegoRepository.findById(juego.getId()).orElseThrow().getStock()).isEqualTo(5);
    }

    @Test
    void crear_conTarjetaSinTipo_devuelve400() throws Exception {
        String body = json(Map.of("nombreCliente", "Ana", "metodoPago", "TARJETA",
                "items", List.of(Map.of("juegoId", juego.getId(), "cantidad", 1))));
        mockMvc.perform(post("/api/pedidos").header("Authorization", "Bearer " + tokenAna)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void obtener_unClienteNoPuedeVerElPedidoDeOtro_peroElAdminSi() throws Exception {
        long id = crearPedidoComoAna(1).get("id").asLong();

        mockMvc.perform(get("/api/pedidos/" + id).header("Authorization", "Bearer " + tokenAna))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/pedidos/" + id).header("Authorization", "Bearer " + tokenLuis))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/pedidos/" + id).header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk());
    }

    @Test
    void misPedidos_devuelveSoloLosDelUsuario_yListarTodosEsSoloAdmin() throws Exception {
        crearPedidoComoAna(1);

        mockMvc.perform(get("/api/pedidos/mis-pedidos").header("Authorization", "Bearer " + tokenAna))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/pedidos/mis-pedidos").header("Authorization", "Bearer " + tokenLuis))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        mockMvc.perform(get("/api/pedidos").header("Authorization", "Bearer " + tokenAna))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/pedidos").header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void anular_comoAdmin_devuelveElStock_yElClienteNoPuede() throws Exception {
        long id = crearPedidoComoAna(2).get("id").asLong();
        assertThat(juegoRepository.findById(juego.getId()).orElseThrow().getStock()).isEqualTo(3);

        mockMvc.perform(delete("/api/pedidos/" + id).header("Authorization", "Bearer " + tokenAna))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/pedidos/" + id).header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNoContent());

        assertThat(juegoRepository.findById(juego.getId()).orElseThrow().getStock()).isEqualTo(5);
    }

    @Test
    void eliminarJuegoConPedidos_devuelve409() throws Exception {
        crearPedidoComoAna(1);
        mockMvc.perform(delete("/api/juegos/" + juego.getId()).header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isConflict());
    }
}
