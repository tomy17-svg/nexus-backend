package com.nexus.backend.controller;

import com.nexus.backend.dto.LicenciaResponse;
import com.nexus.backend.service.LicenciaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping({"/api/v1/licencias", "/api/licencias"})
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Licencias", description = "Claves de activación de los juegos comprados")
public class LicenciaController {

    private final LicenciaService licenciaService;

    public LicenciaController(LicenciaService licenciaService) {
        this.licenciaService = licenciaService;
    }

    @GetMapping("/mis-licencias")
    @PreAuthorize("hasAnyRole('CLIENTE','ADMIN')")
    @Operation(summary = "Licencias del usuario autenticado")
    public List<LicenciaResponse> misLicencias(Authentication auth) {
        return licenciaService.misLicencias(auth.getName());
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Todas las licencias emitidas (ADMIN)")
    public List<LicenciaResponse> listarTodas() {
        return licenciaService.listarTodas();
    }
}
