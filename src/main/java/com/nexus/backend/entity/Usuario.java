package com.nexus.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Usuario de la tienda. La contraseña se guarda siempre como hash BCrypt. */
@Entity
@Table(name = "NEXUS_USUARIOS")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "NOMBRE", nullable = false, length = 100)
    private String nombre;

    @Column(name = "ALIAS", length = 50)
    private String alias;

    @Column(name = "EMAIL", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "PASSWORD", nullable = false, length = 100)
    private String password;

    @Column(name = "REGION", length = 100)
    private String region;

    @Enumerated(EnumType.STRING)
    @Column(name = "ROL", length = 20)
    private Rol rol = Rol.CLIENTE;

    @Column(name = "ACTIVO")
    private Boolean activo = Boolean.TRUE;

    @Column(name = "FECHA_CREACION")
    private LocalDateTime fechaCreacion;

    @Column(name = "RUN", length = 9)
    private String run;
    public String getRun() { return run; }
    public void setRun(String value) { this.run = value; }

    @Column(name = "APELLIDOS", length = 100)
    private String apellidos;
    public String getApellidos() { return apellidos; }
    public void setApellidos(String value) { this.apellidos = value; }

    @Column(name = "FECHA_NACIMIENTO")
    private java.time.LocalDate fechaNacimiento;
    public java.time.LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(java.time.LocalDate value) { this.fechaNacimiento = value; }

    @Column(name = "COMUNA", length = 100)
    private String comuna;
    public String getComuna() { return comuna; }
    public void setComuna(String value) { this.comuna = value; }

    @Column(name = "DIRECCION", length = 300)
    private String direccion;
    public String getDireccion() { return direccion; }
    public void setDireccion(String value) { this.direccion = value; }

    public Usuario() {}

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) fechaCreacion = LocalDateTime.now();
        if (rol == null) rol = Rol.CLIENTE;
        if (activo == null) activo = Boolean.TRUE;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
