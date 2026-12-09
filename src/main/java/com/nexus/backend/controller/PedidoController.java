package com.nexus.backend.controller;

import com.nexus.backend.dto.PedidoRequest;
import com.nexus.backend.dto.PedidoResponse;
import com.nexus.backend.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/v1/pedidos", "/api/pedidos"})
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Pedidos", description = "Compras CLIENTE/ADMIN; VENDEDOR consulta órdenes sin modificar ni ver licencias")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    private static boolean tieneRol(Authentication auth, String rol) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + rol));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('CLIENTE','ADMIN')")
    @Operation(summary = "Crear pedido: valida stock, calcula total, descuenta inventario y emite licencias")
    public ResponseEntity<PedidoResponse> crear(@Valid @RequestBody PedidoRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.crear(auth.getName(), req));
    }

    @GetMapping("/mis-pedidos")
    @PreAuthorize("hasAnyRole('CLIENTE','ADMIN')")
    @Operation(summary = "Historial de pedidos del usuario autenticado")
    public List<PedidoResponse> misPedidos(Authentication auth) {
        return pedidoService.misPedidos(auth.getName());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','VENDEDOR')")
    @Operation(summary = "Listar pedidos (ADMIN o VENDEDOR: solo lectura)")
    public List<PedidoResponse> listarTodos() {
        return pedidoService.listarTodos();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de un pedido (el dueño o un ADMIN)")
    public PedidoResponse obtener(@PathVariable Long id, Authentication auth) {
        return pedidoService.obtener(id, auth.getName(),
                tieneRol(auth, "ADMIN") || tieneRol(auth, "VENDEDOR"),
                !tieneRol(auth, "VENDEDOR"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Anular pedido (ADMIN): devuelve stock y elimina licencias")
    public ResponseEntity<Void> anular(@PathVariable Long id) {
        pedidoService.anular(id);
        return ResponseEntity.noContent().build();
    }
}
