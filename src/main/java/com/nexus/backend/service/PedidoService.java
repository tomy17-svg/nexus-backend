package com.nexus.backend.service;

import com.nexus.backend.dto.LicenciaResponse;
import com.nexus.backend.dto.PedidoRequest;
import com.nexus.backend.dto.PedidoResponse;
import com.nexus.backend.entity.*;
import com.nexus.backend.exception.BusinessException;
import com.nexus.backend.exception.ResourceNotFoundException;
import com.nexus.backend.repository.JuegoRepository;
import com.nexus.backend.repository.LicenciaRepository;
import com.nexus.backend.repository.PedidoRepository;
import com.nexus.backend.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.*;

/**
 * Lógica de negocio de las compras:
 * <ol>
 *   <li>El servidor calcula precios, descuentos y total (no confía en el navegador).</li>
 *   <li>Valida y descuenta stock con bloqueo pesimista (sin sobreventa).</li>
 *   <li>Guarda el pedido con su detalle y emite una licencia por cada unidad.</li>
 *   <li>Si algo falla, toda la transacción se revierte (stock incluido).</li>
 * </ol>
 */
@Service
public class PedidoService {

    private static final Set<String> METODOS_PAGO = Set.of("TARJETA", "TRANSFERENCIA");
    private static final Set<String> TIPOS_TARJETA = Set.of("CREDITO", "DEBITO");
    private static final int MAX_UNIDADES_POR_JUEGO = 10;
    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final PedidoRepository pedidoRepository;
    private final JuegoRepository juegoRepository;
    private final UsuarioRepository usuarioRepository;
    private final LicenciaRepository licenciaRepository;
    private final SecureRandom random = new SecureRandom();

    public PedidoService(PedidoRepository pedidoRepository,
                         JuegoRepository juegoRepository,
                         UsuarioRepository usuarioRepository,
                         LicenciaRepository licenciaRepository) {
        this.pedidoRepository = pedidoRepository;
        this.juegoRepository = juegoRepository;
        this.usuarioRepository = usuarioRepository;
        this.licenciaRepository = licenciaRepository;
    }

    @Transactional
    public PedidoResponse crear(String emailUsuario, PedidoRequest req) {
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado."));

        String metodo = req.metodoPago().trim().toUpperCase();
        if (!METODOS_PAGO.contains(metodo)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST,
                    "Método de pago no válido. Usa TARJETA o TRANSFERENCIA.");
        }
        String tipoTarjeta = null;
        if (metodo.equals("TARJETA")) {
            tipoTarjeta = req.tipoTarjeta() == null ? "" : req.tipoTarjeta().trim().toUpperCase();
            if (!TIPOS_TARJETA.contains(tipoTarjeta)) {
                throw new BusinessException(HttpStatus.BAD_REQUEST,
                        "Con pago con TARJETA debes indicar tipoTarjeta: CREDITO o DEBITO.");
            }
        }

        // Consolida líneas repetidas del mismo juego y ordena por id (evita bloqueos cruzados).
        Map<Long, Integer> cantidades = new TreeMap<>();
        for (PedidoRequest.ItemPedido it : req.items()) {
            cantidades.merge(it.juegoId(), it.cantidad(), Integer::sum);
        }

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setNombreCliente(req.nombreCliente().trim());
        pedido.setMetodoPago(metodo);
        pedido.setTipoTarjeta(tipoTarjeta);
        pedido.setDireccionEnvio(req.direccionEnvio());
        pedido.setEstado("COMPLETADO");

        BigDecimal total = BigDecimal.ZERO;
        List<Licencia> licencias = new ArrayList<>();

        for (Map.Entry<Long, Integer> e : cantidades.entrySet()) {
            int cantidad = e.getValue();
            if (cantidad > MAX_UNIDADES_POR_JUEGO) {
                throw new BusinessException(HttpStatus.BAD_REQUEST,
                        "Máximo " + MAX_UNIDADES_POR_JUEGO + " unidades por juego en un mismo pedido.");
            }
            Juego juego = juegoRepository.findByIdForUpdate(e.getKey())
                    .orElseThrow(() -> new ResourceNotFoundException("Juego no encontrado (id " + e.getKey() + ")."));

            int stock = juego.getStock() == null ? 0 : juego.getStock();
            if (stock < cantidad) {
                throw new BusinessException(HttpStatus.CONFLICT,
                        "Stock insuficiente para '" + juego.getTitulo() + "'. Disponible: " + stock + ".");
            }

            BigDecimal precioUnitario = juego.precioFinal();
            BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(cantidad));
            juego.setStock(stock - cantidad);   // descuenta inventario

            DetallePedido detalle = new DetallePedido();
            detalle.setJuego(juego);
            detalle.setTituloJuego(juego.getTitulo());
            detalle.setPrecioUnitario(precioUnitario);
            detalle.setCantidad(cantidad);
            detalle.setSubtotal(subtotal);
            pedido.agregarDetalle(detalle);
            total = total.add(subtotal);
            if (total.precision()>38 || subtotal.precision()>38) throw new BusinessException(HttpStatus.BAD_REQUEST,"El total excede la precisión monetaria de la base de datos.");

            for (int i = 0; i < cantidad; i++) {
                Licencia l = new Licencia();
                l.setJuegoTitulo(juego.getTitulo());
                l.setCliente(pedido.getNombreCliente());
                l.setUsuario(usuario);
                l.setClaveActivacion(generarClaveUnica());
                licencias.add(l);
            }
        }

        pedido.setTotal(total);
        Pedido guardado = pedidoRepository.save(pedido);
        licencias.forEach(l -> l.setPedido(guardado));
        List<Licencia> licenciasGuardadas = licenciaRepository.saveAll(licencias);

        return PedidoResponse.from(guardado, licenciasGuardadas.stream().map(LicenciaResponse::from).toList());
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> misPedidos(String emailUsuario) {
        Usuario u = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado."));
        return pedidoRepository.findByUsuarioIdOrderByFechaPedidoDesc(u.getId()).stream()
                .map(p -> PedidoResponse.from(p, null)).toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarTodos() {
        return pedidoRepository.findAllByOrderByFechaPedidoDesc().stream()
                .map(p -> PedidoResponse.from(p, null)).toList();
    }

    /** Solo dueño o ADMIN ven claves; VENDEDOR puede leer pedidos sin claves. */
    @Transactional(readOnly = true)
    public PedidoResponse obtener(Long id, String emailSolicitante, boolean esAdmin) {
        return obtener(id, emailSolicitante, esAdmin, true);
    }

    /** Permite lectura al VENDEDOR sin exponer claves de activación de los clientes. */
    @Transactional(readOnly = true)
    public PedidoResponse obtener(Long id, String emailSolicitante,
                                  boolean puedeVerCualquierPedido, boolean incluirLicencias) {
        Pedido p = pedidoRepository.findWithDetallesById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado (id " + id + ")."));
        boolean esDueno = p.getUsuario() != null && p.getUsuario().getEmail().equalsIgnoreCase(emailSolicitante);
        if (!puedeVerCualquierPedido && !esDueno) {
            throw new AccessDeniedException("El pedido pertenece a otro usuario.");
        }
        List<LicenciaResponse> licencias = incluirLicencias
                ? licenciaRepository.findByPedidoId(id).stream().map(LicenciaResponse::from).toList()
                : List.of();
        return PedidoResponse.from(p, licencias);
    }

    /** Anula un pedido (ADMIN): devuelve el stock y elimina las licencias emitidas. */
    @Transactional
    public void anular(Long id) {
        Pedido p = pedidoRepository.findWithDetallesById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado (id " + id + ")."));
        for (DetallePedido d : p.getDetalles()) {
            if (d.getJuego() != null) {
                juegoRepository.findByIdForUpdate(d.getJuego().getId()).ifPresent(j -> {
                    int actual = j.getStock() == null ? 0 : j.getStock();
                    j.setStock(actual + d.getCantidad());
                });
            }
        }
        licenciaRepository.deleteByPedidoId(id);
        pedidoRepository.delete(p);
    }

    private String generarClaveUnica() {
        for (int intento = 0; intento < 10; intento++) {
            String clave = "NX77-" + bloque() + "-" + bloque();
            if (!licenciaRepository.existsByClaveActivacion(clave)) return clave;
        }
        throw new IllegalStateException("No fue posible generar una clave de activación única.");
    }

    private String bloque() {
        StringBuilder sb = new StringBuilder(4);
        for (int i = 0; i < 4; i++) sb.append(ALFABETO.charAt(random.nextInt(ALFABETO.length())));
        return sb.toString();
    }
}
