package com.nexus.backend.entity;
import jakarta.persistence.*;
@Entity @Table(name="NEXUS_CONTACTOS")
public class ContactoMensaje {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=100) private String nombre;
 @Column(length=100) private String correo;
 @Column(nullable=false,length=500) private String comentario;
 private java.time.LocalDateTime fecha;
 protected ContactoMensaje(){}
 public ContactoMensaje(String n,String c,String m){nombre=n;correo=c;comentario=m;fecha=java.time.LocalDateTime.now();}
 public Long getId(){return id;}
 public String getNombre(){return nombre;}
 public String getCorreo(){return correo;}
 public String getComentario(){return comentario;}
 public java.time.LocalDateTime getFecha(){return fecha;}
}
