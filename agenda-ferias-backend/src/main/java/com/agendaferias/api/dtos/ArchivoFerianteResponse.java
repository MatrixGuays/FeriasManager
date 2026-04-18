package com.agendaferias.api.dtos;

import com.agendaferias.domain.entities.Feriante;
import com.agendaferias.domain.enums.FerianteEstado;
import java.time.LocalDate;
import java.util.List;

public class ArchivoFerianteResponse {
    private Long id;
    private String nombre;
    private String apellido;
    private String telefono;
    private String rubro;
    private FerianteEstado estado;
    private LocalDate fechaCreacion;
    private LocalDate fechaArchivado;
    private List<AsignacionResponse> asignaciones;

    public ArchivoFerianteResponse() {}

    public ArchivoFerianteResponse(Feriante feriante, List<AsignacionResponse> asignaciones) {
        this.id = feriante.getId();
        this.nombre = feriante.getNombre();
        this.apellido = feriante.getApellido();
        this.telefono = feriante.getTelefono();
        this.rubro = feriante.getRubro();
        this.estado = feriante.getEstado();
        this.fechaCreacion = feriante.getFechaCreacion();
        this.fechaArchivado = feriante.getFechaArchivado();
        this.asignaciones = asignaciones;
    }

    // Getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getRubro() { return rubro; }
    public void setRubro(String rubro) { this.rubro = rubro; }

    public FerianteEstado getEstado() { return estado; }
    public void setEstado(FerianteEstado estado) { this.estado = estado; }

    public LocalDate getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDate fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDate getFechaArchivado() { return fechaArchivado; }
    public void setFechaArchivado(LocalDate fechaArchivado) { this.fechaArchivado = fechaArchivado; }

    public List<AsignacionResponse> getAsignaciones() { return asignaciones; }
    public void setAsignaciones(List<AsignacionResponse> asignaciones) { this.asignaciones = asignaciones; }
}