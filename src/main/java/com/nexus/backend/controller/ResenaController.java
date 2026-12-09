package com.nexus.backend.controller;

import com.nexus.backend.dto.ResenaRequest;
import com.nexus.backend.dto.ResenaResponse;
import com.nexus.backend.dto.ResenaResumenResponse;
import com.nexus.backend.service.ResenaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "Reseñas", description = "Opiniones auténticas de usuarios de la tienda, sin puntuaciones ficticias")
public class ResenaController {
    private final ResenaService service;
    public ResenaController(ResenaService service) { this.service = service; }

    @GetMapping({"/api/v1/resenas/resumen", "/api/resenas/resumen"})
    @Operation(summary = "Promedio y cantidad de reseñas por juego (lectura pública)")
    public Map<Long, ResenaResumenResponse> resumen() { return service.resumen(); }

    @GetMapping({"/api/v1/juegos/{juegoId}/resenas", "/api/juegos/{juegoId}/resenas"})
    @Operation(summary = "Reseñas de un juego, incluyendo compra verificada")
    public List<ResenaResponse> listar(@PathVariable Long juegoId) { return service.listar(juegoId); }

    @PutMapping({"/api/v1/juegos/{juegoId}/resenas/mia", "/api/juegos/{juegoId}/resenas/mia"})
    @PreAuthorize("hasAnyRole('CLIENTE','ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Crear o editar mi valoración (CLIENTE o ADMIN)")
    public ResenaResponse guardar(@PathVariable Long juegoId, Authentication auth,
                                  @Valid @RequestBody ResenaRequest req) {
        return service.guardarMia(juegoId, auth.getName(), req);
    }

    @DeleteMapping({"/api/v1/juegos/{juegoId}/resenas/mia", "/api/juegos/{juegoId}/resenas/mia"})
    @PreAuthorize("hasAnyRole('CLIENTE','ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Eliminar mi propia reseña")
    public ResponseEntity<Void> eliminar(@PathVariable Long juegoId, Authentication auth) {
        service.eliminarMia(juegoId, auth.getName());
        return ResponseEntity.noContent().build();
    }
}
