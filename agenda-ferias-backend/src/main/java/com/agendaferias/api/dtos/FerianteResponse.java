package com.agendaferias.api.dtos;

import com.agendaferias.domain.entities.Feriante;
import com.agendaferias.domain.enums.FerianteEstado;
import java.time.LocalDate;

/**
 * DTO (Data Transfer Object) para enviar los datos de un feriante al frontend.
 * Se usa tanto en listados como en detalle.
 */
public class FerianteResponse {
    public final Long id;
    public final String nombre;
    public final String apellido;
    public final String telefono;
    public final String rubro; // 👈 CAMPO AGREGADO: antes faltaba
    public final FerianteEstado estado;
    public final LocalDate fechaCreacion;
    public final LocalDate fechaArchivado;

    // Constructor con todos los campos, incluyendo rubro
    public FerianteResponse(Long id, String nombre, String apellido, String telefono,
                            String rubro, // 👈 nuevo parámetro
                            FerianteEstado estado, LocalDate fechaCreacion, LocalDate fechaArchivado) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = telefono;
        this.rubro = rubro; // asignamos
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
        this.fechaArchivado = fechaArchivado;
    }

    /**
     * Método de fábrica que crea un FerianteResponse a partir de una entidad Feriante.
     * Se usa en el controlador para construir la respuesta.
     */
    public static FerianteResponse fromEntity(Feriante feriante) {
        return new FerianteResponse(
                feriante.getId(),
                feriante.getNombre(),
                feriante.getApellido(),
                feriante.getTelefono(),
                feriante.getRubro(), // 👈 línea agregada: obtenemos el rubro de la entidad
                feriante.getEstado(),
                feriante.getFechaCreacion(),
                feriante.getFechaArchivado()
        );
    }
}