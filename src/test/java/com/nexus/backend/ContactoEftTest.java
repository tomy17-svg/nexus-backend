package com.nexus.backend;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import java.util.Map;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
class ContactoEftTest extends AbstractIntegrationTest {
 @Test void contactoValido() throws Exception {mockMvc.perform(post("/api/v1/contactos").contentType(MediaType.APPLICATION_JSON).content(json(Map.of("nombre","Prueba","correo","prueba@gmail.com","comentario","Consulta")))).andExpect(status().isCreated()).andExpect(jsonPath("$.id").isNumber());}
 @Test void contactoRechazaDominio() throws Exception {mockMvc.perform(post("/api/v1/contactos").contentType(MediaType.APPLICATION_JSON).content(json(Map.of("nombre","Prueba","correo","prueba@otro.cl","comentario","Consulta")))).andExpect(status().isBadRequest());}
}
