package com.agendaferias.application.usecases;

import com.agendaferias.domain.entities.*;
import com.agendaferias.persistence.repositories.FeriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class CambiarConfiguracionFeriaUseCase {

    private final FeriaRepository feriaRepository;

    public CambiarConfiguracionFeriaUseCase(FeriaRepository feriaRepository) {
        this.feriaRepository = feriaRepository;
    }

    @Transactional
    public Feria ejecutar(Long feriaId, Integer nuevoTotalPuestos,
                          List<CrearFeriaUseCase.CategoriaDTO> categorias) {
        Feria feria = feriaRepository.findById(feriaId)
                .orElseThrow(() -> new IllegalArgumentException("Feria no encontrada"));

        nuevoTotalPuestos = FeriaConfiguracion.normalizarTotalPuestos(nuevoTotalPuestos);

        FeriaConfiguracion nuevaConfig = new FeriaConfiguracion(feria, LocalDate.now(), nuevoTotalPuestos);

        int suma = 0;
        for (CrearFeriaUseCase.CategoriaDTO dto : categorias) {
            Categoria cat = new Categoria();
            cat.setConfiguracion(nuevaConfig);
            cat.setNombre(dto.getNombre());
            cat.setPuestosAsignados(dto.getPuestos());
            cat.setPrecio(dto.getPrecio());
            nuevaConfig.getCategorias().add(cat);
            suma += cat.getPuestosAsignados();
        }

        if (suma != nuevoTotalPuestos) {
            throw new IllegalArgumentException("La suma de puestos en categorías no coincide con el total.");
        }

        feria.agregarConfiguracion(nuevaConfig);
        return feriaRepository.save(feria);
    }
}