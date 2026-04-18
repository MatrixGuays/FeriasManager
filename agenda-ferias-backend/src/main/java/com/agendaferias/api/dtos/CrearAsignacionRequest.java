package com.agendaferias.api.dtos;

import com.agendaferias.domain.enums.DiaSemana;
import com.agendaferias.domain.enums.TipoAsignacion;
import java.time.LocalDate;
import java.util.Set;

/**
 * DTO para recibir los datos al crear una asignación.
 * Para asignaciones REGULAR, se debe enviar 'diasSemana' y opcionalmente 'fechaInicio' (si no se envía, se toma la fecha actual).
 * Para asignaciones OCASIONAL, se debe enviar un solo día en 'diasSemana' (se interpretará como el día de la semana para calcular la próxima fecha).
 */
public class CrearAsignacionRequest {
    public Long feriaId;
    public Long ferianteId;
    public Long categoriaId;
    public Integer puestoNumero;
    public TipoAsignacion tipo;

    // Para REGULAR: conjunto de días de la semana (ej. {"LUNES", "MIERCOLES"})
    // Para OCASIONAL: conjunto con un solo día (ej. {"SABADO"})
    public Set<DiaSemana> diasSemana;

    // Fecha de inicio para REGULAR (opcional, por defecto la fecha actual)
    public LocalDate fechaInicio;
}