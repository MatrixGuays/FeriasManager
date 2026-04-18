package com.agendaferias.application.usecases;

import com.agendaferias.domain.entities.*;
import com.agendaferias.domain.enums.DiaSemana;
import com.agendaferias.persistence.repositories.FeriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
public class CrearFeriaUseCase {

    private final FeriaRepository feriaRepository;

    public CrearFeriaUseCase(FeriaRepository feriaRepository) {
        this.feriaRepository = feriaRepository;
    }

    @Transactional
    public Feria ejecutar(String nombre, Set<DiaSemana> diasFuncionamiento,
                          Integer totalPuestos, List<CategoriaDTO> categoriasDTO) {

        // 1. Validar nombre
        Feria.validarNombre(nombre);
        if (feriaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ya existe una feria con ese nombre.");
        }

        // 2. Validar días
        if (diasFuncionamiento == null || diasFuncionamiento.isEmpty()) {
            throw new IllegalArgumentException("La feria debe tener al menos un día de funcionamiento.");
        }

        // 3. Normalizar puestos
        totalPuestos = FeriaConfiguracion.normalizarTotalPuestos(totalPuestos);

        // 4. Crear feria
        Feria feria = new Feria(nombre, diasFuncionamiento);

        // 5. Crear configuración
        FeriaConfiguracion config = new FeriaConfiguracion(feria, LocalDate.now(), totalPuestos);

        // 6. Crear categorías
        int sumaPuestos = 0;
        for (CategoriaDTO dto : categoriasDTO) {
            Categoria cat = new Categoria();
            cat.setConfiguracion(config);
            cat.setNombre(dto.getNombre());
            cat.setPuestosAsignados(dto.getPuestos());
            cat.setPrecio(dto.getPrecio());
            config.getCategorias().add(cat);
            sumaPuestos += cat.getPuestosAsignados();
        }

        // 7. Validar suma
        if (sumaPuestos != totalPuestos) {
            throw new IllegalArgumentException(
                String.format("La suma de puestos en categorías (%d) no coincide con el total de puestos (%d).",
                sumaPuestos, totalPuestos)
            );
        }

        // 8. Agregar configuración
        feria.agregarConfiguracion(config);

        // 9. Guardar
        return feriaRepository.save(feria);
    }

    public static class CategoriaDTO {
        public String nombre;
        public Integer puestos;
        public BigDecimal precio;

        public CategoriaDTO(String nombre, Integer puestos, BigDecimal precio) {
            this.nombre = nombre;
            this.puestos = puestos;
            this.precio = precio;
        }

        public String getNombre() { return nombre; }
        public Integer getPuestos() { return puestos; }
        public BigDecimal getPrecio() { return precio; }
    }
}