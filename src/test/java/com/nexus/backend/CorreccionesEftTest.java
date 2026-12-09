package com.nexus.backend;

import com.nexus.backend.entity.Rol;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import java.util.HashMap;
import java.util.Map;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Contratos de aceptación de las correcciones EFT; ejecución requiere Maven. */
class CorreccionesEftTest extends AbstractIntegrationTest {
    private Map<String,Object> perfil() {
        return new HashMap<>(Map.of("nombre","Ana","email","edit@gmail.com","run","190110222",
                "apellidos","Pérez","region","Región Metropolitana de Santiago","comuna","Cerrillos",
                "direccion","Calle 123","rol","CLIENTE","activo",true));
    }
    @Test void actualizacion_noPermiteOmitirPerfilNiExcederNombre() throws Exception {
        crearUsuario("admin52@gmail.com", Rol.ADMIN);
        var u=crearUsuario("edit@gmail.com", Rol.CLIENTE);
        String token="Bearer "+tokenDe("admin52@gmail.com");
        String ruta="/api/v1/usuarios/"+u.getId();
        var datos=perfil(); datos.remove("run");
        mockMvc.perform(put(ruta).header("Authorization",token).contentType(MediaType.APPLICATION_JSON).content(json(datos))).andExpect(status().isBadRequest());
        datos=perfil(); datos.put("nombre","A".repeat(51));
        mockMvc.perform(put(ruta).header("Authorization",token).contentType(MediaType.APPLICATION_JSON).content(json(datos))).andExpect(status().isBadRequest());
        datos=perfil(); datos.put("comuna","Arica");
        mockMvc.perform(put(ruta).header("Authorization",token).contentType(MediaType.APPLICATION_JSON).content(json(datos))).andExpect(status().isBadRequest());
        mockMvc.perform(put(ruta).header("Authorization",token).contentType(MediaType.APPLICATION_JSON).content(json(perfil()))).andExpect(status().isOk()).andExpect(jsonPath("$.run").value("190110222"));
    }
    @Test void juego_codigoLargoPrecioGratisYStockCriticoCero() throws Exception {
        crearUsuario("admin52@gmail.com",Rol.ADMIN);
        String codigo="NX-"+"X".repeat(300);
        mockMvc.perform(post("/api/v1/juegos").header("Authorization","Bearer "+tokenDe("admin52@gmail.com"))
          .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("titulo","Gratis EFT","categoria","Aventura","codigo",codigo,"precio",0,"stock",0,"stockCritico",0))))
          .andExpect(status().isCreated()).andExpect(jsonPath("$.codigo").value(codigo)).andExpect(jsonPath("$.precio").value(0)).andExpect(jsonPath("$.stockCritico").value(0));
    }
    @Test void clienteNoPuedeAdministrarUsuarios() throws Exception {
        var u=crearUsuario("edit@gmail.com", Rol.CLIENTE);
        mockMvc.perform(put("/api/v1/usuarios/"+u.getId()).header("Authorization","Bearer "+tokenDe("edit@gmail.com"))
          .contentType(MediaType.APPLICATION_JSON).content(json(perfil()))).andExpect(status().isForbidden());
    }
}
