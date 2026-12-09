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

/** Pruebas de las mejoras 4.0: reseñas persistentes, identidad JWT y compra verificada. */
class ResenaControllerTest extends AbstractIntegrationTest {
    private String cliente;
    private String otroCliente;
    private String vendedor;
    private String admin;
    private Juego juego;

    @BeforeEach
    void preparar() throws Exception {
        crearUsuario("resenas-cliente@gmail.com", Rol.CLIENTE);
        crearUsuario("resenas-otro@gmail.com", Rol.CLIENTE);
        crearUsuario("resenas-vendedor@gmail.com", Rol.VENDEDOR);
        crearUsuario("resenas-admin@gmail.com", Rol.ADMIN);
        cliente = tokenDe("resenas-cliente@gmail.com");
        otroCliente = tokenDe("resenas-otro@gmail.com");
        vendedor = tokenDe("resenas-vendedor@gmail.com");
        admin = tokenDe("resenas-admin@gmail.com");
        juego = crearJuego("Prueba reseñas 4.0", "Aventura", "35.99", 0, 5);
    }

    private String ruta() { return "/api/v1/juegos/" + juego.getId() + "/resenas"; }
    private String mia() { return ruta() + "/mia"; }

    private String resena(int puntuacion, String titulo) throws Exception {
        return json(Map.of("puntuacion", puntuacion, "titulo", titulo,
                "comentario", "Experiencia de prueba detallada y comprobable."));
    }

    @Test
    void listarYResumenPublicosSinResenasInventadas() throws Exception {
        mockMvc.perform(get(ruta())).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        mockMvc.perform(get("/api/v1/resenas/resumen")).andExpect(status().isOk())
                .andExpect(jsonPath("$['" + juego.getId() + "']").doesNotExist());
    }

    @Test
    void clientePublicaEditaYEliminaSoloUnaResena() throws Exception {
        mockMvc.perform(put(mia()).header("Authorization", "Bearer " + cliente)
                .contentType(MediaType.APPLICATION_JSON).content(resena(5, "Excelente experiencia")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.puntuacion").value(5))
                .andExpect(jsonPath("$.compraVerificada").value(false));
        mockMvc.perform(put(mia()).header("Authorization", "Bearer " + cliente)
                .contentType(MediaType.APPLICATION_JSON).content(resena(3, "Experiencia correcta")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.puntuacion").value(3));
        mockMvc.perform(get(ruta())).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].puntuacion").value(3));
        mockMvc.perform(delete(mia()).header("Authorization", "Bearer " + cliente))
                .andExpect(status().isNoContent());
        mockMvc.perform(get(ruta())).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void vendedorPuedeLeerPeroNoAlterarResenas() throws Exception {
        mockMvc.perform(get(ruta()).header("Authorization", "Bearer " + vendedor)).andExpect(status().isOk());
        mockMvc.perform(put(mia()).header("Authorization", "Bearer " + vendedor)
                .contentType(MediaType.APPLICATION_JSON).content(resena(4, "Mi reseña")))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete(mia()).header("Authorization", "Bearer " + vendedor))
                .andExpect(status().isForbidden());
    }

    @Test
    void noPermiteResenasAnonimasNiContenidoInvalido() throws Exception {
        mockMvc.perform(put(mia()).contentType(MediaType.APPLICATION_JSON)
                .content(resena(4, "Sin sesión"))).andExpect(status().isUnauthorized());
        mockMvc.perform(put(mia()).header("Authorization", "Bearer " + cliente)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("puntuacion", 7, "titulo", "No", "comentario", "Corto"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cadaUsuarioConservaSusPropiasOpinionesYAdminPuedePublicar() throws Exception {
        mockMvc.perform(put(mia()).header("Authorization", "Bearer " + cliente)
                .contentType(MediaType.APPLICATION_JSON).content(resena(5, "Cliente comenta")))
                .andExpect(status().isOk());
        mockMvc.perform(put(mia()).header("Authorization", "Bearer " + otroCliente)
                .contentType(MediaType.APPLICATION_JSON).content(resena(2, "Otra opinión")))
                .andExpect(status().isOk());
        mockMvc.perform(put(mia()).header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON).content(resena(4, "Opinión admin")))
                .andExpect(status().isOk());
        mockMvc.perform(get(ruta())).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(3)));
        mockMvc.perform(get("/api/v1/resenas/resumen")).andExpect(status().isOk())
                .andExpect(jsonPath("$['" + juego.getId() + "'].cantidad").value(3));
        mockMvc.perform(delete(mia()).header("Authorization", "Bearer " + otroCliente))
                .andExpect(status().isNoContent());
        mockMvc.perform(get(ruta())).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void compraCompletadaMarcaLaResenaComoVerificada() throws Exception {
        mockMvc.perform(put(mia()).header("Authorization", "Bearer " + cliente)
                .contentType(MediaType.APPLICATION_JSON).content(resena(5, "Compré este juego")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.compraVerificada").value(false));
        String pedido = json(Map.of("nombreCliente", "Cliente Comprador", "metodoPago", "TARJETA",
                "tipoTarjeta", "CREDITO", "direccionEnvio", "Dirección de demostración",
                "items", List.of(Map.of("juegoId", juego.getId(), "cantidad", 1))));
        String respuesta = mockMvc.perform(post("/api/v1/pedidos")
                        .header("Authorization", "Bearer " + cliente)
                        .contentType(MediaType.APPLICATION_JSON).content(pedido))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        JsonNode pedidoJson = objectMapper.readTree(respuesta);
        if (pedidoJson.get("id") == null) throw new AssertionError("La compra necesita identificador.");
        mockMvc.perform(get(ruta())).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].compraVerificada").value(true));
    }
}
