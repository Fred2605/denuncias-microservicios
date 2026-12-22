package com.fredyhuatay.denuncias.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;

/** Una denuncia ciudadana: quién la hace (DNI), qué pasó, dónde y cuándo. */
@Entity
@Table(name = "denuncias", indexes = @Index(name = "idx_denuncias_dni", columnList = "dni"))
public class Denuncia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 8)
    private String dni;

    /** Día en que ocurrió el hecho denunciado. */
    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false, length = 100)
    private String titulo;

    @Column(nullable = false, length = 200)
    private String direccion;

    @Column(length = 1000)
    private String descripcion;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant creadaEn;

    @Column(name = "updated_at")
    private Instant actualizadaEn;

    protected Denuncia() {
        // Para JPA
    }

    public Denuncia(String dni, LocalDate fecha, String titulo, String direccion, String descripcion) {
        actualizar(dni, fecha, titulo, direccion, descripcion);
    }

    public final void actualizar(String dni, LocalDate fecha, String titulo, String direccion, String descripcion) {
        this.dni = dni;
        this.fecha = fecha;
        this.titulo = titulo;
        this.direccion = direccion;
        this.descripcion = descripcion;
    }

    @PrePersist
    void alRegistrar() {
        creadaEn = Instant.now();
    }

    @PreUpdate
    void alModificar() {
        actualizadaEn = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getDni() {
        return dni;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Instant getCreadaEn() {
        return creadaEn;
    }

    public Instant getActualizadaEn() {
        return actualizadaEn;
    }
}
