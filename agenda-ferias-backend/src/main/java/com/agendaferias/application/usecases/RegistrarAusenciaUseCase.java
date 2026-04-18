package com.agendaferias.application.usecases;

import com.agendaferias.domain.entities.Asignacion;
import com.agendaferias.domain.enums.TipoAsignacion;
import com.agendaferias.persistence.repositories.AsignacionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

@Service
public class RegistrarAusenciaUseCase {

    private final AsignacionRepository asignacionRepository;

    public RegistrarAusenciaUseCase(AsignacionRepository asignacionRepository) {
        this.asignacionRepository = asignacionRepository;
    }

    @Transactional
    public void ejecutar(Long asignacionId, LocalDate fecha) {
        Asignacion asignacion = asignacionRepository.findById(asignacionId)
                .orElseThrow(() -> new IllegalArgumentException("Asignación no encontrada"));

        if (asignacion.getTipo() != TipoAsignacion.REGULAR) {
            throw new IllegalArgumentException("Solo las asignaciones regulares pueden tener ausencias");
        }

        if (fecha.isBefore(asignacion.getFechaInicio())) {
            throw new IllegalArgumentException("La fecha de ausencia no puede ser anterior al inicio de la asignación");
        }

        if (!asignacion.estaOcupadoEnFecha(fecha)) {
            throw new IllegalArgumentException("La asignación no está activa en esa fecha");
        }

        asignacion.registrarAusencia(fecha);
        asignacionRepository.save(asignacion);
    }
}