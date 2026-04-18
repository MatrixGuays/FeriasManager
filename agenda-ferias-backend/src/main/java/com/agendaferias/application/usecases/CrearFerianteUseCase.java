package com.agendaferias.application.usecases;

import com.agendaferias.domain.entities.Feriante;
import com.agendaferias.persistence.repositories.FerianteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CrearFerianteUseCase {

    private final FerianteRepository ferianteRepository;

    public CrearFerianteUseCase(FerianteRepository ferianteRepository) {
        this.ferianteRepository = ferianteRepository;
    }

    @Transactional
public Feriante ejecutar(String nombre, String apellido, String telefono, String rubro) {
    Feriante feriante = new Feriante(nombre, apellido, telefono, rubro);
    return ferianteRepository.save(feriante);
}
}