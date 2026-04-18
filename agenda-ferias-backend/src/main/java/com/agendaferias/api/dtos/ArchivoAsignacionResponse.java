package com.agendaferias.api.dtos;

import com.agendaferias.domain.entities.Asignacion;
import com.agendaferias.domain.enums.AsignacionEstado;
import com.agendaferias.domain.enums.TipoAsignacion;
import java.time.LocalDate;
import java.util.List;

public class ArchivoAsignacionResponse {
    private Long id;
    private String feriaNombre;
    private String ferianteNombre;
    private String categoriaNombre;
    private Integer puestoNumero;
    private TipoAsignacion tipo;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private AsignacionEstado estado;
    private List<LocalDate> fechasOcupadas; // Para regulares, las fechas concretas en el período consultado

    public ArchivoAsignacionResponse(Asignacion asignacion, List<LocalDate> fechasOcupadas) {
        this.id = asignacion.getId();
        this.feriaNombre = asignacion.getFeria().getNombre();
        this.ferianteNombre = asignacion.getFeriante().getNombre() + " " + asignacion.getFeriante().getApellido();
        this.categoriaNombre = asignacion.getCategoria().getNombre();
        this.puestoNumero = asignacion.getPuestoNumero();
        this.tipo = asignacion.getTipo();
        this.fechaInicio = asignacion.getFechaInicio();
        this.fechaFin = asignacion.getFechaFin();
        this.estado = asignacion.getEstado();
        this.fechasOcupadas = fechasOcupadas;
    }
    // Getters y setters
}