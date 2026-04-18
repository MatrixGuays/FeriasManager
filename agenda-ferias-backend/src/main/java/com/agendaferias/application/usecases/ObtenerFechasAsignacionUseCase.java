package com.agendaferias.application.usecases;

import com.agendaferias.domain.entities.Asignacion;
import com.agendaferias.domain.enums.AsignacionEstado;
import com.agendaferias.domain.enums.DiaSemana;
import com.agendaferias.domain.enums.TipoAsignacion;
import com.agendaferias.persistence.repositories.AsignacionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Caso de uso para obtener todas las fechas concretas en las que una asignación
 * (regular con días de semana) está activa dentro de un rango de fechas.
 */
@Service
public class ObtenerFechasAsignacionUseCase {

    private final AsignacionRepository asignacionRepository;

    public ObtenerFechasAsignacionUseCase(AsignacionRepository asignacionRepository) {
        this.asignacionRepository = asignacionRepository;
    }

    /**
     * Devuelve una lista de fechas en las que la asignación está activa
     * dentro del rango [desde, hasta].
     *
     * @param asignacionId ID de la asignación
     * @param desde Fecha de inicio del rango
     * @param hasta Fecha de fin del rango
     * @return Lista de fechas
     */
    public List<LocalDate> ejecutar(Long asignacionId, LocalDate desde, LocalDate hasta) {
        Asignacion asignacion = asignacionRepository.findById(asignacionId)
                .orElseThrow(() -> new IllegalArgumentException("Asignación no encontrada"));

        List<LocalDate> fechas = new ArrayList<>();

        // Si la asignación está cancelada o no está activa en el rango, devolver lista vacía
        if (asignacion.getEstado() != AsignacionEstado.ACTIVA) {
            return fechas;
        }

        // Ajustar el rango al período de vigencia de la asignación
        LocalDate inicio = desde.isBefore(asignacion.getFechaInicio()) ? asignacion.getFechaInicio() : desde;
        LocalDate fin = hasta;
        if (asignacion.getFechaFin() != null && fin.isAfter(asignacion.getFechaFin())) {
            fin = asignacion.getFechaFin();
        }

        // Para asignaciones ocasionales, solo esa fecha
        if (asignacion.getTipo() == TipoAsignacion.OCASIONAL) {
            LocalDate fechaUnica = asignacion.getFechaInicio();
            if (!fechaUnica.isBefore(inicio) && !fechaUnica.isAfter(fin)) {
                fechas.add(fechaUnica);
            }
            return fechas;
        }

        // Para asignaciones regulares, iterar día por día dentro del rango
        // y comprobar si el día de la semana coincide con los días de la asignación.
        // Nota: Este método asume que la asignación tiene un campo 'diasSemana' (Set<DiaSemana>).
        // Si no lo tiene, deberás adaptarlo.
        LocalDate fecha = inicio;
        while (!fecha.isAfter(fin)) {
            DiaSemana dia = mapToDiaSemana(fecha.getDayOfWeek());
            if (asignacion.getDiasSemana().contains(dia)) { // getDiasSemana() debe existir en Asignacion
                // Verificar que no haya ausencia ese día
                if (!tieneAusencia(asignacion, fecha)) {
                    fechas.add(fecha);
                }
            }
            fecha = fecha.plusDays(1);
        }
        return fechas;
    }

    private boolean tieneAusencia(Asignacion asignacion, LocalDate fecha) {
        return asignacion.getAusencias().stream()
                .anyMatch(ausencia -> ausencia.getFecha().equals(fecha));
    }

    // Método auxiliar para convertir DayOfWeek de Java a nuestro enum DiaSemana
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