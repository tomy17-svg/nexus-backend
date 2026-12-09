package com.nexus.backend;

import com.nexus.backend.entity.Juego;
import com.nexus.backend.entity.Rol;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class JuegoControllerTest extends AbstractIntegrationTest {

    private String tokenAdmin;
    private String tokenCliente;

    @BeforeEach
    void preparar() throws Exception {
        crearUsuario("admin@gmail.com", Rol.ADMIN);
        crearUsuario("cliente@gmail.com", Rol.CLIENTE);
        tokenAdmin = tokenDe("admin@gmail.com");
        tokenCliente = tokenDe("cliente@gmail.com");
    }

    private String juegoJson(String titulo, Object precio, Object stock) throws Exception {
        return json(Map.of("titulo", titulo, "categoria", "Aventura", "precio", precio,
                "descuento", 20, "stock", stock, "descripcion", "Prueba", "codigo", "NX-TEST", "stockCritico", 3));
    }

    @Test
    void listar_esPublico_yAdmiteFiltros() throws Exception {
        crearJuego("Zelda Test", "Aventura", "50.00", 0, 5);
        crearJuego("FIFA Test", "Deportes", "60.00", 0, 5);

        mockMvc.perform(get("/api/juegos")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)));
        mockMvc.perform(get("/api/juegos").param("q", "zelda"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].titulo").value("Zelda Test"));
        mockMvc.perform(get("/api/juegos").param("categoria", "Deportes"))
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void crear_sinToken_devuelve401() throws Exception {
        mockMvc.perform(post("/api/juegos").contentType(MediaType.APPLICATION_JSON)
                        .content(juegoJson("Nuevo", 10.5, 3)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void crear_comoCliente_devuelve403() throws Exception {
        mockMvc.perform(post("/api/juegos").header("Authorization", "Bearer " + tokenCliente)
                        .contentType(MediaType.APPLICATION_JSON).content(juegoJson("Nuevo", 10.5, 3)))
                .andExpect(status().isForbidden());
    }

    @Test
    void crear_comoAdmin_devuelve201ConPrecioFinal() throws Exception {
        mockMvc.perform(post("/api/juegos").header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content(juegoJson("Nuevo", 50, 3)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.precioFinal", closeTo(40.0, 0.001)));
    }

    @Test
    void crear_conDatosInvalidos_devuelve400ConDetalle() throws Exception {
        mockMvc.perform(post("/api/juegos").header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content(juegoJson("", -5, -1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.titulo", notNullValue()))
                .andExpect(jsonPath("$.details.precio", notNullValue()))
                .andExpect(jsonPath("$.details.stock", notNullValue()));
    }

    @Test
    void actualizar_comoAdmin_modificaElJuego() throws Exception {
        Juego j = crearJuego("Viejo", "Aventura", "20.00", 0, 1);
        mockMvc.perform(put("/api/juegos/" + j.getId()).header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content(juegoJson("Editado", 30, 9)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Editado"))
                .andExpect(jsonPath("$.stock").value(9));
    }

    @Test
    void actualizar_inexistente_devuelve404() throws Exception {
        mockMvc.perform(put("/api/juegos/999999").header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content(juegoJson("X", 10, 1)))
                .andExpect(status().isNotFound());
    }

    @Test
    void eliminar_comoCliente_devuelve403_yComoAdmin_devuelve204() throws Exception {
        Juego j = crearJuego("Borrable", "Aventura", "20.00", 0, 1);
        mockMvc.perform(delete("/api/juegos/" + j.getId()).header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/juegos/" + j.getId()).header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/juegos/" + j.getId())).andExpect(status().isNotFound());
    }
}
