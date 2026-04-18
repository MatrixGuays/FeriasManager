package com.agendaferias.application.usecases;

import com.agendaferias.domain.entities.Feriante;
import com.agendaferias.persistence.repositories.FerianteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ArchivarFerianteUseCase {

    private final FerianteRepository ferianteRepository;

    public ArchivarFerianteUseCase(FerianteRepository ferianteRepository) {
        this.ferianteRepository = ferianteRepository;
    }

    @Transactional
    public void ejecutar(Long id) {
        Feriante feriante = ferianteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Feriante no encontrado con id: " + id));
        feriante.archivar(); // El método archivar cambia el estado y asigna fecha
        ferianteRepository.save(feriante);
    }
}