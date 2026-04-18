package com.agendaferias.application.usecases;

import com.agendaferias.domain.entities.*;
import com.agendaferias.domain.enums.DiaSemana;
import com.agendaferias.domain.enums.FeriaEstado;
import com.agendaferias.domain.enums.FerianteEstado;
import com.agendaferias.domain.enums.TipoAsignacion;
import com.agendaferias.persistence.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;

@Service
public class CrearAsignacionUseCase {

    private final FeriaRepository feriaRepository;
    private final FerianteRepository ferianteRepository;
    private final CategoriaRepository categoriaRepository;
    private final AsignacionRepository asignacionRepository;

    public CrearAsignacionUseCase(FeriaRepository feriaRepository,
                                  FerianteRepository ferianteRepository,
                                  CategoriaRepository categoriaRepository,
                                  AsignacionRepository asignacionRepository) {
        this.feriaRepository = feriaRepository;
        this.ferianteRepository = ferianteRepository;
        this.categoriaRepository = categoriaRepository;
        this.asignacionRepository = asignacionRepository;
    }

    @Transactional
    public Asignacion ejecutar(Long feriaId, Long ferianteId, Long categoriaId,
                                Integer puestoNumero, TipoAsignacion tipo,
                                Set<DiaSemana> diasSemana, LocalDate fechaInicio) {

        Feria feria = feriaRepository.findById(feriaId)
                .orElseThrow(() -> new IllegalArgumentException("La feria no existe"));
        if (feria.getEstado() != FeriaEstado.ACTIVA) {
            throw new IllegalArgumentException("No se puede asignar en una feria archivada");
        }

        Feriante feriante = ferianteRepository.findById(ferianteId)
                .orElseThrow(() -> new IllegalArgumentException("El feriante no existe"));
        if (feriante.getEstado() != FerianteEstado.ACTIVO) {
            throw new IllegalArgumentException("No se puede asignar a un feriante archivado");
        }

        LocalDate fechaReferencia = (fechaInicio != null) ? fechaInicio : LocalDate.now();
        FeriaConfiguracion config = feria.getConfiguracionVigente(fechaReferencia);
        if (config == null) {
            throw new IllegalArgumentException("No hay configuración vigente para la feria en la fecha " + fechaReferencia);
        }

        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new IllegalArgumentException("La categoría no existe"));
        if (!categoria.getConfiguracion().getId().equals(config.getId())) {
            throw new IllegalArgumentException("La categoría no corresponde a la configuración vigente");
        }

        if (puestoNumero < 1 || puestoNumero > config.getTotalPuestos()) {
            throw new IllegalArgumentException("Número de puesto inválido");
        }

        if (tipo == TipoAsignacion.REGULAR) {
            if (diasSemana == null || diasSemana.isEmpty()) {
                throw new IllegalArgumentException("Para asignación regular debe indicar al menos un día de la semana");
            }
            for (DiaSemana dia : diasSemana) {
                if (!feria.getDiasFuncionamiento().contains(dia)) {
                    throw new IllegalArgumentException("La feria no funciona el día " + dia);
                }
            }
        } else {
            if (diasSemana == null || diasSemana.size() != 1) {
                throw new IllegalArgumentException("Para asignación ocasional debe indicar exactamente un día de la semana");
            }
            DiaSemana dia = diasSemana.iterator().next();
            if (!feria.getDiasFuncionamiento().contains(dia)) {
                throw new IllegalArgumentException("La feria no funciona el día " + dia);
            }
        }

        // Verificar disponibilidad (simplificado, se podría mejorar)
        if (tipo == TipoAsignacion.REGULAR) {
            // Por ahora, no validamos conflicto entre días múltiples
        } else {
            DiaSemana dia = diasSemana.iterator().next();
            LocalDate fechaOcasional = calcularProximaFecha(dia);
            boolean ocupado = asignacionRepository.existsOcupadoEnFecha(feriaId, puestoNumero, fechaOcasional);
            if (ocupado) {
                throw new IllegalArgumentException("El puesto ya está ocupado en esa fecha");
            }
        }

        Asignacion asignacion;
        if (tipo == TipoAsignacion.REGULAR) {
            LocalDate inicio = (fechaInicio != null) ? fechaInicio : LocalDate.now();
            asignacion = Asignacion.crearRegular(feria, feriante, categoria, puestoNumero, inicio, diasSemana);
        } else {
            DiaSemana dia = diasSemana.iterator().next();
            LocalDate fechaOcasional = calcularProximaFecha(dia);
            asignacion = Asignacion.crearOcasional(feria, feriante, categoria, puestoNumero, fechaOcasional);
        }

        return asignacionRepository.save(asignacion);
    }

    private LocalDate calcularProximaFecha(DiaSemana dia) {
        LocalDate hoy = LocalDate.now();
        int target = dia.ordinal();
        int current = hoy.getDayOfWeek().getValue() % 7;
        int daysToAdd = (target - current + 7) % 7;
        if (daysToAdd == 0) {
            return hoy;
        } else {
            return hoy.plusDays(daysToAdd);
        }
    }
}