package com.agendaferias.domain.entities;

import javax.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "asignacion_ausencias")
public class AsignacionAusencia {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO) // Cambiado
    private Long id;

    @ManyToOne
    @JoinColumn(name = "asignacion_id", nullable = false)
    private Asignacion asignacion;

    @Column(nullable = false)
    private LocalDate fecha;

    public AsignacionAusencia() {}

    public AsignacionAusencia(Asignacion asignacion, LocalDate fecha) {
        this.asignacion = asignacion;
        this.fecha = fecha;
    }

    // Getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Asignacion getAsignacion() { return asignacion; }
    public void setAsignacion(Asignacion asignacion) { this.asignacion = asignacion; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
}