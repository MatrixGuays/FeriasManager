package com.agendaferias.application.usecases;

import com.agendaferias.domain.entities.Feria;
import com.agendaferias.domain.enums.FeriaEstado;
import com.agendaferias.persistence.repositories.FeriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RestaurarFeriaUseCase {

    private final FeriaRepository feriaRepository;

    public RestaurarFeriaUseCase(FeriaRepository feriaRepository) {
        this.feriaRepository = feriaRepository;
    }

    @Transactional
    public Feria ejecutar(Long id) {
        Feria feria = feriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Feria no encontrada con ID: " + id));
        feria.setEstado(FeriaEstado.ACTIVA);
        feria.setFechaArchivado(null); // Opcional: borrar fecha de archivado
        return feriaRepository.save(feria);
    }
}