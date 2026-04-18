package com.agendaferias.api.dtos;

import com.agendaferias.domain.entities.Asignacion;
import com.agendaferias.domain.enums.AsignacionEstado;
import com.agendaferias.domain.enums.DiaSemana;
import com.agendaferias.domain.enums.TipoAsignacion;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

public class AsignacionResponse {
    private Long id;
    private String feriaNombre;
    private String ferianteNombre;
    private String categoriaNombre;
    private Integer puestoNumero;
    private TipoAsignacion tipo;
    private LocalDate fechaInicio;        // Para regulares: fecha de inicio; para ocasionales: fecha concreta
    private LocalDate fechaFin;
    private AsignacionEstado estado;
    private Set<String> diasSemana;        // Solo para regulares
    private String fechaTexto;              // Para ocasionales: "Viernes (06/03/2026)"

    private AsignacionResponse(Long id, String feriaNombre, String ferianteNombre,
                               String categoriaNombre, Integer puestoNumero, TipoAsignacion tipo,
                               LocalDate fechaInicio, LocalDate fechaFin, AsignacionEstado estado,
                               Set<String> diasSemana, String fechaTexto) {
        this.id = id;
        this.feriaNombre = feriaNombre;
        this.ferianteNombre = ferianteNombre;
        this.categoriaNombre = categoriaNombre;
        this.puestoNumero = puestoNumero;
        this.tipo = tipo;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estado = estado;
        this.diasSemana = diasSemana;
        this.fechaTexto = fechaTexto;
    }

    public static AsignacionResponse fromEntity(Asignacion asignacion) {
        Set<String> dias = null;
        String fechaTexto = null;
        if (asignacion.getTipo() == TipoAsignacion.REGULAR) {
            dias = asignacion.getDiasSemana().stream().map(Enum::name).collect(Collectors.toSet());
        } else {
            // Ocasional: formatear fecha
            LocalDate fecha = asignacion.getFechaInicio();
            String diaNombre = obtenerNombreDia(fecha.getDayOfWeek());
            fechaTexto = diaNombre + " (" + fecha.getDayOfMonth() + "/" + fecha.getMonthValue() + "/" + fecha.getYear() + ")";
        }
        return new AsignacionResponse(
                asignacion.getId(),
                asignacion.getFeria().getNombre(),
                asignacion.getFeriante().getNombre() + " " + asignacion.getFeriante().getApellido(),
                asignacion.getCategoria().getNombre(),
                asignacion.getPuestoNumero(),
                asignacion.getTipo(),
                asignacion.getFechaInicio(),
                asignacion.getFechaFin(),
                asignacion.getEstado(),
                dias,
                fechaTexto
        );
    }

    private static String obtenerNombreDia(java.time.DayOfWeek day) {
        switch (day) {
            case MONDAY: return "Lunes";
            case TUESDAY: return "Martes";
            case WEDNESDAY: return "Miércoles";
            case THURSDAY: return "Jueves";
            case FRIDAY: return "Viernes";
            case SATURDAY: return "Sábado";
            case SUNDAY: return "Domingo";
            default: return "";
        }
    }

    // Getters y setters (necesarios para Jackson)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFeriaNombre() { return feriaNombre; }
    public void setFeriaNombre(String feriaNombre) { this.feriaNombre = feriaNombre; }

    public String getFerianteNombre() { return ferianteNombre; }
    public void setFerianteNombre(String ferianteNombre) { this.ferianteNombre = ferianteNombre; }

    public String getCategoriaNombre() { return categoriaNombre; }
    public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }

    public Integer getPuestoNumero() { return puestoNumero; }
    public void setPuestoNumero(Integer puestoNumero) { this.puestoNumero = puestoNumero; }

    public TipoAsignacion getTipo() { return tipo; }
    public void setTipo(TipoAsignacion tipo) { this.tipo = tipo; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public AsignacionEstado getEstado() { return estado; }
    public void setEstado(AsignacionEstado estado) { this.estado = estado; }

    public Set<String> getDiasSemana() { return diasSemana; }
    public void setDiasSemana(Set<String> diasSemana) { this.diasSemana = diasSemana; }

    public String getFechaTexto() { return fechaTexto; }
    public void setFechaTexto(String fechaTexto) { this.fechaTexto = fechaTexto; }
}