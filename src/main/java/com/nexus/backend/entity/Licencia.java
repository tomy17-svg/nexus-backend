package com.nexus.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Clave de activación emitida por cada unidad comprada. */
@Entity
@Table(name = "LICENCIAS")
public class Licencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "JUEGO_TITULO")
    private String juegoTitulo;

    @Column(name = "CLAVE_ACTIVACION", unique = true)
    private String claveActivacion;

    @Column(name = "CLIENTE")
    private String cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USUARIO_ID")
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PEDIDO_ID")
    private Pedido pedido;

    @Column(name = "FECHA_EMISION")
    private LocalDateTime fechaEmision;

    public Licencia() {}

    @PrePersist
    void prePersist() {
        if (fechaEmision == null) fechaEmision = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getJuegoTitulo() { return juegoTitulo; }
    public void setJuegoTitulo(String juegoTitulo) { this.juegoTitulo = juegoTitulo; }
    public String getClaveActivacion() { return claveActivacion; }
    public void setClaveActivacion(String claveActivacion) { this.claveActivacion = claveActivacion; }
    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public Pedido getPedido() { return pedido; }
    public void setPedido(Pedido pedido) { this.pedido = pedido; }
    public LocalDateTime getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(LocalDateTime fechaEmision) { this.fechaEmision = fechaEmision; }
}
