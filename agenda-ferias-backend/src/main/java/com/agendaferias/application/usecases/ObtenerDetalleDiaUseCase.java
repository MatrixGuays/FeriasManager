package com.agendaferias.application.usecases;

import com.agendaferias.api.dtos.AsignacionResponse;
import com.agendaferias.api.dtos.DetalleDiaResponse;
import com.agendaferias.domain.entities.Asignacion;
import com.agendaferias.domain.entities.Feria;
import com.agendaferias.domain.entities.FeriaConfiguracion;
import com.agendaferias.domain.enums.DiaSemana;
import com.agendaferias.domain.enums.FeriaEstado;
import com.agendaferias.persistence.repositories.AsignacionRepository;
import com.agendaferias.persistence.repositories.FeriaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ObtenerDetalleDiaUseCase {

    private static final Logger logger = LoggerFactory.getLogger(ObtenerDetalleDiaUseCase.class);

    private final FeriaRepository feriaRepository;
    private final AsignacionRepository asignacionRepository;

    public ObtenerDetalleDiaUseCase(FeriaRepository feriaRepository,
                                    AsignacionRepository asignacionRepository) {
        this.feriaRepository = feriaRepository;
        this.asignacionRepository = asignacionRepository;
    }

    public DetalleDiaResponse ejecutar(LocalDate fecha) {
        logger.info("Obteniendo detalle del día: {}", fecha);
        // Solo ferias activas
        List<Feria> ferias = feriaRepository.findAll().stream()
                .filter(f -> f.getEstado() == FeriaEstado.ACTIVA)
                .collect(Collectors.toList());

        List<DetalleDiaResponse.InfoFeria> infoFerias = new ArrayList<>();
        DiaSemana dia = mapToDiaSemana(fecha.getDayOfWeek());

        for (Feria feria : ferias) {
            if (feria.getDiasFuncionamiento().contains(dia)) {
                FeriaConfiguracion config = feria.getConfiguracionVigente(fecha);
                if (config != null) {
                    List<Asignacion> asignaciones = asignacionRepository.findActivasByFeriaAndFecha(feria.getId(), fecha);
                    List<Asignacion> ocupadas = asignaciones.stream()
                            .filter(a -> a.estaOcupadoEnFecha(fecha))
                            .collect(Collectors.toList());

                    int totalPuestos = config.getTotalPuestos();
                    int ocupados = ocupadas.size();

                    logger.debug("Feria {}: {} asignaciones activas, {} ocupadas en fecha {}",
                                 feria.getNombre(), asignaciones.size(), ocupados, fecha);

                    List<AsignacionResponse> asignacionesResponse = ocupadas.stream()
                            .map(AsignacionResponse::fromEntity)
                            .collect(Collectors.toList());

                    List<DetalleDiaResponse.AdvertenciaRubro> advertencias = obtenerAdvertenciasRubro(ocupadas);

                    // Aquí se usa el constructor con 7 parámetros (incluye estado)
                    infoFerias.add(new DetalleDiaResponse.InfoFeria(
                            feria.getId(),
                            feria.getNombre(),
                            feria.getEstado(), // ← estado
                            totalPuestos,
                            ocupados,
                            asignacionesResponse,
                            advertencias
                    ));
                }
            }
        }

        return new DetalleDiaResponse(fecha, infoFerias);
    }

    private List<DetalleDiaResponse.AdvertenciaRubro> obtenerAdvertenciasRubro(List<Asignacion> asignaciones) {
        Map<String, List<Asignacion>> porRubro = asignaciones.stream()
                .collect(Collectors.groupingBy(a -> a.getFeriante().getRubro()));

        List<DetalleDiaResponse.AdvertenciaRubro> advertencias = new ArrayList<>();
        for (Map.Entry<String, List<Asignacion>> entry : porRubro.entrySet()) {
            if (entry.getValue().size() > 1) {
                List<String> nombres = entry.getValue().stream()
                        .map(a -> a.getFeriante().getNombre() + " " + a.getFeriante().getApellido())
                        .collect(Collectors.toList());
                advertencias.add(new DetalleDiaResponse.AdvertenciaRubro(entry.getKey(), nombres));
            }
        }
        return advertencias;
    }

    private DiaSemana mapToDiaSemana(java.time.DayOfWeek day) {
        switch (day) {
            case SUNDAY: return DiaSemana.DOMINGO;
            case MONDAY: return DiaSemana.LUNES;
            case TUESDAY: return DiaSemana.MARTES;
            case WEDNESDAY: return DiaSemana.MIERCOLES;
            case THURSDAY: return DiaSemana.JUEVES;
            case FRIDAY: return DiaSemana.VIERNES;
            case SATURDAY: return DiaSemana.SABADO;
            default: throw new IllegalArgumentException();
        }
    }
}