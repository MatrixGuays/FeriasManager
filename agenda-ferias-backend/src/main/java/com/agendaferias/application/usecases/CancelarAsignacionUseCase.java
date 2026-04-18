package com.agendaferias.application.usecases;

import com.agendaferias.domain.entities.Asignacion;
import com.agendaferias.domain.enums.AsignacionEstado;
import com.agendaferias.persistence.repositories.AsignacionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

@Service
public class CancelarAsignacionUseCase {

    private final AsignacionRepository asignacionRepository;

    public CancelarAsignacionUseCase(AsignacionRepository asignacionRepository) {
        this.asignacionRepository = asignacionRepository;
    }

    @Transactional
    public void ejecutar(Long asignacionId) {
        Asignacion asignacion = asignacionRepository.findById(asignacionId)
                .orElseThrow(() -> new IllegalArgumentException("Asignación no encontrada"));

        if (asignacion.getEstado() != AsignacionEstado.ACTIVA) {
            throw new IllegalArgumentException("La asignación ya está cancelada");
        }

        asignacion.cancelar(LocalDate.now());
        asignacionRepository.save(asignacion);
    }
}