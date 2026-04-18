package com.agendaferias.domain.entities;

import com.agendaferias.domain.enums.AsignacionEstado;
import com.agendaferias.domain.enums.DiaSemana;
import com.agendaferias.domain.enums.TipoAsignacion;
import javax.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "asignaciones")
public class Asignacion {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO) // Cambiado
    private Long id;

    @ManyToOne
    @JoinColumn(name = "feria_id", nullable = false)
    private Feria feria;

    @ManyToOne
    @JoinColumn(name = "feriante_id", nullable = false)
    private Feriante feriante;

    @ManyToOne
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Column(nullable = false)
    private Integer puestoNumero;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoAsignacion tipo;

    @Column(nullable = false)
    private LocalDate fechaInicio;

    private LocalDate fechaFin;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "asignacion_dias", joinColumns = @JoinColumn(name = "asignacion_id"))
    @Column(name = "dia_semana")
    @Enumerated(EnumType.STRING)
    private Set<DiaSemana> diasSemana = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AsignacionEstado estado = AsignacionEstado.ACTIVA;

    @OneToMany(mappedBy = "asignacion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AsignacionAusencia> ausencias = new ArrayList<>();

    public Asignacion() {}

    private Asignacion(Feria feria, Feriante feriante, Categoria categoria,
                       Integer puestoNumero, LocalDate fechaInicio, TipoAsignacion tipo) {
        this.feria = feria;
        this.feriante = feriante;
        this.categoria = categoria;
        this.puestoNumero = puestoNumero;
        this.fechaInicio = fechaInicio;
        this.tipo = tipo;
        this.estado = AsignacionEstado.ACTIVA;
    }

    public static Asignacion crearRegular(Feria feria, Feriante feriante, Categoria categoria,
                                          Integer puestoNumero, LocalDate fechaInicio, Set<DiaSemana> diasSemana) {
        Asignacion a = new Asignacion(feria, feriante, categoria, puestoNumero, fechaInicio, TipoAsignacion.REGULAR);
        a.diasSemana = diasSemana;
        return a;
    }

    public static Asignacion crearOcasional(Feria feria, Feriante feriante, Categoria categoria,
                                            Integer puestoNumero, LocalDate fecha) {
        return new Asignacion(feria, feriante, categoria, puestoNumero, fecha, TipoAsignacion.OCASIONAL);
    }

    // Getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Feria getFeria() { return feria; }
    public void setFeria(Feria feria) { this.feria = feria; }

    public Feriante getFeriante() { return feriante; }
    public void setFeriante(Feriante feriante) { this.feriante = feriante; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public Integer getPuestoNumero() { return puestoNumero; }
    public void setPuestoNumero(Integer puestoNumero) { this.puestoNumero = puestoNumero; }

    public TipoAsignacion getTipo() { return tipo; }
    public void setTipo(TipoAsignacion tipo) { this.tipo = tipo; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public Set<DiaSemana> getDiasSemana() { return diasSemana; }
    public void setDiasSemana(Set<DiaSemana> diasSemana) { this.diasSemana = diasSemana; }

    public AsignacionEstado getEstado() { return estado; }
    public void setEstado(AsignacionEstado estado) { this.estado = estado; }

    public List<AsignacionAusencia> getAusencias() { return ausencias; }
    public void setAusencias(List<AsignacionAusencia> ausencias) { this.ausencias = ausencias; }

    public void cancelar(LocalDate fechaCancelacion) {
        this.estado = AsignacionEstado.CANCELADA;
        this.fechaFin = fechaCancelacion;
    }

    public void registrarAusencia(LocalDate fecha) {
        if (this.tipo != TipoAsignacion.REGULAR) {
            throw new IllegalStateException("Solo las asignaciones REGULAR pueden tener ausencias.");
        }
        if (fecha.isBefore(this.fechaInicio)) {
            throw new IllegalArgumentException("La fecha de ausencia no puede ser anterior al inicio de la asignación.");
        }
        boolean existe = ausencias.stream().anyMatch(a -> a.getFecha().equals(fecha));
        if (!existe) {
            ausencias.add(new AsignacionAusencia(this, fecha));
        }
    }

    public boolean estaOcupadoEnFecha(LocalDate fecha) {
        if (this.estado != AsignacionEstado.ACTIVA) return false;
        if (fecha.isBefore(this.fechaInicio)) return false;
        if (this.fechaFin != null && fecha.isAfter(this.fechaFin)) return false;

        if (this.tipo == TipoAsignacion.REGULAR) {
            DiaSemana dia = mapToDiaSemana(fecha.getDayOfWeek());
            if (!diasSemana.contains(dia)) return false;
            return ausencias.stream().noneMatch(a -> a.getFecha().equals(fecha));
        } else {
            return fecha.equals(this.fechaInicio);
        }
    }

    private DiaSemana mapToDiaSemana(java.time.DayOfWeek day) {
        switch (day) {
            case SUNDAY: return DiaSemana.DOMINGO;
            case MONDAY: return DiaSemana.LUNES;
            case TUESDAY: return DiaSemana.MARTES;
            case WEDNESDAY: return DiaSemana.MIERCOLES;
            case THURSDAY: return DiaSemana.JUEVES;
            case FRIDAY: return DiaSemana.VIERNES;
            case SATURDAY: return DiaSemana.SABADO;
            default: throw new IllegalArgumentException();
        }
    }
}