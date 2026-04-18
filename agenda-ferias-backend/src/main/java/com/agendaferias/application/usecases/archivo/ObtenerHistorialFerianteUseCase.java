package com.agendaferias.application.usecases.archivo;

import com.agendaferias.api.dtos.ArchivoFerianteResponse;
import com.agendaferias.api.dtos.AsignacionResponse;
import com.agendaferias.domain.entities.Asignacion;
import com.agendaferias.domain.entities.Feriante;
import com.agendaferias.persistence.repositories.AsignacionRepository;
import com.agendaferias.persistence.repositories.FerianteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ObtenerHistorialFerianteUseCase {

    private static final Logger logger = LoggerFactory.getLogger(ObtenerHistorialFerianteUseCase.class);

    private final FerianteRepository ferianteRepository;
    private final AsignacionRepository asignacionRepository;

    public ObtenerHistorialFerianteUseCase(FerianteRepository ferianteRepository,
                                           AsignacionRepository asignacionRepository) {
        this.ferianteRepository = ferianteRepository;
        this.asignacionRepository = asignacionRepository;
    }

    public ArchivoFerianteResponse ejecutar(Long id) {
        logger.info("Obteniendo historial de feriante con ID: {}", id);
        Feriante feriante = ferianteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Feriante no encontrado con ID: " + id));
        List<Asignacion> asignaciones = asignacionRepository.findByFerianteId(id);
        List<AsignacionResponse> asignacionesResponse = asignaciones.stream()
                .map(AsignacionResponse::fromEntity)
                .collect(Collectors.toList());
        return new ArchivoFerianteResponse(feriante, asignacionesResponse);
    }
}