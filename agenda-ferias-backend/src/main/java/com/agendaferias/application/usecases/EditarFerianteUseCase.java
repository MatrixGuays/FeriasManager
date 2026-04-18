package com.agendaferias.application.usecases;

import com.agendaferias.domain.entities.Feriante;
import com.agendaferias.persistence.repositories.FerianteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EditarFerianteUseCase {

    private final FerianteRepository ferianteRepository;

    public EditarFerianteUseCase(FerianteRepository ferianteRepository) {
        this.ferianteRepository = ferianteRepository;
    }

    @Transactional
public Feriante ejecutar(Long id, String nombre, String apellido, String telefono, String rubro) {
    Feriante feriante = ferianteRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Feriante no encontrado con id: " + id));
    feriante.setNombre(nombre);
    feriante.setApellido(apellido);
    feriante.setTelefono(telefono);
    feriante.setRubro(rubro);
    return ferianteRepository.save(feriante);
}
}