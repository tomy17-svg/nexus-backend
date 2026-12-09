package com.nexus.backend.dto;

import com.nexus.backend.entity.DetallePedido;
import com.nexus.backend.entity.Pedido;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        Long id,
        String nombreCliente,
        String emailCliente,
        String metodoPago,
        String tipoTarjeta,
        String direccionEnvio,
        String estado,
        LocalDateTime fechaPedido,
        BigDecimal neto,
        BigDecimal iva,
        BigDecimal total,
        List<DetalleResponse> detalles,
        List<LicenciaResponse> licencias) {

    public record DetalleResponse(
            Long juegoId,
            String titulo,
            BigDecimal precioUnitario,
            Integer cantidad,
            BigDecimal subtotal) {

        static DetalleResponse from(DetallePedido d) {
            Long juegoId = d.getJuego() == null ? null : d.getJuego().getId();
            return new DetalleResponse(juegoId, d.getTituloJuego(), d.getPrecioUnitario(),
                    d.getCantidad(), d.getSubtotal());
        }
    }

    private static final BigDecimal IVA_FACTOR = new BigDecimal("1.19");

    /** Debe llamarse dentro de una transacción (accede a relaciones perezosas). */
    public static PedidoResponse from(Pedido p, List<LicenciaResponse> licencias) {
        BigDecimal total = p.getTotal().setScale(2, RoundingMode.HALF_UP);
        BigDecimal neto = total.divide(IVA_FACTOR, 2, RoundingMode.HALF_UP);
        BigDecimal iva = total.subtract(neto);
        String email = p.getUsuario() == null ? null : p.getUsuario().getEmail();
        List<DetalleResponse> detalles = p.getDetalles().stream().map(DetalleResponse::from).toList();
        return new PedidoResponse(p.getId(), p.getNombreCliente(), email, p.getMetodoPago(),
                p.getTipoTarjeta(), p.getDireccionEnvio(), p.getEstado(), p.getFechaPedido(),
                neto, iva, total, detalles, licencias);
    }
}
