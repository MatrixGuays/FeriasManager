package com.agendaferias.application.usecases.archivo;

import com.agendaferias.api.dtos.ArchivoFeriaResponse;
import com.agendaferias.domain.entities.Feria;
import com.agendaferias.persistence.repositories.FeriaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ObtenerHistorialFeriaUseCase {

    private static final Logger logger = LoggerFactory.getLogger(ObtenerHistorialFeriaUseCase.class);

    private final FeriaRepository feriaRepository;

    public ObtenerHistorialFeriaUseCase(FeriaRepository feriaRepository) {
        this.feriaRepository = feriaRepository;
    }

    public ArchivoFeriaResponse ejecutar(Long id) {
        logger.info("Obteniendo historial de feria con ID: {}", id);
        Feria feria = feriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Feria no encontrada con ID: " + id));
        return new ArchivoFeriaResponse(feria);
    }
}