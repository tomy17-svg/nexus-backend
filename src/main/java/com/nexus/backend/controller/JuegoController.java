package com.nexus.backend.controller;

import com.nexus.backend.dto.JuegoRequest;
import com.nexus.backend.dto.JuegoResponse;
import com.nexus.backend.service.JuegoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping({"/api/v1/juegos", "/api/juegos"})
@Tag(name = "Juegos", description = "Catálogo: lectura pública; crear, editar y eliminar solo ADMIN")
public class JuegoController {

    private final JuegoService juegoService;

    public JuegoController(JuegoService juegoService) {
        this.juegoService = juegoService;
    }

    @GetMapping
    @Operation(summary = "Listar juegos (filtros opcionales: q = texto en el título, categoria)")
    public List<JuegoResponse> listar(@RequestParam(required = false) String q,
                                      @RequestParam(required = false) String categoria) {
        return juegoService.listar(q, categoria);
    }

    @GetMapping("/categorias")
    @Operation(summary = "Listar categorías existentes")
    public List<String> categorias() {
        return juegoService.categorias();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un juego por id")
    public JuegoResponse obtener(@PathVariable Long id) {
        return juegoService.obtener(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Crear juego (ADMIN)")
    public ResponseEntity<JuegoResponse> crear(@Valid @RequestBody JuegoRequest req) {
        JuegoResponse creado = juegoService.crear(req);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(location).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Actualizar juego (ADMIN)")
    public JuegoResponse actualizar(@PathVariable Long id, @Valid @RequestBody JuegoRequest req) {
        return juegoService.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Eliminar juego (ADMIN). Falla con 409 si ya tiene pedidos asociados")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        juegoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
