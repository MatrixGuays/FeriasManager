package com.agendaferias.application.usecases.archivo;

import com.agendaferias.api.dtos.ArchivoAsignacionResponse;
import com.agendaferias.domain.entities.Asignacion;
import com.agendaferias.persistence.repositories.AsignacionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ObtenerHistorialAsignacionUseCase {

    private final AsignacionRepository asignacionRepository;

    public ObtenerHistorialAsignacionUseCase(AsignacionRepository asignacionRepository) {
        this.asignacionRepository = asignacionRepository;
    }

    public ArchivoAsignacionResponse ejecutar(Long id, LocalDate desde, LocalDate hasta) {
        Asignacion asignacion = asignacionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Asignación no encontrada"));
        List<LocalDate> fechas = asignacionRepository.findFechasOcupadasEnRango(id, desde, hasta);
        return new ArchivoAsignacionResponse(asignacion, fechas);
    }
}