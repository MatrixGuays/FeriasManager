package com.agendaferias.application.usecases;

import com.agendaferias.domain.entities.*;
import com.agendaferias.domain.rules.FinanzasRules;
import com.agendaferias.persistence.repositories.AsignacionRepository;
import com.agendaferias.persistence.repositories.FeriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class CalcularFinanzasFeriaUseCase {

    private final FeriaRepository feriaRepository;
    private final AsignacionRepository asignacionRepository;

    // Constructor explícito
    public CalcularFinanzasFeriaUseCase(FeriaRepository feriaRepository,
                                        AsignacionRepository asignacionRepository) {
        this.feriaRepository = feriaRepository;
        this.asignacionRepository = asignacionRepository;
    }

    @Transactional(readOnly = true)
    public Resultado ejecutar(Long feriaId, LocalDate fecha) {
        Feria feria = feriaRepository.findById(feriaId)
                .orElseThrow(() -> new IllegalArgumentException("Feria no encontrada con ID: " + feriaId));

        FeriaConfiguracion config = feria.getConfiguracionVigente(fecha);
        if (config == null) {
            throw new IllegalArgumentException("No hay configuración vigente para la feria en la fecha " + fecha);
        }

        List<Asignacion> asignaciones = asignacionRepository.findActivasByFeriaAndFecha(feriaId, fecha);

        BigDecimal ingresosPorPuestos = FinanzasRules.calcularTotal(config.getCategorias(), asignaciones, fecha);

        return new Resultado(feria.getNombre(), fecha, ingresosPorPuestos);
    }

    // Clase Resultado con constructor público
    public static class Resultado {
        public final String nombreFeria;
        public final LocalDate fecha;
        public final BigDecimal ingresosPorPuestos;

        public Resultado(String nombreFeria, LocalDate fecha, BigDecimal ingresosPorPuestos) {
            this.nombreFeria = nombreFeria;
            this.fecha = fecha;
            this.ingresosPorPuestos = ingresosPorPuestos;
        }
    }
}