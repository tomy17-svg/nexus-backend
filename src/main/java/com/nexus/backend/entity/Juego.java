package com.nexus.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** Videojuego del catálogo. Incluye precio, descuento porcentual y stock de licencias. */
@Entity
@Table(name = "JUEGOS")
public class Juego {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "TITULO", nullable = false, length = 150)
    private String titulo;

    @Column(name = "TIPO_JUEGO", length = 50)
    private String tipoJuego;

    @Column(name = "CATEGORIA", length = 80)
    private String categoria;

    @Column(name = "PRECIO", nullable = false, precision = 38, scale = 2)
    private BigDecimal precio;

    /** Porcentaje de descuento entre 0 y 100. */
    @Column(name = "DESCUENTO")
    private Integer descuento = 0;

    @Column(name = "STOCK")
    private Integer stock = 0;

    @Column(name = "IMAGEN_URL")
    private String imagenUrl;

    @Column(name = "DESCRIPCION", length = 500)
    private String descripcion;

    @Column(name="CODIGO", length=255)
    private String codigo;
    @Lob
    @Column(name="CODIGO_COMPLETO")
    private String codigoCompleto;
    @Column(name="STOCK_CRITICO")
    private Integer stockCritico=5;
    public String getCodigo(){return codigoCompleto!=null ? codigoCompleto : (codigo==null && id!=null ? "NX-"+id : codigo);}
    public void setCodigo(String v){codigoCompleto=v; codigo=v!=null && v.length()<=255?v:null;}
    public Integer getStockCritico(){return stockCritico;}
    public void setStockCritico(Integer v){stockCritico=v;}
    public Juego() {}

    /** Regla de negocio: precio vigente = precio base menos el descuento porcentual (2 decimales). */
    public BigDecimal precioFinal() {
        if (precio == null) return BigDecimal.ZERO;
        int d = descuento == null ? 0 : descuento;
        if (d <= 0) return precio.setScale(2, RoundingMode.HALF_UP);
        BigDecimal factor = BigDecimal.valueOf(100 - d).divide(BigDecimal.valueOf(100));
        return precio.multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getTipoJuego() { return tipoJuego; }
    public void setTipoJuego(String tipoJuego) { this.tipoJuego = tipoJuego; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public Integer getDescuento() { return descuento; }
    public void setDescuento(Integer descuento) { this.descuento = descuento; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
