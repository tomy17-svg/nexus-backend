package com.nexus.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

/** Línea de un pedido. Guarda una "foto" del título y precio al momento de la compra. */
@Entity
@Table(name = "DETALLES_PEDIDO")
public class DetallePedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "PEDIDO_ID", nullable = false)
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "JUEGO_ID")
    private Juego juego;

    @Column(name = "TITULO_JUEGO", nullable = false)
    private String tituloJuego;

    @Column(name = "PRECIO_UNITARIO", nullable = false, precision = 38, scale = 2)
    private BigDecimal precioUnitario;

    @Column(name = "CANTIDAD", nullable = false)
    private Integer cantidad;

    @Column(name = "SUBTOTAL", nullable = false, precision = 38, scale = 2)
    private BigDecimal subtotal;

    public DetallePedido() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Pedido getPedido() { return pedido; }
    public void setPedido(Pedido pedido) { this.pedido = pedido; }
    public Juego getJuego() { return juego; }
    public void setJuego(Juego juego) { this.juego = juego; }
    public String getTituloJuego() { return tituloJuego; }
    public void setTituloJuego(String tituloJuego) { this.tituloJuego = tituloJuego; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
}
